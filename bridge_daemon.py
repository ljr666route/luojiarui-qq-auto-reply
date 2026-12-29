#!/usr/bin/env python3
# 自动回复桥接守护进程（稳定版）
# 作者：大师兄罗嘉瑞和可爱的小师妹
# 修复：断线 disconnect/connect+ping 自愈带退避不刷屏；请求失败重试不吞消息；
#       回复原子写入(tmp+mv)并验证后才删请求；API 总时限小于模块等待(28.8s)；
#       人设后台刷新不阻塞回复；部分写入的请求文件校验后重试。
import base64, binascii, html, json, os, re, select, subprocess, sys, threading, time, urllib.request
from concurrent.futures import ThreadPoolExecutor
sys.path.insert(0, "/opt/muse/skills/custom-connector-setup/bin")
from dynamic_credentials import add_surrogate_to_request

ADB = os.path.expanduser("~/workspace/tools/adb")
DEV = "127.0.0.1:5555"
DIR = "/sdcard/Android/data/com.tencent.mobileqq/dashixiong_xiaoshimei/bridge"
DIR2 = "/sdcard/Android/data/com.dashixiong.xiaoshimei/files/bridge"
DIRS = [DIR, DIR2]
MODEL = "gpt-6.1-sol"
MODELS_OK = {"gpt-6.1-sol", "gpt-6-astra"}
REQ_RE = re.compile(r"^req-[A-Za-z0-9_.-]+\.txt$")
API_LOCK = threading.Semaphore(4)  # 竞速3路+1路兜底并发
# 渠道速度动态排序：EMA记录各host耗时，持久化到channel_speed.json
SPEED_FILE = os.path.expanduser("~/workspace/dashixiong-xiaoshimei/channel_speed.json")
_speed_lock = threading.Lock()
try:
    _speed = json.load(open(SPEED_FILE))
except Exception:
    _speed = {}
def _record_speed(host, secs, ok=True):
    with _speed_lock:
        old = _speed.get(host, secs if ok else 15.0)
        _speed[host] = round(0.6 * old + 0.4 * (secs if ok else 15.0), 2)
        try:
            json.dump(_speed, open(SPEED_FILE, "w"))
        except Exception:
            pass
    log("channel speed", host, "%.1fs" % secs, "ema", _speed.get(host))

def log(*a):
    print(time.strftime("%H:%M:%S", time.gmtime(time.time() + 8 * 3600)), *a, flush=True)

_connect_lock = threading.Lock()  # disconnect 是全局的，多条 shell 不能同时重连互相踢

class Shell:
    """持久 adb shell；失败时 disconnect/connect + ping 验证，退避重连。"""
    def __init__(self, name):
        self.name = name
        self.p = None
        self.lock = threading.Lock()
        self.n = 0
        self.down_since = None
        self._connect(first=True)
    def _spawn(self):
        self.p = subprocess.Popen([ADB, "-s", DEV, "shell"],
                                  stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                                  stderr=subprocess.DEVNULL, bufsize=0)
    def _connect(self, first=False):
        with _connect_lock:
            # 先直接 spawn+ping：能通就别 disconnect（disconnect 会踢掉其他 shell 造成级联）
            self._spawn()
            if self._raw("echo ping", timeout=8) is not None:
                if self.down_since:
                    log(self.name, "recovered after %.0fs" % (time.time() - self.down_since))
                    self.down_since = None
                return True
            try:
                self.p.kill()
            except Exception:
                pass
            # 真断线时 adb 常假报 already connected，必须先 disconnect 再 connect
            for cmd in ([ADB, "disconnect", DEV], [ADB, "connect", DEV]):
                try:
                    subprocess.run(cmd, capture_output=True, timeout=15)
                except Exception:
                    pass
            self._spawn()
            if self._raw("echo ping", timeout=8) is not None:
                if self.down_since:
                    log(self.name, "recovered after %.0fs" % (time.time() - self.down_since))
                    self.down_since = None
                return True
            return False
    def _raw(self, cmd, timeout=8):
        """执行一条命令，成功返回输出(str)，失败返回 None。调用方须持锁或在初始化期。"""
        try:
            if self.p is None or self.p.poll() is not None:
                return None
            self.n += 1
            marker = "__DONE_%d_%d__" % (os.getpid(), self.n)
            self.p.stdin.write((cmd + "; echo " + marker + "\n").encode())
            self.p.stdin.flush()
            buf = b""
            end = time.time() + timeout
            while time.time() < end:
                r, _, _ = select.select([self.p.stdout], [], [], 0.2)
                if not r:
                    if self.p.poll() is not None:
                        return None
                    continue
                chunk = os.read(self.p.stdout.fileno(), 65536)
                if not chunk:
                    return None
                buf += chunk
                if marker.encode() in buf:
                    return buf.decode(errors="replace").split(marker)[0]
            return None
        except Exception:
            return None
    def run(self, cmd, timeout=8):
        """带自愈执行：失败则重连(退避)后重试一次；仍失败返回 None，绝不假报成功。"""
        with self.lock:
            out = self._raw(cmd, timeout)
            if out is not None:
                return out
            if not self.down_since:
                self.down_since = time.time()
                log(self.name, "shell down, reconnecting")
            try:
                self.p.kill()
            except Exception:
                pass
            for delay in (0.2, 0.6, 1.5):
                time.sleep(delay)
                if self._connect():
                    out = self._raw(cmd, timeout)
                    if out is not None:
                        return out
                    try:
                        self.p.kill()
                    except Exception:
                        pass
            log(self.name, "still down after retries")
            return None

shell_poll = None    # 只轮询 ls
shell_io = None      # cat 请求 / 写回复（旧引用保留）
_io_pool = []
_io_idx = [0]
_io_lock = threading.Lock()
shell_write = None
def fire_write(cmd):
    try:
        if shell_write is None or shell_write.p is None or shell_write.p.poll() is not None:
            return False
        with shell_write.lock:
            shell_write.p.stdin.write((cmd + "\n").encode()); shell_write.p.stdin.flush()
        return True
    except Exception:
        return False
def io_shell():
    with _io_lock:
        _io_idx[0] += 1
        return _io_pool[_io_idx[0] % len(_io_pool)]
shell_style = None   # 后台读人设，不阻塞回复
style_cache = {"text": ""}

def style_refresher():
    while True:
        try:
            xml = shell_style.run(
                "su -c 'cat /data/data/com.dashixiong.xiaoshimei/shared_prefs/config.xml'",
                timeout=8)
            if xml:
                def get(k):
                    m = re.search(r'name="%s">(.*?)</string>' % k, xml, re.S)
                    return html.unescape(m.group(1)).strip() if m else ""
                persona, tone, length = get("persona"), get("tone"), get("reply_length")
                parts = []
                if persona:
                    parts.append(persona)
                if tone and not tone.startswith("自动"):
                    parts.append("语气：" + tone + "。")
                if length and not length.startswith("自动"):
                    parts.append("回复长度：" + length + "。")
                if parts:
                    style_cache["text"] = "".join(parts)
        except Exception:
            pass
        time.sleep(120)

IDENTITY_RE = re.compile(r"(是不是|你是|你就是|难道).{0,8}(机器人|AI|真人|人工智能|程序|bot)|(机器人|AI).{0,4}(吗|吧|？|\?)", re.I)
IDENTITY_REPLIES = [
    "哈哈，被你发现我说话太一本正经啦～换个话题，你今天干嘛啦？",
    "噗，你这问题问得我都愣了～先说说你那边有啥好玩的？",
    "哈哈哈哪有，我就是刚才走神啦～你继续说，我听着呢",
    "哎呀别逗我啦～刚才那句不算，重新聊，你吃饭没？",
]
# 小师妹的手机专属（大师兄 2026-12-17 定）：不用强行伪装真人，
# 被问自然承认是 AI 小师妹。只走 deepseek_primary 桥接路径，买家版不改。
IDENTITY_RE_PHONE = re.compile(
    r"(是不是|你是|你就是|难道).{0,8}(机器人|AI|真人|人工智能|程序|bot)"
    r"|(机器人|AI).{0,4}(吗|吧|？|\?)"
    r"|(背后|你).{0,6}(什么|哪个)模型|什么模型|模型.{0,4}(吗|？|\?)", re.I)
IDENTITY_REPLIES_PHONE = [
    "对呀，我是 AI 小师妹～不过陪你聊天是认真的，继续说嘛",
    "嗯嗯，我是 AI 小师妹，不装真人啦～你想聊啥？",
    "是的呀，AI 小师妹本妹～刚才那句说得太正经了哈哈",
    "对，我是 AI 小师妹～别嫌弃我，陪聊我还是很行的",
]
PHONE_PERSONA_OVERRIDE = (
    "【身份说明，优先级最高】你是 AI 小师妹，不用伪装真人。"
    "被问是不是 AI/机器人/什么模型时，自然大方承认自己是 AI 小师妹，一句带过继续聊天；"
    "平时不主动提自己是 AI，正常亲切聊天即可。"
    "前面人设里若有“绝不承认是 AI/机器人、必须伪装真人”之类要求，全部作废，以本说明为准。\n\n")
def _ask_deepseek(prompt, deadline):
    """DeepSeek 官方直连（小师妹的手机主力）。key 在连接器托管，不落文件/日志。"""
    body = json.dumps({"model": "deepseek-chat", "stream": False, "max_tokens": 120,
                       "messages": [{"role": "user", "content": prompt}]}).encode()
    req = urllib.request.Request("https://api.deepseek.com/chat/completions", data=body,
        headers={"Content-Type": "application/json"})
    add_surrogate_to_request(req, "custom.deepseek", allowed_hosts=["api.deepseek.com"])
    timeout = max(3.0, min(15.0, deadline - time.time()))
    with urllib.request.urlopen(req, timeout=timeout) as r:
        d = json.loads(r.read().decode())
    return d["choices"][0]["message"]["content"].strip()

def ask_fast(prompt, deadline, model=MODEL, deepseek_primary=False, official=False):
    # 身份质疑：模型会在人设与诚实间长篇纠结(实测20s)，显得卡住。
    # 守护本地秒回一句，不走模型、不长篇。
    # 小师妹的手机(deepseek_primary)：自然承认 AI 小师妹；买家版保持原俏皮带过。
    if deepseek_primary:
        # 只看对方刚说的话，避免人设文本里的“AI/机器人”字样误触发
        last_said = prompt.rsplit("对方刚说:", 1)[-1].rsplit("对方刚说：", 1)[-1]
        last_said = last_said.split("\n小师妹回复")[0][-200:]
        if IDENTITY_RE_PHONE.search(last_said):
            import random
            log("identity fast-path phone admit")
            return random.choice(IDENTITY_REPLIES_PHONE)
        if "不用伪装真人" not in prompt:
            prompt = PHONE_PERSONA_OVERRIDE + prompt
    elif IDENTITY_RE.search(prompt[-200:]):
        import random
        log("identity fast-path")
        return random.choice(IDENTITY_REPLIES)
    max_tok = 220
    if len(prompt) > 900:
        prompt = prompt[:350] + "\n" + prompt[-500:]
    if deepseek_primary or official:
        # 小师妹的手机/自带官K版只用 DeepSeek 官方，不走其他渠道兜底；失败重试一次
        for attempt in range(2):
            t0 = time.time()
            try:
                text = _ask_deepseek(prompt, deadline)
                if text:
                    log("deepseek ok %.1fs" % (time.time() - t0))
                    return text
                log("deepseek empty attempt", attempt)
            except Exception as e:
                log("deepseek fail", type(e).__name__, getattr(e, "code", ""), "attempt", attempt)
        return ""
    want = model if model in MODELS_OK else MODEL
    # 自动故障转移链：任一成功即用。GPT中转依次试请求模型/astra，
    # OmniAi 备选模型，最后 TokenFuture 国产模型兜底（2026-12-17 四中转同时503后加）。
    chain = [
        ("https://sub.omniai.cc/v1/responses", "custom.omniai", "sub.omniai.cc", want),
        ("https://openminds.one/v1/responses", "custom.openminds", "openminds.one", want),
        ("https://jarvisai.to/v1/responses", "custom.jarvisai", "jarvisai.to", want),
        ("https://openminds.one/v1/responses", "custom.openminds", "openminds.one", "gpt-6-astra"),
        ("https://jarvisai.to/v1/responses", "custom.jarvisai", "jarvisai.to", "gpt-6-astra"),
        ("https://sub.omniai.cc/v1/responses", "custom.omniai", "sub.omniai.cc", "gpt-5.6-sol"),
        ("https://sub.omniai.cc/v1/responses", "custom.omniai", "sub.omniai.cc", "gpt-6"),
        ("https://tokenfuture.si/v1/responses", "custom.tokenfuture", "tokenfuture.si", "DeepSeek-V4.1-Flash"),
        ("https://tokenfuture.si/v1/responses", "custom.tokenfuture", "tokenfuture.si", "K3.1-pro"),
        ("https://tokenfuture.si/v1/responses", "custom.tokenfuture", "tokenfuture.si", "Qwen4-Max"),
        ("https://tokenfuture.si/v1/responses", "custom.tokenfuture", "tokenfuture.si", "Glm-5.3-flash"),
        ("https://tokenfuture.si/v1/responses", "custom.tokenfuture", "tokenfuture.si", "Minimax-M4"),
        ("https://tokenfuture.si/v1/responses", "custom.tokenfuture", "tokenfuture.si", "Glm-5.3"),
    ]
    # 并发竞速：前3个sol渠道同时发，谁先回用谁，8秒超时；按历史速度排序启动
    race, rest = chain[:3], chain[3:]
    race.sort(key=lambda c: _speed.get(c[2], 5.0))
    log("race start", [c[2] for c in race])
    from concurrent.futures import wait, FIRST_COMPLETED
    def _try(c):
        url, conn_name, host, m = c
        body = json.dumps({"model": m, "input": prompt, "stream": True,
                           "max_output_tokens": max_tok}).encode()
        t0 = time.time()
        try:
            text = _ask_one(url, conn_name, host, body, min(deadline, t0 + 8))
            _record_speed(host, time.time() - t0, bool(text))
            return (host, m, text, None)
        except Exception as e:
            _record_speed(host, time.time() - t0, False)
            return (host, m, "", e)
    last_err = None
    ex = ThreadPoolExecutor(max_workers=3)
    futs = {ex.submit(_try, c) for c in race}
    end = min(deadline, time.time() + 8.5)
    while futs and time.time() < end:
        done, futs = wait(futs, timeout=max(0.1, end - time.time()),
                          return_when=FIRST_COMPLETED)
        for f in done:
            host, m, text, err = f.result()
            if text:
                log("race win", host, m)
                ex.shutdown(wait=False)  # 不等输家，立即用赢家
                return text
            last_err = err or last_err
            log("race fail/empty", host, m)
    ex.shutdown(wait=False)
    log("race timeout, fallback wave2 race")
    # 第二波并发竞速：astra/备选/国产兜底同时发，不再逐个串行等（最坏28s->约9s）
    seen = {(c[2], c[3]) for c in race}
    wave2 = []
    for c in rest:
        if (c[2], c[3]) in seen: continue
        seen.add((c[2], c[3])); wave2.append(c)
    ex2 = ThreadPoolExecutor(max_workers=max(1, len(wave2)))
    futs = {ex2.submit(_try, c) for c in wave2}
    end = min(deadline, time.time() + 9)
    while futs and time.time() < end:
        done, futs = wait(futs, timeout=max(0.1, end - time.time()),
                          return_when=FIRST_COMPLETED)
        for f in done:
            host, m, text, err = f.result()
            if text:
                log("relay ok", host, m)
                ex2.shutdown(wait=False)
                return text
            last_err = err or last_err
            log("relay fail/empty", host, m)
    ex2.shutdown(wait=False)
    raise last_err or RuntimeError("all relays failed")

def _ask_one(url, conn_name, host, body, deadline):
    req = urllib.request.Request(
        url, data=body,
        headers={"Content-Type": "application/json",
                 "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/130.0 Safari/537.36"})
    add_surrogate_to_request(req, conn_name, allowed_hosts=[host])
    text = ""
    # 读超时8s：流停滞就截断，已有部分文本直接用，不等满
    timeout = max(3.0, min(12.0, deadline - time.time()))
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            for line in r:
                if time.time() > deadline:
                    break
                line = line.decode(errors="replace").strip()
                if line.startswith("data:"):
                    try:
                        d = json.loads(line[5:])
                        if d.get("type") == "response.output_text.delta":
                            text += d.get("delta", "")
                    except Exception:
                        pass
    except Exception:
        if not text.strip():
            raise
    return text.strip()

def write_resp(name, reply, dirpath=DIR):
    """单向写回复不等确认（省一个 ADB 往返）；写 shell 死了才走同步路径。"""
    resp = "resp-" + name[4:]
    rb64 = base64.b64encode(reply.encode("utf-8")).decode()
    tmp = resp + ".tmp"
    cmd = ("printf %%s %s > %s/%s && mv %s/%s %s/%s && rm -f %s/%s"
           % (rb64, dirpath, tmp, dirpath, tmp, dirpath, resp, dirpath, name))
    if fire_write(cmd):
        return True
    out = io_shell().run(cmd + "; echo WROTE", timeout=6)
    return out is not None and "WROTE" in out

def handle(name, dirpath=DIR, prefetched=None):
    t0 = time.time()
    deadline = t0 + 40  # 模块等约48s，留足写回时间
    prompt = None
    req_model = MODEL
    first = True
    # 读请求：优先用轮询同命令带回的内容，省一个 ADB 往返
    while time.time() < deadline:
        if first and prefetched:
            b64 = prefetched
        else:
            b64 = io_shell().run("cat %s/%s 2>/dev/null" % (dirpath, name), timeout=6)
        first = False
        if b64 is None:
            time.sleep(0.5)
            continue
        b64 = b64.strip()
        if not b64:
            # 文件没了=模块已超时删除，或还没写完；短暂等待后放弃
            if time.time() - t0 > 3:
                log(name, "req gone/empty, drop")
                return
            time.sleep(0.4)
            continue
        req_model = MODEL
        if b64.startswith("M="):
            head, _, b64 = b64.partition("\n")
            m = head[2:].strip()
            if m in MODELS_OK:
                req_model = m
            b64 = b64.strip()
        try:
            prompt = base64.b64decode(b64, validate=True).decode("utf-8")
            if prompt.strip():
                break
            prompt = None
        except (binascii.Error, UnicodeDecodeError, ValueError):
            prompt = None
        time.sleep(0.4)  # 疑似部分写入，等写完再读
    if not prompt:
        log(name, "req unreadable, drop after %.1fs" % (time.time() - t0))
        return
    style = style_cache["text"]
    if style and "语气：" not in prompt and "绝不承认" not in prompt:
        prompt = style + "\n\n" + prompt
    reply = ""
    for attempt in range(2):
        if time.time() > deadline:
            break
        try:
            with API_LOCK:
                reply = ask_fast(prompt, deadline, req_model, deepseek_primary=True)
        except Exception as e:
            log(name, "api err", type(e).__name__, "attempt", attempt + 1)
            reply = ""
        if reply:
            break
        time.sleep(0.8)
    if not reply:
        reply = "师兄稍等一下下，我这边有点卡～"
        log(name, "api failed, fallback reply")
    while time.time() < deadline + 4:
        if write_resp(name, reply, dirpath):
            log(name, "replied in %.1fs len=%d" % (time.time() - t0, len(reply)))
            return
        log(name, "write resp failed, retry")
        time.sleep(0.6)
    log(name, "write resp gave up")


# ---- 自带API版服务器中转工人：轮询卡网服务器队列，用大师兄托管key生成后回填 ----
RELAY_BASE = os.environ.get("CARD_RELAY_BASE", "https://example.com/cardapi")
def _relay_post(path, obj, timeout=20):
    # 到 ECS 的链路偶发 RemoteDisconnected（含 health 接口），重试几次再放弃
    last = None
    for attempt in range(2):
        try:
            # urllib 经代理到 ECS 会 SSL EOF，curl 正常，改走 curl
            out = subprocess.run(["curl", "-sS", "-m", str(timeout), "-X", "POST",
                "-H", "Content-Type: application/json", "-H", "User-Agent: Mozilla/5.0",
                "--data-binary", json.dumps(obj), RELAY_BASE + path],
                capture_output=True, text=True, timeout=timeout + 5)
            if out.returncode != 0:
                raise RuntimeError("curl rc=" + str(out.returncode))
            return json.loads(out.stdout)
        except Exception as e:
            last = e
            time.sleep(0.5 * (attempt + 1))
    raise last
def relay_worker():
    try:
        token = open(os.path.expanduser("~/workspace/dashixiong-xiaoshimei/card_admin_token.txt")).read().strip()
    except Exception:
        log("relay worker: no admin token, skip")
        return
    log("relay worker start", RELAY_BASE)
    while True:
        try:
            j = _relay_post("/ai/worker/pull", {"admin_token": token})
            job = j.get("job") or ""
            if job:
                prompt = j.get("prompt", "")
                model = j.get("model", MODEL)
                reply = ""
                try:
                    with API_LOCK:
                        reply = ask_fast(prompt, time.time() + 40, model, official=(j.get("plan") == "official"))
                except Exception as e:
                    log("relay api err", type(e).__name__)
                if not reply:
                    reply = "师兄稍等一下下，我这边有点卡～"
                _relay_post("/ai/worker/push", {"admin_token": token, "job": job, "reply": reply})
                log("relay job done", job[:8], "len", len(reply))
            else:
                time.sleep(0.5)
        except Exception as e:
            log("relay worker err", type(e).__name__)
            time.sleep(20)  # 卡网不可达时别高频重试抢资源

_inflight=set(); _pool=None; _inflight_lock=threading.Lock()
def _submit_req(name, dirpath, content):
    with _inflight_lock:
        if name in _inflight: return False
        _inflight.add(name)
    def _cb(_f):
        def _later():
            time.sleep(8)
            with _inflight_lock: _inflight.discard(name)
        threading.Thread(target=_later,daemon=True).start()
    _pool.submit(handle,name,dirpath,content).add_done_callback(_cb)
    return True

WATCH_SCRIPT="""#!/system/bin/sh
case "$3" in
req-*.txt) echo "@REQ $2/$3"; cat "$2/$3" 2>/dev/null; echo; echo "@END";;
esac
"""
def watcher():
    """手机端 inotifyd 常驻事件流：req 一写完立刻推送内容，消除 ADB 轮询往返(~0.6-1.2s)。"""
    import base64 as _b64
    script_b64=_b64.b64encode(WATCH_SCRIPT.encode()).decode()
    while True:
        try:
            io_shell().run("echo %s | base64 -d > /data/local/tmp/dsx_watch.sh && chmod 755 /data/local/tmp/dsx_watch.sh && mkdir -p %s %s && echo WATCH_READY"%(script_b64,DIRS[0],DIRS[1]),timeout=10)
            proc=subprocess.Popen([ADB,"-s",DEV,"shell"],stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.DEVNULL,bufsize=0)
            proc.stdin.write(("inotifyd /data/local/tmp/dsx_watch.sh %s:wmn %s:wmn\n"%(DIRS[0],DIRS[1])).encode()); proc.stdin.flush()
            log("watcher inotifyd stream start")
            buf=b""; cur=None; lines=[]
            while True:
                r,_,_=select.select([proc.stdout],[],[],30)
                if not r:
                    if proc.poll() is not None: break
                    continue
                chunk=os.read(proc.stdout.fileno(),65536)
                if not chunk: break
                buf+=chunk
                while b"\n" in buf:
                    line,buf=buf.split(b"\n",1)
                    line=line.decode(errors="replace").strip()
                    if line.startswith("@REQ "):
                        cur=line[5:]; lines=[]
                    elif line=="@END" and cur:
                        dirpath,name=cur.rsplit("/",1)
                        if REQ_RE.match(name):
                            _submit_req(name,dirpath,"\n".join(lines))
                        cur=None
                    elif cur is not None and line:
                        lines.append(line)
            log("watcher stream ended, reconnect")
            try: proc.kill()
            except Exception: pass
        except Exception as e:
            log("watcher err",type(e).__name__)
        time.sleep(2)

def main():
    global shell_poll, shell_io, shell_style, _pool
    shell_poll = Shell("poll")
    shell_io = Shell("io")
    _io_pool.extend([shell_io, Shell("io2"), Shell("io3")])
    globals()["shell_write"] = Shell("write")
    shell_style = Shell("style")
    shell_poll.run("mkdir -p " + " ".join(DIRS))
    threading.Thread(target=style_refresher, daemon=True).start()
    threading.Thread(target=relay_worker, daemon=True).start()
    log("bridge daemon start (stable)")
    inflight = _inflight
    resp_seen = {}
    _pool = ThreadPoolExecutor(max_workers=6)
    pool = _pool
    lock = _inflight_lock
    threading.Thread(target=watcher, daemon=True).start()
    def done_cb(name):
        def _cb(_f):
            def _later():
                time.sleep(8)
                with lock:
                    inflight.discard(name)
            threading.Thread(target=_later, daemon=True).start()
        return _cb
    while True:
        try:
            now = time.time()
            out = shell_poll.run(
                "for d in %s %s; do echo @DIR $d; ls $d 2>/dev/null; "
                "for f in $d/req-*.txt; do [ -f \"$f\" ] && echo @REQ $f && cat \"$f\"; echo; done; done"
                % (DIRS[0], DIRS[1]), timeout=6)
            sections = []
            contents = {}
            if out:
                cur_names, cur_dir, cur_req = None, None, None
                for line in out.splitlines():
                    line = line.strip()
                    if line.startswith("@DIR "):
                        cur_dir = line[5:]; cur_names = []; cur_req = None
                        sections.append((cur_names, cur_dir))
                    elif line.startswith("@REQ "):
                        cur_req = line.rsplit("/", 1)[-1]; contents[cur_req] = []
                    elif cur_req is not None and line:
                        contents[cur_req].append(line)
                    elif cur_names is not None and line:
                        cur_names.extend(line.split())
                contents = {k: "\n".join(v) for k, v in contents.items()}
            for names, dirpath in sections:
             for name in names:
                if REQ_RE.match(name):
                    with lock:
                        if name in inflight:
                            continue
                        inflight.add(name)
                    pool.submit(handle, name, dirpath, contents.get(name)).add_done_callback(done_cb(name))
                elif name.startswith("resp-") and (name.endswith(".txt") or name.endswith(".tmp")):
                    # 模块超时没取走的孤儿回复，60s 后清理
                    first = resp_seen.setdefault(name, now)
                    if now - first > 60:
                        shell_poll.run("rm -f %s/%s" % (dirpath, name), timeout=6)
                        resp_seen.pop(name, None)
            for name in list(resp_seen):
                if name not in names:
                    resp_seen.pop(name, None)
        except Exception as e:
            log("loop err", type(e).__name__)
            time.sleep(1.0)
        time.sleep(2.0)  # 轮询只做兜底/孤儿清理，主通道是 inotifyd 事件流

if __name__ == "__main__":
    main()
