package com.dashixiong.xiaoshimei;
import android.app.*;
import android.content.*;
import android.os.*;
// 免root熄屏唤醒：来消息自动亮屏+滑动解锁(无锁屏密码时)，解锁后再打开QQ回复。
// 有锁屏密码/图案/指纹强认证时系统不允许任何应用自动解锁，只能亮屏提示，软件内已如实提示买家。
// 作者：大师兄罗嘉瑞和可爱的小师妹
class Wake {
    static PowerManager.WakeLock wl;
    static int refs=0;
    // 发送前重新亮屏:排队久了屏幕已熄,旧唤醒锁早过期,是sent=false主因
    static synchronized void acquire(Context c){
        try{
            PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
            if(pm!=null){
                if(wl==null) wl=pm.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK|PowerManager.ACQUIRE_CAUSES_WAKEUP,"dashixiong:wake");
                wl.setReferenceCounted(false); wl.acquire(120000);
            }
            refs++;
            if("rootnolsp".equals(c.getSharedPreferences("config",0).getString("mode","root")))
                new Thread(()->KeepAlive.runSu("input keyevent 224; wm dismiss-keyguard")).start();
        }catch(Throwable ignored){}
    }
    static boolean secure(Context c){
        try{ KeyguardManager km=(KeyguardManager)c.getSystemService(Context.KEYGUARD_SERVICE);
            return km!=null && km.isDeviceSecure(); }catch(Throwable t){ return false; }
    }
    static boolean locked(Context c){
        try{ KeyguardManager km=(KeyguardManager)c.getSystemService(Context.KEYGUARD_SERVICE);
            return km!=null && km.isKeyguardLocked(); }catch(Throwable t){ return false; }
    }
    static boolean interactive(Context c){
        try{ PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
            return pm!=null && pm.isInteractive(); }catch(Throwable t){ return true; }
    }
    // 亮屏并解锁，完成后执行 after（打开QQ聊天）。已亮屏解锁则立即执行。
    static void wakeThen(final Context c, final Runnable after){
        acquire(c);
        if(interactive(c) && !locked(c)){ after.run(); return; }
        new Thread(()->{
            try{
                // 1) 唤醒锁带 ACQUIRE_CAUSES_WAKEUP：熄屏直接点亮
                // 已acquire,保持亮屏到回复发完,发送后release()立即允许熄屏
                // 2) 透明唤醒页：setTurnScreenOn+requestDismissKeyguard(滑动锁直接解)
                Intent i=new Intent(c,WakeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
                try{ c.startActivity(i); }catch(Throwable ignored){}
                // 3) 全屏通知兜底：后台拉起被拦时系统用它点亮并拉起唤醒页
                fullScreenNotify(c);
                // 4) 轮询解锁状态：还锁着且无密码就无障碍上滑解锁
                long deadline=System.currentTimeMillis()+7000;
                while(System.currentTimeMillis()<deadline){
                    if(interactive(c) && !locked(c)) break;
                    if(!secure(c) && AccessService.instance!=null) AccessService.instance.swipeUp();
                    Thread.sleep(800);
                }
                Thread.sleep(400);
            }catch(Throwable ignored){}
            after.run();
        }).start();
    }
    static synchronized void release(){
        if(refs>0) refs--;
        if(refs>0) return;
        try{ if(wl!=null&&wl.isHeld()) wl.release(); }catch(Throwable ignored){}
    }
    static void fullScreenNotify(Context c){
        try{
            NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
            if(nm==null) return;
            if(Build.VERSION.SDK_INT>=26)
                nm.createNotificationChannel(new NotificationChannel("wake","来消息亮屏",NotificationManager.IMPORTANCE_HIGH));
            Intent i=new Intent(c,WakeActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi=PendingIntent.getActivity(c,43,i,
                PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b=Build.VERSION.SDK_INT>=26
                ? new Notification.Builder(c,"wake") : new Notification.Builder(c);
            Notification n=b.setContentTitle("罗嘉瑞自动回复")
                .setContentText(secure(c)?"有锁屏密码，无法自动解锁，请解锁后自动回复":"来消息，正在亮屏自动回复")
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setCategory(Notification.CATEGORY_CALL)
                .setPriority(Notification.PRIORITY_HIGH)
                .setFullScreenIntent(pi,true)
                .setAutoCancel(true).setTimeoutAfter(10000).build();
            nm.notify(43,n);
        }catch(Throwable ignored){}
    }
}
