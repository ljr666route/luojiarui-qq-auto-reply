package com.dashixiong.xiaoshimei;
import java.util.concurrent.ConcurrentHashMap;
// 无root共享状态：防重复/防自回/待回复。作者：大师兄罗嘉瑞和可爱的小师妹
class NoRoot {
    static final ConcurrentHashMap<String,Long> seen = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<String,Long> sent = new ConcurrentHashMap<>();
    static volatile String pendingPkg = Str.d("1A==");
    static volatile String pendingFrom = Str.d("6g==");
    static volatile String pendingText = Str.d("Eg==");
    static volatile boolean pendingGroup = false;
    static volatile long pendingAt = 0;
    static boolean fresh(String key){
        long now = System.currentTimeMillis();
        Long last = seen.get(key);
        if(last != null && now - last < 60000) return false;
        seen.put(key, now);
        if(seen.size() > 300) seen.clear();
        return true;
    }
    static void markSent(String text){ sent.put(text.trim(), System.currentTimeMillis()); }
    static synchronized void log(android.content.Context c,String m){
        try{ java.io.File d=c.getExternalFilesDir(null); if(d==null) return;
            java.io.File f=new java.io.File(d,"noroot.log");
            if(f.length()>200000) f.delete();
            java.io.FileWriter w=new java.io.FileWriter(f,true);
            w.write(new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date())+" "+m+"\n"); w.close();
        }catch(Throwable ignored){}
    }
    static boolean isSent(String text){
        Long t = sent.get(text.trim());
        return t != null && System.currentTimeMillis() - t < 300000;
    }
    static boolean isNoise(String t){
        if(t == null) return true;
        t = t.trim();
        if(t.isEmpty() || t.length() > 300) return true;
        String[] noise = {Str.d("C/p7sTtFXw=="),Str.d("adCVI/APPIaNDnuTOw=="),Str.d("I98zvN1ff9ldF/U1kQ=="),Str.d("FS3uaseIMO5T+j/yZg=="),Str.d("zPQ1OI6xKQ=="),Str.d("ukT2VyLvXQ=="),Str.d("QN851fIioQ=="),Str.d("q4p1IR2dUdymGw=="),Str.d("GWCtG5tU2g=="),Str.d("PbFapgTLQg=="),Str.d("RXG6uxXGfd2Q8U/wkQ=="),
            Str.d("9BnHe4tCaNl3lYIIpPzcK69Gfg=="),Str.d("nRCwKGlXmA=="),Str.d("YqPZAy2CeQ=="),Str.d("bj1iesBuMA=="),Str.d("TlrLlRHTeA=="),Str.d("qmWsSZtW/w=="),Str.d("3wTTzUncIg=="),Str.d("rEIvv9IQkhMqxUb98Q=="),Str.d("lHh1ryoJ3w=="),Str.d("j8BE2C9piQ=="),Str.d("DlP1n2w1ig=="),Str.d("JatnvR/cRLBqSQ=="),Str.d("DlP1qG8NvACO6g=="),
            Str.d("tusNEBe1RLjkRw=="),Str.d("loEQ7EgeuGifqg=="),Str.d("piT2K3qbGI+9/w=="),Str.d("4VsKlQerWj1Gkw=="),Str.d("qdF3venAKLuwXA=="),Str.d("SP9zNolRKQ=="),Str.d("Zwtx"),Str.d("7m861DP18A=="),Str.d("wgKDsoJ33Q==")};
        for(String n : noise) if(t.equals(n)) return true;
        if(t.matches(Str.d("0Wy14nuuJhGFaZeiUArunQ=="))) return true;
        if(t.matches(Str.d("OTuWBmI58Tg3smYEM96AbQ=="))) return true;
        if(t.matches(Str.d("N1SrGCqcIMeDMNQzF8FZgTag"))) return true;
        return false;
    }
    static boolean looksGroup(String title, String text){
        if(title != null && title.matches(Str.d("HUjnO/WbTOt3UKU8"))) return true;
        if(title != null && title.contains(Str.d("adKkFg=="))) return true;
        return false;
    }
}
