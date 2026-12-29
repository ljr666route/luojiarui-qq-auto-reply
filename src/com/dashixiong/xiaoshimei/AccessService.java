package com.dashixiong.xiaoshimei;
import android.accessibilityservice.AccessibilityService;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Path;
import android.graphics.Rect;
import android.accessibilityservice.GestureDescription;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.*;
// 无root：无障碍识别 QQ 聊天页新消息，填框点发送。作者：大师兄罗嘉瑞和可爱的小师妹
public class AccessService extends AccessibilityService {
    static volatile AccessService instance;
    // 锁屏上滑解锁(仅滑动锁;有密码时系统不会被滑开)
    boolean swipeUp(){
        try{
            android.util.DisplayMetrics dm=getResources().getDisplayMetrics();
            float x=dm.widthPixels/2f;
            Path path=new Path(); path.moveTo(x,dm.heightPixels*0.82f);
            path.lineTo(x,dm.heightPixels*0.30f);
            GestureDescription g=new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path,0,320)).build();
            return dispatchGesture(g,null,null);
        }catch(Throwable t){ return false; }
    }
    String baselinePkg = Str.d("Rw==");
    String baselineTitle = "";
    java.util.List<String> prevIncoming = null;
    java.util.List<String> retryPrev = null;
    String retrySig = "";
    int retryN = 0;
    int prevRows=0; long prevYSum=0; int prevLastInY=0; String prevFp="";
    long lastReplyAt = 0;
    long lastPoll = 0;
    volatile boolean busy = false;
    final Handler handler = new Handler(Looper.getMainLooper());
    final Runnable poller = new Runnable(){
        public void run(){
            try{ checkChat(false); }catch(Throwable ignored){}
            handler.postDelayed(this, 1200);
        }
    };
    public void onAccessibilityEvent(AccessibilityEvent event){
        try{
            CharSequence pkgCs = event.getPackageName();
            if(pkgCs == null) return;
            if(!Str.d("braiugeF5mr3Y0SEdq6sTSrLLUKf").equals(pkgCs.toString())) return;
            long now = System.currentTimeMillis();
            if(now - lastPoll < 350) return;
            lastPoll = now;
            checkChat(true);
        }catch(Throwable t){ Log.i(AiClient.TAG, Str.d("j0qQIKWiVBH73Wf5AGLaS65FzA==") + t); }
    }
    // 事件+轮询双触发：忙时/节流时丢掉的事件，轮询会补上，连发不漏。
    void checkChat(boolean fromEvent){
        try{
            if(busy) return;
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if(root == null) return;
            CharSequence pkgCs = root.getPackageName();
            if(pkgCs == null) return;
            String pkg = pkgCs.toString();
            if(!Str.d("braiugeF5mr3Y0SEdq6sTSrLLUKf").equals(pkg)) return;
            if(!AiClient.enabled(this)) return;
            List<String> texts = new ArrayList<>();
            List<AccessibilityNodeInfo> edits = new ArrayList<>();
            List<AccessibilityNodeInfo> sends = new ArrayList<>();
            collect(root, texts, edits, sends);
            // texts: y\u0001x\u0001text，按 y 排序；标题区单独取聊天名
            String title = "";
            List<String[]> rows = new ArrayList<>();
            for(String e : texts){
                String[] parts = e.split("\u0001", 5);
                if(parts.length < 5) continue;
                int y, x, xr, yb;
                try{ y = Integer.parseInt(parts[0]); x = Integer.parseInt(parts[1]); xr = Integer.parseInt(parts[2]); yb = Integer.parseInt(parts[3]); }catch(Exception ex){ continue; }
                if(y < 180 && title.isEmpty() && x < 600) title = parts[4];
                if(y < 260) continue;
                if(y > 2050 && parts[4].equals(Str.d("89KV2knQqw=="))) continue;
                rows.add(new String[]{String.valueOf(y), String.valueOf(x), parts[4], String.valueOf(xr), String.valueOf(yb)});
            }
            rows.sort((a, b) -> Integer.compare(Integer.parseInt(a[0]), Integer.parseInt(b[0])));
            boolean chat = !edits.isEmpty();
            if(!chat){ baselinePkg = Str.d("kw=="); baselineTitle = ""; prevIncoming = null; return; }
            boolean group = NoRoot.pendingGroup && pkg.equals(NoRoot.pendingPkg)
                && System.currentTimeMillis() - NoRoot.pendingAt < 120000;
            for(String[] r : rows) if(r[2].matches(Str.d("GhPXDSU57lrwrQ+h")) && r[2].length() < 40) group = true;
            if(group && !AiClient.groupOn(this)) return;
            // 对方气泡左缘靠左且右缘不到屏幕右；自己气泡右缘贴右（约940）
            List<String> incoming = new ArrayList<>();
            for(String[] r : rows){
                String t = r[2];
                if(NoRoot.isNoise(t)) continue;
                if(Integer.parseInt(r[1]) >= 400) continue;
                if(Integer.parseInt(r[3]) >= 900) continue;
                incoming.add(t);
            }
            if(incoming.isEmpty()) return;
            long now = System.currentTimeMillis();
            boolean hasPending = pkg.equals(NoRoot.pendingPkg) && now - NoRoot.pendingAt < 120000
                    && !NoRoot.pendingText.isEmpty();
            // 切到别的聊天：只建基线，不回历史消息（通知跳转走 hasPending）
            if(!hasPending && (!pkg.equals(baselinePkg) || prevIncoming == null
                    || (!title.isEmpty() && !title.equals(baselineTitle)))){
                baselinePkg = pkg; baselineTitle = title;
                prevIncoming = new ArrayList<>(incoming);
                storeFp(rows,incoming);
                return;
            }
            if(now - lastReplyAt < 1200) return;
            // 通知直达已在处理时聊天内不再重复生成(双路并发是队列堵死原因之一);
            // 停在聊天页没通知时,25秒后聊天内兜底触发
            String md=getSharedPreferences("config",0).getString("mode","root");
            if(("noroot".equals(md)||"rootnolsp".equals(md)) && now-NotifyService.lastNotifyAt<25000){
                prevIncoming=new ArrayList<>(incoming); storeFp(rows,incoming); return;
            }
            List<String> newMsgs = new ArrayList<>();
            String pending = hasPending ? NoRoot.pendingText : "";
            if(prevIncoming != null && title.equals(baselineTitle) && isPrefix(prevIncoming, incoming)){
                newMsgs.addAll(incoming.subList(prevIncoming.size(), incoming.size()));
            }else if(hasPending){
                int idx = incoming.lastIndexOf(pending);
                if(idx >= 0) newMsgs.addAll(incoming.subList(idx, incoming.size()));
            }else{
                int overlap = 0;
                for(int k = Math.min(prevIncoming.size(), incoming.size()); k > 0; k--){
                    if(prevIncoming.subList(prevIncoming.size()-k, prevIncoming.size())
                            .equals(incoming.subList(0, k))){ overlap = k; break; }
                }
                newMsgs.addAll(incoming.subList(overlap, incoming.size()));
            }
            if(newMsgs.isEmpty()){
                if(!hasPending){
                    // 相同文本连发且窗口已满:文本列表不变,但布局上移/行数变,靠指纹识别新增
                    long ySum=0; int lastInY=0;
                    for(String[] r:rows){ ySum+=Integer.parseInt(r[0]); if(Integer.parseInt(r[1])<400&&Integer.parseInt(r[3])<900&&!NoRoot.isNoise(r[2])) lastInY=Integer.parseInt(r[0]); }
                    String[] lastRow=rows.isEmpty()?null:rows.get(rows.size()-1);
                    boolean lastIsIncoming=lastRow!=null&&Integer.parseInt(lastRow[1])<400&&Integer.parseInt(lastRow[3])<900;
                    Rect er=new Rect(); edits.get(edits.size()-1).getBoundsInScreen(er);
                    int lastBottom=lastRow!=null&&lastRow.length>4?Integer.parseInt(lastRow[4]):0;
                    boolean atBottom=lastBottom>er.top-420;
                    boolean appended=lastIsIncoming&&atBottom&&!fp(rows,incoming).equals(prevFp)
                        &&(rows.size()!=prevRows||Math.abs(ySum-prevYSum)>60||Math.abs(lastInY-prevLastInY)>60);
                    NoRoot.log(this,"poll fpChanged="+!fp(rows,incoming).equals(prevFp)+" appended="+appended+" atBottom="+atBottom+" rows="+rows.size()+"/"+prevRows+" ySum="+ySum+"/"+prevYSum);
                    prevIncoming = new ArrayList<>(incoming);
                    if(!appended){ storeFp(rows,incoming); return; }
                    newMsgs.add(incoming.get(incoming.size()-1));
                } else newMsgs.add(pending);
            }
            if(hasPending){ NoRoot.pendingText = Str.d("dw=="); NoRoot.pendingPkg = Str.d("8Q=="); }
            baselinePkg = pkg; baselineTitle = title;
            retryPrev = prevIncoming == null ? null : new ArrayList<>(prevIncoming);
            prevIncoming = new ArrayList<>(incoming);
            storeFp(rows,incoming);
            if(newMsgs.size() > 5) newMsgs = newMsgs.subList(newMsgs.size()-5, newMsgs.size());
            String target = String.join("\n", newMsgs);
            String sig = String.join("\u0002", incoming);
            lastReplyAt = now;
            NoRoot.log(this,"trigger chat "+target); Log.i(AiClient.TAG, Str.d("DQv4eH4Hx2yrsieIRWqhDrTtky8=") + pkg + Str.d("0IprZMsUydA=") + group + Str.d("OUW+BzGrUA==") + target);
            busy = true;
            final String msg = target;
            final String peer = pkg + Str.d("1og9LM0D");
            final String fsig = sig;
            new Thread(() -> {
                try{
                    String reply = AiClient.ask(this, peer, msg);
                    if(reply == null || reply.isEmpty()){ scheduleRetry(fsig); return; }
                    NoRoot.markSent(reply);
                    boolean sentOk = fillAndSend(reply);
                    Log.i(AiClient.TAG, Str.d("bNyMYuf/khy9KjmnT8ECTJc6YQfpSQ==") + sentOk);
                    if(sentOk){ NoRoot.log(this,"sent ok, go home"); goHome(); } else scheduleRetry(fsig);
                }catch(Throwable t){ Log.i(AiClient.TAG, Str.d("xKL3gHKLdc/rBdQhLzeSGn/jZ+aTDqkwYg==") + t); scheduleRetry(fsig); }
                finally{ busy = false; Wake.release(); }
            }).start();
        }catch(Throwable t){ Log.i(AiClient.TAG, Str.d("j0qQIKWiVBH73Wf5AGLaS65FzA==") + t); }
    }
    String fp(List<String[]> rows,List<String> incoming){
        StringBuilder b=new StringBuilder(); b.append(rows.size());
        for(int i=Math.max(0,rows.size()-5);i<rows.size();i++) b.append('|').append(rows.get(i)[0]).append(',').append(rows.get(i)[1]).append(',').append(rows.get(i)[2]);
        return b.toString();
    }
    void storeFp(List<String[]> rows,List<String> incoming){
        prevRows=rows.size(); prevYSum=0; prevLastInY=0;
        for(String[] r:rows){ prevYSum+=Integer.parseInt(r[0]); if(Integer.parseInt(r[1])<400&&Integer.parseInt(r[3])<900&&!NoRoot.isNoise(r[2])) prevLastInY=Integer.parseInt(r[0]); }
        prevFp=fp(rows,incoming);
    }
    void refreshBaseline(){
        try{ Thread.sleep(600);
            AccessibilityNodeInfo root=getRootInActiveWindow(); if(root==null) return;
            List<String> texts=new ArrayList<>(); List<AccessibilityNodeInfo> edits=new ArrayList<>(); List<AccessibilityNodeInfo> sends=new ArrayList<>();
            collect(root,texts,edits,sends);
            List<String[]> rows=new ArrayList<>();
            for(String e:texts){ String[] pa=e.split("\u0001",4); if(pa.length<4) continue;
                int y=Integer.parseInt(pa[0]); if(y<260) continue;
                rows.add(new String[]{pa[0],pa[1],pa[3],pa[2]}); }
            rows.sort((a,b)->Integer.compare(Integer.parseInt(a[0]),Integer.parseInt(b[0])));
            List<String> incoming=new ArrayList<>();
            for(String[] r:rows){ if(NoRoot.isNoise(r[2])) continue; if(Integer.parseInt(r[1])>=400) continue; if(Integer.parseInt(r[3])>=900) continue; incoming.add(r[2]); }
            if(!incoming.isEmpty()){ prevIncoming=incoming; storeFp(rows,incoming); }
        }catch(Throwable ignored){}
    }
    boolean isPrefix(List<String> a, List<String> b){
        return a.size() <= b.size() && b.subList(0, a.size()).equals(a);
    }
    void scheduleRetry(String sig){
        if(sig.equals(retrySig)) retryN++; else { retrySig = sig; retryN = 1; }
        // 失败回滚到触发前基线，轮询会重新识别这批新消息再试
        if(retryN <= 2){ prevIncoming = retryPrev; lastReplyAt = System.currentTimeMillis() - 600; }
    }

    List<String> sortByY(List<String> in){
        List<String[]> rows = new ArrayList<>();
        for(String e : in){
            int i = e.indexOf(1);
            if(i < 0) continue;
            int y; try{ y = Integer.parseInt(e.substring(0, i)); }catch(Exception ex){ continue; }
            String t = e.substring(i + 1);
            if(y < 260) continue;              // 标题/状态栏区，不算消息
            if(y > 2050 && t.equals(Str.d("89KV2knQqw=="))) continue;
            rows.add(new String[]{String.valueOf(y), t});
        }
        rows.sort((a, b) -> Integer.compare(Integer.parseInt(a[0]), Integer.parseInt(b[0])));
        List<String> out = new ArrayList<>();
        for(String[] r : rows) out.add(r[1]);
        return out;
    }
    boolean pasteInto(AccessibilityNodeInfo edit, String reply){
        try{
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if(cm != null) cm.setPrimaryClip(ClipData.newPlainText(Str.d("222XE6QR"), reply));
            edit.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
            Thread.sleep(120);
            return edit.performAction(AccessibilityNodeInfo.ACTION_PASTE);
        }catch(Throwable t){ return false; }
    }
    boolean tapNode(AccessibilityNodeInfo n){
        try{
            Rect r = new Rect(); n.getBoundsInScreen(r);
            if(r.isEmpty()) return false;
            Path path = new Path(); path.moveTo(r.centerX(), r.centerY());
            GestureDescription g = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 80)).build();
            return dispatchGesture(g, null, null);
        }catch(Throwable t){ return false; }
    }

    boolean fillAndSend(String reply){
        for(int attempt=0; attempt<4; attempt++){
            try{
                AccessibilityNodeInfo root = getRootInActiveWindow();
                if(root == null){ Thread.sleep(350); continue; }
                List<String> texts = new ArrayList<>();
                List<AccessibilityNodeInfo> edits = new ArrayList<>();
                List<AccessibilityNodeInfo> sends = new ArrayList<>();
                collect(root, texts, edits, sends);
                if(edits.isEmpty()){ Thread.sleep(350); continue; }
                AccessibilityNodeInfo edit = edits.get(edits.size()-1);
                // 不先点框:点开键盘会让QQ布局上移,旧节点失效填字被吞。先无键盘SET_TEXT,失败再点框重试并重新抓节点
                if(attempt>=2){ tapNode(edit); Thread.sleep(450);
                    AccessibilityNodeInfo rr=getRootInActiveWindow();
                    List<String> tt=new ArrayList<>(); List<AccessibilityNodeInfo> ee=new ArrayList<>(); List<AccessibilityNodeInfo> ss=new ArrayList<>();
                    if(rr!=null) collect(rr,tt,ee,ss);
                    if(!ee.isEmpty()) edit=ee.get(ee.size()-1);
                }
                edit.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
                Thread.sleep(120);
                CharSequence curCs = edit.getText();
                String cur = curCs == null ? Str.d("TA==") : curCs.toString().trim();
                if(!reply.equals(cur)){
                    Bundle args = new Bundle();
                    args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, reply);
                    edit.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
                    Thread.sleep(200);
                    cur = freshInput();
                    if(!reply.equals(cur)){
                        Bundle clear = new Bundle();
                        clear.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, Str.d("JQ=="));
                        edit.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, clear);
                        Thread.sleep(120);
                        pasteInto(edit, reply);
                        Thread.sleep(200);
                        cur = freshInput();
                    }
                }
                // 没填进去绝不能当已发送（空框会被误判清空）
                if(!reply.equals(cur)){
                    Log.i(AiClient.TAG, "fill fail attempt=" + attempt + " cur=" + cur);
                    Thread.sleep(350);
                    continue;
                }
                // 重新抓发送按钮节点（填字后布局会变）
                AccessibilityNodeInfo root2 = getRootInActiveWindow();
                List<String> t2 = new ArrayList<>();
                List<AccessibilityNodeInfo> e2 = new ArrayList<>();
                List<AccessibilityNodeInfo> s2 = new ArrayList<>();
                if(root2 != null) collect(root2, t2, e2, s2);
                boolean acted = false;
                for(AccessibilityNodeInfo n : s2){ if(clickNode(n)){ acted = true; break; } }
                Thread.sleep(350);
                if(inputCleared(reply)) return true;
                for(AccessibilityNodeInfo n : s2){ if(tapNode(n)){ acted = true; break; } }
                Thread.sleep(350);
                if(inputCleared(reply)) return true;
                Log.i(AiClient.TAG, Str.d("0VyG9G/wfgOLNqWiC1nnzWb4Cpbp") + attempt + Str.d("DUX2aWUN13E=") + acted + Str.d("CI4IsB48ukc=") + s2.size());
            }catch(Throwable t){ Log.i(AiClient.TAG, Str.d("hlOKzW5230z/e1yMYL6pRQs=") + t); }
            try{ Thread.sleep(350); }catch(Exception ignored){}
        }
        return false;
    }
    String freshInput(){
        try{ AccessibilityNodeInfo root=getRootInActiveWindow(); if(root==null) return "";
            List<String> t=new ArrayList<>(); List<AccessibilityNodeInfo> e=new ArrayList<>(); List<AccessibilityNodeInfo> sd=new ArrayList<>();
            collect(root,t,e,sd); if(e.isEmpty()) return "";
            CharSequence c=e.get(e.size()-1).getText(); return c==null?"":c.toString().trim();
        }catch(Throwable t){ return ""; }
    }
    boolean inputCleared(String reply){
        try{
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if(root == null) return false;
            List<String> texts = new ArrayList<>();
            List<AccessibilityNodeInfo> edits = new ArrayList<>();
            List<AccessibilityNodeInfo> sends = new ArrayList<>();
            collect(root, texts, edits, sends);
            if(edits.isEmpty()) return false;
            CharSequence cur = edits.get(edits.size()-1).getText();
            return cur == null || cur.toString().trim().isEmpty();
        }catch(Throwable t){ return false; }
    }
    boolean clickNode(AccessibilityNodeInfo n){
        AccessibilityNodeInfo cur = n;
        for(int i=0;i<4 && cur!=null;i++){
            if(cur.isClickable() && cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
            cur = cur.getParent();
        }
        return false;
    }
    void collect(AccessibilityNodeInfo n, List<String> texts, List<AccessibilityNodeInfo> edits, List<AccessibilityNodeInfo> sends){
        if(n == null) return;
        CharSequence cls = n.getClassName();
        String c = cls == null ? Str.d("Cw==") : cls.toString();
        if(c.contains(Str.d("xftxVvFLlRA3"))) edits.add(n);
        CharSequence t = n.getText();
        if(t != null && !c.contains(Str.d("xftxVvFLlRA3"))){
            String s = t.toString().trim();
            if(!s.isEmpty()){
                Rect r = new Rect(); n.getBoundsInScreen(r);
                texts.add(r.top + "\u0001" + r.left + "\u0001" + r.right + "\u0001" + r.bottom + "\u0001" + s);
                if(s.equals(Str.d("HgqPas+KLg=="))) sends.add(n);
            }
        }
        CharSequence desc = n.getContentDescription();
        if(desc != null && desc.toString().trim().equals(Str.d("MxLVmokQ6w=="))) sends.add(n);
        for(int i=0;i<n.getChildCount();i++) collect(n.getChild(i), texts, edits, sends);
    }
    void goHome(){ try{ Thread.sleep(500); performGlobalAction(GLOBAL_ACTION_HOME); }catch(Throwable ignored){} }
    public void onInterrupt(){}
    public boolean onUnbind(android.content.Intent intent){ handler.removeCallbacks(poller); return super.onUnbind(intent); }
    protected void onServiceConnected(){
        instance=this;
        handler.removeCallbacks(poller);
        handler.postDelayed(poller, 800);
        Log.i(AiClient.TAG, Str.d("aKC0R79XHbpjffvnQ4ZEG/xtiMwB9uGHaZRacsB56Q=="));
    }
}
