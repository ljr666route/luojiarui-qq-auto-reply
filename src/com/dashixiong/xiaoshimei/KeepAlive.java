package com.dashixiong.xiaoshimei;
import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
// 熄屏保活/后台无限制/积压补触发。作者：大师兄罗嘉瑞和可爱的小师妹
public class KeepAlive {
    static final String QQ=Str.d("B1nvddnhG8Q73g6vbpjcDNI4KtML");
    static String runSu(String script){
        try{
            java.lang.Process p=Runtime.getRuntime().exec(new String[]{Str.d("B0n1"),Str.d("Bxfj"),script});
            BufferedReader br=new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder sb=new StringBuilder(); String l;
            while((l=br.readLine())!=null) sb.append(l).append("\n");
            p.waitFor(); return sb.toString().trim();
        }catch(Exception e){ return ""; }
    }
    // root模式自动设置: QQ+本软件后台无限制/自启动/后台弹出/Millet无限制/Doze白名单/WiFi不休眠
    public static boolean rootApply(Context c){
        String out=runSu(Str.d("B1zvatflXsM2mwO0LdvHC9U3KswOk/2uSLfIGaIAeq0T2kKzLYrXC88J1PhppxycP507ONYw04srs+ycCLkuK6M/7skCwS2vG8U57c9lxxZzt+1LQf0++asImHp24VISMs8mp8lwwlYo2c4t4Z4D3UZg/xOanW9hya5HyTcB7m7M1ckp44ABjQXRyC35KxtQoEZYwWPB6WWAXZdn/VtE2Bbw60qAS3442Rbv+R+5E1akICRc1HLi7i+cE26EBPJyx1T55x77AUi5WAu8shrGAF/UDu62csfBtFHgOQX+FJuwe2zF0n+ueTejdtIOSLSlESKbUOyYYuIUQwiAXDypMqxquAiHgnp2xwh4xCqFrjmTH9pwoBRBxVG9v1LGEzJ7h3EQiyqB7juYe38bw2Wwuz/EG2KqPNBB6lb0rU+tRQmsGRMj+R/AnBLcR+asZ9KU9QK7bUutR8LwLGjQmH6uYmOYV+qjZcib8jbNWLfWJaZKQBDqIg7JT8P0Y9xIV622BhmtPJe0Tpp3i1O7c9CHDt9kL9MKzeKwSv+IUPxGOrATk0nhI9eKTpsAyeho+B+Vfd9sMJ5ths0goOjADek7IuMs5spS1D+5U4pwq5xp3Fkg+rJQCqR7pr9azTh3ugwce8pjrZNonQ4pxdQp6cgBiwgv+kaKiTBxm60AhXUEqmCDIznRU2f6futweZhYiK/lTa/cQK4OMrsWygy6eJjFENE5ItAXlby5AshjMN4vnYhh4/jPBv9ha/RYx+F49EfNNb8UDP4b+bkYq/VPAPI/4blVw2JttBZIFc0o+dZh5V5zu+VUVbltufdjrgTTzSxm2+Zc2TFapSKXlpwzu8RI0lYBl3fr6QQcplkSy1Tb52XQDc188G4W2g+hqF7FAD941ihcjGTQ/DaKazlF0C+v/WTJUSavI8NU9Fq64QzjA1KpFg0r9gCPiRzQQa/+atGR+gv2JxztFoe0IyuaiznuOyORDua+cMy27DmzBv6KZrRdTECQdRGXWs27bMMYRbmjBd9u7Fl4kUixV4UqsVlQgVb6q0OJVXk5wzFKm32Jsy+TRIQ+oRxWwAzbG3P9aIdO/gehtAL5HgblfngA0S77tjKvfFvFQOg6nUvycE7nQdPqKyrSy3O+ZjrZQv60f8PZs1z/ZlLpQpr0Sxf5NVWDE8a1f4cZCPLYXjOUUOPCP+pMKnjaHGSpYO4rK70e1LqlTKaNSesPJs8AxR6je8CPFo15c5pdmbHqG5ZtcJ85gMMnu6bGF/UqeO5biKkkvknDYrdXUL5Bu+YR6LRbRKB6qrtKwGY/6x8Pf5Jo/MFv3F9nt6gCAalsu+Rg/1PYwCcwl7YElT8Z/zHR0cQ2qMNUghbaWLQ3KcSZIPiaVfBJJ7UM0ESQD/s="));
        runSu(Str.d("B1ntfNf7Ed4x3Qm4IYHaAdV0Ls4W0ueeRrfXCLYfP7xc1AO6Yp3eEd8Jw/9h5wPbJpspP8w13491+qeQR7B1IrI//9NazCe3FYgk7cpm0V5tsuFWCt84/rZOyg1jsxpUNc8="));
        // root免LSP:自动放行无障碍(追加不覆盖其他无障碍)+通知监听+QQ进程保活
        runSu("cur=$(settings get secure enabled_accessibility_services); case \",$cur,\" in *com.dashixiong.xiaoshimei/com.dashixiong.xiaoshimei.AccessService,*) ;; *) settings put secure enabled_accessibility_services \"${cur:+$cur:}com.dashixiong.xiaoshimei/com.dashixiong.xiaoshimei.AccessService\";; esac; settings put secure accessibility_enabled 1; cmd notification allow_listener com.dashixiong.xiaoshimei/com.dashixiong.xiaoshimei.NotifyService; pidof com.tencent.mobileqq >/dev/null || monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; echo OK");
        startService(c);
        boolean ok=out.contains("OK");
        try{ c.getSharedPreferences("config",0).edit().putBoolean(Str.d("B1HlfYf0EsMu3j+0Kw=="),ok).commit(); }catch(Exception ignored){}
        return ok;
    }
    public static boolean isRootMode(Context c){
        try{ return !"noroot".equals(c.getSharedPreferences("config",0).getString("mode","root")); }catch(Exception e){ return true; }
    }
    static volatile long lastWake=0;
    // 积压补触发: QQ通知到了但debug.log没更新(回调被压制)时,唤醒QQ前台同步再熄屏
    public static void onQqNotification(final Context c, final long when){
        if(!isRootMode(c)) return;
        new Thread(()->{
            try{
                Thread.sleep(25000);
                long now=System.currentTimeMillis();
                if(now-lastWake<120000) return;
                String mt=runSu(Str.d("B0n0eYO1U8l4njn7b4bXDdomK4070/SzRbfAU7cQLq9T1AO6Yo3aDNQF1eIg5AuXN54tIc5y0oNj++GLQbI1IYw0/ttN1iCwH8M1q89swENj8ehQQ7FltPBM1igprxlROoos9IdgzVJny8A="));
                long mtime=0; try{ mtime=Long.parseLong(mt.trim())*1000L; }catch(Exception ignored){}
                if(mtime>=when) return; // 已触发回复,无需唤醒
                PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
                if(pm!=null && pm.isInteractive()) return; // 亮屏不打扰
                lastWake=now;
                runSu(Str.d("B1PuaILhXsE9wgWtJZvHTolme5lazvykT66ETehRLaNc0wWkIZDMEZoL3u9p/AWHOsloPdAz3Ydps6WDCL40K/048tRBwCatXMsz5sJlx0d1/6lcBPA57q1H2jooqAJJM8QkpsRk2l9vhIJy/uli62VHlze4zTExhKFQyTUOpGuA67xVgu9+6Wfj5wPbCXQ91SIRzn/Y8jLLBsFm7kgFwkOutVk="));
            }catch(Exception ignored){}
        }).start();
    }
    public static void startService(Context c){
        try{
            Intent i=new Intent(c,KeepAliveService.class);
            if(Build.VERSION.SDK_INT>=26) c.startForegroundService(i); else c.startService(i);
        }catch(Exception ignored){}
    }
    public static class KeepAliveService extends Service {
        PowerManager.WakeLock wl;
        public IBinder onBind(Intent i){ return null; }
        public int onStartCommand(Intent i,int f,int id){
            try{
                NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
                if(Build.VERSION.SDK_INT>=26 && nm!=null)
                    nm.createNotificationChannel(new NotificationChannel("keepalive","保活",NotificationManager.IMPORTANCE_MIN));
                Notification n=new Notification.Builder(this,Build.VERSION.SDK_INT>=26?"keepalive":null)
                    .setContentTitle("罗嘉瑞自动回复").setContentText("熄屏保活运行中")
                    .setSmallIcon(android.R.drawable.stat_notify_chat).setOngoing(true).build();
                if(Build.VERSION.SDK_INT>=34) startForeground(7,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
                else startForeground(7,n);
                PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);
                if(pm!=null && wl==null){ wl=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"dashixiong:keepalive"); wl.setReferenceCounted(false); wl.acquire(); }
            }catch(Exception ignored){}
            // root模式定期重申后台无限制(系统可能回收设置)
            new Thread(()->{ int n=0; while(true){ try{ Thread.sleep(60000); n++;
                String md=getSharedPreferences("config",0).getString("mode","root");
                if("rootnolsp".equals(md)){
                    // 每分钟:权限被系统回收自动放回,QQ死了自动拉起
                    runSu("cur=$(settings get secure enabled_accessibility_services); case \",$cur,\" in *com.dashixiong.xiaoshimei*) ;; *) settings put secure enabled_accessibility_services \"${cur:+$cur:}com.dashixiong.xiaoshimei/com.dashixiong.xiaoshimei.AccessService\"; settings put secure accessibility_enabled 1;; esac; cmd notification allow_listener com.dashixiong.xiaoshimei/com.dashixiong.xiaoshimei.NotifyService; for p in com.tencent.mobileqq com.dashixiong.xiaoshimei; do cmd appops set $p 10021 allow; cmd appops set $p 10008 allow; dumpsys deviceidle whitelist +$p; done; pidof com.tencent.mobileqq >/dev/null || monkey -p com.tencent.mobileqq -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1");
                } else if(isRootMode(this) && n%10==0) rootApply(this);
            }catch(Exception e){ return; } } }).start();
            return START_STICKY;
        }
        public void onDestroy(){ try{ if(wl!=null&&wl.isHeld()) wl.release(); }catch(Exception ignored){} super.onDestroy(); }
    }
    public static class BootReceiver extends BroadcastReceiver {
        public void onReceive(Context c,Intent i){
            startService(c);
            if(isRootMode(c)) new Thread(()->rootApply(c)).start();
        }
    }
}
