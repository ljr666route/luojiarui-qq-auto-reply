#!/system/bin/sh
# 大师兄和小师妹自启守护 v3.1
# 开机: 无线调试固定5555 + 自动点确认弹窗 + Tailscale常开VPN自启 + 电池无限制 + MIUI自启动 + 断线自恢复
LOG=/data/local/tmp/autostart.log
UI=/data/local/tmp/autostart_ui.xml
log() { echo "$(date) $*" >> $LOG; }
# log rotate
[ -f $LOG ] && [ $(stat -c%s $LOG 2>/dev/null || echo 0) -gt 524288 ] && mv $LOG $LOG.old
log "service start pid=$$"

# wait boot completed (max ~10min)
i=0
while [ "$(getprop sys.boot_completed)" != "1" ] && [ $i -lt 300 ]; do sleep 2; i=$((i+1)); done
log "boot_completed=$(getprop sys.boot_completed) after ${i}x2s"
sleep 3

apply_settings() {
  settings put global adb_enabled 1
  settings put global adb_wifi_enabled 1
  settings put global development_settings_enabled 1
  setprop service.adb.tcp.port 5555
  setprop persist.adb.tcp.port 5555
  # Tailscale always-on VPN (no lockdown, so network works even if VPN down)
  settings put secure always_on_vpn_app com.tailscale.ipn
  settings put secure always_on_vpn_lockdown 0
  # keep screen on while plugged, no lock timeout surprises
  settings put global stay_on_while_plugged_in 3
}

apply_permissions() {
  for p in com.tailscale.ipn com.tencent.mobileqq me.yxp.qfun; do
    dumpsys deviceidle whitelist +$p >/dev/null 2>&1
    cmd appops set $p RUN_IN_BACKGROUND allow >/dev/null 2>&1
    cmd appops set $p RUN_ANY_IN_BACKGROUND allow >/dev/null 2>&1
    cmd appops set $p START_FOREGROUND allow >/dev/null 2>&1
    # MIUI ops: 10008 autostart, 10020/10021 background popup/activity
    cmd appops set $p 10008 allow >/dev/null 2>&1
    cmd appops set $p 10020 allow >/dev/null 2>&1
    cmd appops set $p 10021 allow >/dev/null 2>&1
    cmd appops set $p 10017 allow >/dev/null 2>&1
  done
}

adbd_listening() {
  # ss or netstat, fallback getprop
  if command -v ss >/dev/null 2>&1; then
    ss -tln 2>/dev/null | grep -q ':5555 '
  else
    netstat -tln 2>/dev/null | grep -q ':5555 '
  fi
}

ensure_adbd() {
  if ! adbd_listening; then
    log "adbd not listening on 5555, restarting adbd"
    setprop service.adb.tcp.port 5555
    stop adbd; sleep 1; start adbd; sleep 3
    if adbd_listening; then log "adbd recovered on 5555"; else log "adbd still not listening"; fi
  fi
}

launch_app() {
  pkg=$1
  if ! pidof $pkg >/dev/null 2>&1; then
    log "launch $pkg"
    monkey -p $pkg -c android.intent.category.LAUNCHER 1 >> $LOG 2>&1
    sleep 2
  fi
}

# Auto-click wireless/USB debugging confirmation dialog.
# Only acts if dialog text contains 无线调试 or USB调试, then taps 确定/允许.
auto_click_dialog() {
  uiautomator dump $UI >/dev/null 2>&1 || return 1
  [ -f $UI ] || return 1
  if ! grep -qE '无线调试|USB调试|USB 调试' $UI; then return 1; fi
  log "debug dialog detected, auto clicking"
  # ensure "始终允许" checkbox checked: find its node, if checked=false tap it
  python3 - "$UI" <<'PYEOF' 2>/dev/null || true
import sys, re
try:
    x=open(sys.argv[1],encoding='utf-8',errors='ignore').read()
except: sys.exit(0)
# checkbox near 始终允许
m=re.search(r'text="[^"]*始终允许[^"]*"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x)
# find any checkable node with checked=false before that text
nodes=re.findall(r'checkable="true"[^>]*checked="(true|false)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x)
for checked,x1,y1,x2,y2 in nodes:
    if checked=='false':
        print(f"CHECK {(int(x1)+int(x2))//2} {(int(y1)+int(y2))//2}")
        break
for label in ['确定','允许','始终允许']:
    m=re.search(r'text="'+label+r'"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x)
    if m:
        x1,y1,x2,y2=map(int,m.groups())
        print(f"TAP {(x1+x2)//2} {(y1+y2)//2}")
        break
PYEOF
}
# python3 may not exist on phone; fallback shell parsing in click_dialog_shell
click_dialog_shell() {
  uiautomator dump $UI >/dev/null 2>&1 || return 1
  [ -f $UI ] || return 1
  grep -qE '无线调试|USB调试|USB 调试' $UI || return 1
  log "debug dialog detected (shell), auto clicking"
  # extract bounds of 确定 button: split nodes by ><, find text="确定"
  bounds=$(tr '>' '\n' < $UI | grep 'text="确定"' | head -1 | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  if [ -z "$bounds" ]; then
    bounds=$(tr '>' '\n' < $UI | grep 'text="允许"' | head -1 | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  fi
  if [ -n "$bounds" ]; then
    set -- $bounds
    cx=$(( ($1+$3)/2 )); cy=$(( ($2+$4)/2 ))
    log "tap confirm at $cx $cy"
    input tap $cx $cy
    sleep 1
    return 0
  fi
  log "dialog bounds not parsed, fallback tap 779 2233"
  input tap 779 2233; sleep 1; return 0
}

apply_settings
apply_permissions
ensure_adbd
launch_app com.tailscale.ipn
sleep 3
click_dialog_shell
# QQ once at boot for auto-reply keepalive, then back home
launch_app com.tencent.mobileqq
sleep 2
input keyevent 3

# 80% charge cap: suspend charging input at >=80, resume at <=75
apply_charge_cap() {
  B=/sys/class/power_supply/battery
  cap=$(cat $B/capacity 2>/dev/null)
  [ -z "$cap" ] && return
  if [ "$cap" -ge 80 ]; then
    echo 1 > $B/input_suspend 2>/dev/null
  elif [ "$cap" -le 75 ]; then
    echo 0 > $B/input_suspend 2>/dev/null
  fi
}

log "initial setup done"

# Guardian loop: fast checks first 5 minutes (dialog), then steady
tick=0
while true; do
  tick=$((tick+1))
  if [ $tick -le 60 ]; then sleep 5; else sleep 30; fi
  apply_settings
  apply_charge_cap
  # dialog check every tick in first 5min, then every 4th tick
  if [ $tick -le 60 ] || [ $((tick % 4)) -eq 0 ]; then
    click_dialog_shell
  fi
  ensure_adbd
  if ! pidof com.tailscale.ipn >/dev/null 2>&1; then
    log "tailscale down, restarting"
    apply_permissions
    launch_app com.tailscale.ipn
    sleep 2
    input keyevent 3
  fi
  # re-apply permissions hourly-ish
  if [ $((tick % 120)) -eq 0 ]; then apply_permissions; log "guardian tick $tick ok"; fi
done
