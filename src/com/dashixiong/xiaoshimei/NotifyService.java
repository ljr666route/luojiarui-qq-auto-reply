package com.dashixiong.xiaoshimei;
import android.app.Notification;
import android.app.RemoteInput;
import android.content.Intent;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
// 无root：通知监听收 QQ 私信群聊，能快捷回复就直接回，不能就打开聊天让无障碍回。
// 作者：大师兄罗嘉瑞和可爱的小师妹
public class NotifyService extends NotificationListenerService {
    static final java.util.Set<String> doneKeys=java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    // 生成并行(3线程),发送串行(sendLock):单线程时一条sent=false堵住后面全部生成
    static final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newFixedThreadPool(3);
    static final Object sendLock=new Object();
    static volatile long lastNotifyAt=0;
    // 积压合并:同一会话只回最新一条,旧任务生成前/发送前检查到更新消息直接丢弃
    static final java.util.concurrent.ConcurrentHashMap<String,Long> latestSeq=new java.util.concurrent.ConcurrentHashMap<>();
    static final java.util.concurrent.ConcurrentHashMap<String,java.util.List<String>> pendingTexts=new java.util.concurrent.ConcurrentHashMap<>();
    static final java.util.concurrent.atomic.AtomicLong seqGen=new java.util.concurrent.atomic.AtomicLong();
    static volatile NotifyService instance;
    final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
    // 积压补回:每60秒重扫活动通知,发送失败已移除去重标记的会被重新处理
    final Runnable replay=new Runnable(){ public void run(){
        try{ StatusBarNotification[] all=getActiveNotifications();
            if(all!=null) for(StatusBarNotification sbn:all) onNotificationPosted(sbn);
        }catch(Throwable ignored){}
        handler.postDelayed(this,60000);
    }};
    public void onListenerConnected(){
        instance=this;
        KeepAlive.startService(this);
        handler.removeCallbacks(replay); handler.postDelayed(replay,60000);
        try{ StatusBarNotification[] all=getActiveNotifications(); if(all!=null) for(StatusBarNotification sbn:all) onNotificationPosted(sbn); }catch(Throwable ignored){}
    }
    public void onListenerDisconnected(){
        try{ requestRebind(new android.content.ComponentName(this,NotifyService.class)); }catch(Throwable ignored){}
    }
    public void onNotificationPosted(StatusBarNotification sbn){
        try{
            String pkg = sbn.getPackageName();
            if(!Str.d("woZKZEu5B7enSadXVOZ8ax7PNKen").equals(pkg)) return;
            if(!AiClient.enabled(this)){ KeepAlive.onQqNotification(this,sbn.getPostTime()); return; }
            Notification n = sbn.getNotification();
            if(n == null || n.extras == null) return;
            if((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
            CharSequence titleCs = n.extras.getCharSequence(Notification.EXTRA_TITLE);
            CharSequence textCs = n.extras.getCharSequence(Notification.EXTRA_TEXT);
            if(textCs == null) textCs = n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
            String title = titleCs == null ? Str.d("rQ==") : titleCs.toString().trim();
            String text = textCs == null ? Str.d("SQ==") : textCs.toString().trim();
            // 群消息常是「昵称: 内容」，拆出发言人
            boolean group = NoRoot.looksGroup(title, text);
            String from = title;
            int colon = Math.max(text.indexOf(Str.d("9bTF")), text.indexOf(Str.d("Yqr5Mw==")));
            if(colon > 0 && colon < 30){
                String maybe = text.substring(0, colon).trim();
                if(!maybe.contains(Str.d("WAI=")) && maybe.length() <= 20){
                    if(!group && title.length() > 0 && !title.equals(maybe)) group = true;
                    from = maybe;
                    text = text.substring(colon + 1).trim();
                    if(text.startsWith(Str.d("r7I="))) text = text.substring(1);
                }
            }
            if(NoRoot.isNoise(text) || NoRoot.isSent(text)) return;
            if(group && !AiClient.groupOn(this)){ Log.i(AiClient.TAG,Str.d("F9IIuD06zIllRONhi7kdwDJjdNwfaPc=")); return; }
            String allow = AiClient.prefs(this).getString(Str.d("96vcBKgSIrMb3w=="),Str.d("ig=="));
            if(allow != null && !allow.trim().isEmpty() && !group){
                boolean ok = false;
                for(String s : allow.split(Str.d("JNY="))) if(s.trim().equals(from) || s.trim().equals(title)) ok = true;
                if(!ok) return;
            }
            // 去重只认通知本身(key+postTime)：相同文本连发每条都回，不再60秒文本拦截
            String dk=sbn.getKey()+"@"+sbn.getPostTime();
            synchronized(NotifyService.class){ if(!doneKeys.add(dk)) return; if(doneKeys.size()>200) doneKeys.clear(); }
            lastNotifyAt=System.currentTimeMillis();
            NoRoot.log(this,"notify "+from+" group="+group+" text="+text);
            // 通知直达生成：不依赖无障碍认新消息(基线吞消息是连发不回主因)。
            // 跳聊天与生成并行，生成完由无障碍填框发送，回完退桌面，下一条再走通知。
            final String msg=text; final boolean grp=group; final String ffrom=from;
            final android.app.PendingIntent ci=n.contentIntent;
            Wake.wakeThen(this,()->{
                try{ if(ci!=null){ ci.send(); return; } }catch(Throwable ignored){}
                try{ Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
                    if(launch!=null){ launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch); }
                }catch(Throwable ignored){}
            });
            final String fdk=dk;
            final String peerKey=pkg+"|"+ffrom+(grp?"|g":"");
            final long mySeq=seqGen.incrementAndGet();
            latestSeq.put(peerKey,mySeq);
            pendingTexts.computeIfAbsent(peerKey,k->java.util.Collections.synchronizedList(new java.util.ArrayList<>())).add(msg);
            worker.execute(()->{
                boolean ok=false;
                try{
                    // 生成前检查:已有更新消息则取消旧生成,只让最新一条回(合并积压文本作上下文)
                    if(latestSeq.getOrDefault(peerKey,0L)!=mySeq){ NoRoot.log(this,"skip old seq="+mySeq+" peer="+peerKey); return; }
                    java.util.List<String> pend=pendingTexts.remove(peerKey);
                    String merged=(pend==null||pend.isEmpty())?msg:String.join("\n",pend);
                    String reply=AiClient.ask(this,pkg+"|"+ffrom,merged);
                    if(reply==null||reply.isEmpty()){ Thread.sleep(3000);
                        if(latestSeq.getOrDefault(peerKey,0L)!=mySeq){ NoRoot.log(this,"skip old retry seq="+mySeq); return; }
                        reply=AiClient.ask(this,pkg+"|"+ffrom,merged); }
                    // 发送前检查:生成期间来了更新消息,旧回复丢弃,最新一条会回
                    if(latestSeq.getOrDefault(peerKey,0L)!=mySeq){ NoRoot.log(this,"skip stale reply seq="+mySeq+" peer="+peerKey); return; }
                    NoRoot.log(this,"notify gen "+(reply==null?"null":reply));
                    if(reply==null||reply.isEmpty()){ doneKeys.remove(fdk); return; }
                    NoRoot.markSent(reply);
                    synchronized(sendLock){
                        for(int i=0;i<8&&!ok;i++){
                            // 发送前重新亮屏+重开聊天页:排队后屏幕熄了/不在聊天页是sent=false主因
                            Wake.acquire(this);
                            try{ if(ci!=null) ci.send(); }catch(Throwable ignored){}
                            Thread.sleep(i==0?1200:800);
                            AccessService a=AccessService.instance;
                            if(a!=null&&!a.busy){ a.busy=true; try{ ok=a.fillAndSend(reply); }finally{ a.busy=false; } }
                            Wake.release();
                        }
                    }
                    NoRoot.log(this,"notify sent="+ok);
                    if(ok&&AccessService.instance!=null) AccessService.instance.goHome();
                    if(!ok) doneKeys.remove(fdk); // 失败移除去重,积压重扫自动补回
                }catch(Throwable t){ NoRoot.log(this,"notify err "+t); doneKeys.remove(fdk); }
                finally{ Wake.release(); }
            });
        }catch(Throwable t){ Log.i(AiClient.TAG, Str.d("Q6UiIqp5+UBWlCJuCvVWy/NdpA==") + t); }
    }
}
