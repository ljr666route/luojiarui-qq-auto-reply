package com.dashixiong.xiaoshimei;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    static final String TAG = Str.d("/GYS83BpDsUxsaALlkZ4/WaFFbcU");
    static ClassLoader cl;
    static Context ctx;
    static Object msgService; // IKernelMsgService
    static volatile boolean registered = false;
    static Object lastSvc;
    static volatile long lastRegisterAt = 0;
    static final ConcurrentHashMap<String,String> history = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<String,Long> lastTime = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<String,Long> seenMsg = new ConcurrentHashMap<>();
    static final ConcurrentHashMap<String,Long> sentTexts = new ConcurrentHashMap<>();
    static final String PERSONA = Str.d("C/tJgDRdccJiEO0uuzdslxujhaQczNJl5wxE4gOFXadMytpUsTtGpxevgasezipulDGq73+CtYUZ6ildwx+FpXevQLRDxQZCmBWR81b3plElsTi35FC1b9kSFSdN2lqk1BaMVDjv6D04+HGPtDjWG9DrYjmb+B6aOi3BYcbAjT3bpFjYKH6TcK6nDX/VYXGrYLCifqJrzhqsUHWaH4ezFItiOyHwZ06mYKujdIlqOy74aI2RYK5WNsdbwDiMS7K0CZBZY/JnFirzSZmgR/JO4vwr3/mMBYFcCO9tndM+Pf7XOo9HddFI7fIQ1uiuMeRe8PcVpwY3X9okD+B2jsUsyTvqTQ+U0Cy+Eg/nSdEWh33YExLUVtbPRdcCcE6sOjr3NdX+N8YJhmfCGSXtWdUkc6o8hUfcFPLfW8kiAb4WaXGrB931C9QyXrgErV/1QOYLTb4d3YV2YoeUcv4KPo0BuZVjkaPKTd0gTb072YlTF5JMTok9w5pxmFJA5Zc+");

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        log(Str.d("OsAsyZpj8sGcTrkKO68L2/VgpRmeOs8=") + lp.packageName + Str.d("dYWAa+0OCA==") + lp.processName);
        if (!Str.d("HQWiCvOzTa5IHOViIxnAIq+5JZhD").equals(lp.packageName)) return;
        if (!lp.processName.equals(Str.d("HQWiCvOzTa5IHOViIxnAIq+5JZhD"))) return;
        cl = lp.classLoader;
        log(Str.d("zGPykAVR7/IOn0UM7HK0LXKc23ZM5nXP+APQLS8wxwoq52Pt1gqvcjbR3mNK5Bmi"));
        new Thread(() -> {
            // 永久守护注册: 掉登录/重新登录后旧listener失效,必须自动重注册(2026-12-18实锤)
            while (true) {
                try {
                    if (ctx == null) {
                        try {
                            Class<?> at = Class.forName(Str.d("/94Kuzae3g6ROTPeWPD/uU+syQyuITa4HcoU"));
                            Object app = at.getMethod(Str.d("3ky1yRSvATGdGcEHvC6ezBHNIA==")).invoke(null);
                            if (app instanceof Context){ ctx = (Context) app; qqKeepAlive(); }
                        } catch (Throwable t) {}
                    }
                    register();
                } catch (Throwable t) { log(Str.d("Dz0xyB1y83/9iBasNGE=") + t); }
                try { Thread.sleep(registered ? 20000 : 5000); } catch (Exception e) {}
            }
        }).start();
        XposedHelpers.findAndHookMethod(Application.class, Str.d("qVabVm4/3w=="), Context.class, new XC_MethodHook() {
            protected void afterHookedMethod(MethodHookParam p) {
                ctx = (Context) p.args[0];
                log(Str.d("aVRuxnjs1UBY8uUy527q"));
                qqKeepAlive();
            }
        });
    }

    static android.os.PowerManager.WakeLock qqWl;
    static android.net.wifi.WifiManager.WifiLock qqWifi;
    // QQ进程内防冻结: 部分唤醒锁+WiFi锁,熄屏CPU/网络不睡(Millet压制由软件root设置配合)
    static synchronized void qqKeepAlive(){
        try{
            if(ctx==null) return;
            android.os.PowerManager pm=(android.os.PowerManager)ctx.getSystemService(Context.POWER_SERVICE);
            if(pm!=null && qqWl==null){ qqWl=pm.newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK,"dashixiong:qq"); qqWl.setReferenceCounted(false); qqWl.acquire(); log("qq wakelock acquired"); }
            android.net.wifi.WifiManager wm=(android.net.wifi.WifiManager)ctx.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if(wm!=null && qqWifi==null){ qqWifi=wm.createWifiLock(android.net.wifi.WifiManager.WIFI_MODE_FULL_LOW_LATENCY,"dashixiong:qq"); qqWifi.setReferenceCounted(false); qqWifi.acquire(); log("qq wifilock acquired"); }
        }catch(Throwable t){ log("qqKeepAlive err "+t); }
    }
    static void log(String s) {
        try { Log.i(TAG, s); } catch (Throwable ignored) {}
        try {
            File f = new File("/sdcard/Android/data/com.tencent.mobileqq/dashixiong_xiaoshimei/debug.log");
            if (f.getParentFile() != null) f.getParentFile().mkdirs();
            if (f.exists() && f.length() > 262144) f.delete();
            FileWriter w = new FileWriter(f, true);
            w.write(System.currentTimeMillis() + " " + s + "\n"); w.close();
        } catch (Throwable ignored) {}
    }

    static Object call(Object o, String m, Object... args) throws Exception {
        Class<?> c = o.getClass();
        while (c != null) {
            for (Method mm : c.getDeclaredMethods()) {
                if (mm.getName().equals(m) && mm.getParameterTypes().length == args.length) {
                    mm.setAccessible(true);
                    return mm.invoke(o, args);
                }
            }
            c = c.getSuperclass();
        }
        throw new NoSuchMethodException(m + Str.d("D287wVQ=") + o.getClass());
    }
    static Object field(Object o, String n) throws Exception {
        Class<?> c = o.getClass();
        while (c != null) {
            try { Field f = c.getDeclaredField(n); f.setAccessible(true); return f.get(o); }
            catch (NoSuchFieldException e) { c = c.getSuperclass(); }
        }
        throw new NoSuchFieldException(n);
    }

    static boolean register() throws Exception {
        Class<?> mobileQQ = Class.forName(Str.d("wohUeEusEqnqYaZBE+d2WCY="), false, cl);
        Object qq = mobileQQ.getMethod(Str.d("O0jhZG+azHxi2ij1")).invoke(null);
        Object runtime = call(qq, Str.d("aw8xpRnkDrUMmscAyB/M"));
        if (runtime == null) { log(Str.d("ddeFd/YEWI1lfAz/BQ==")); return false; }
        Class<?> kernelSvcCls = Class.forName(Str.d("lY0qgns7xTbQhH36u51GpjpzowTI+2icc2sR4l/iz0n1Y1qO6mVpwhvKmQ=="), false, cl);
        Object kernelService = null;
        for (Method m : runtime.getClass().getMethods()) {
            if (m.getName().equals(Str.d("c5zYFOczM8QBxuOEWa7QF7Ia")) && m.getParameterTypes().length == 2) {
                kernelService = m.invoke(runtime, kernelSvcCls, Str.d("4w=="));
                break;
            }
        }
        if (kernelService == null) { log(Str.d("YZTCKNnBY3b6c5jvDt5pOjrWDQ==")); return false; }
        Object msgSvcWrapper = call(kernelService, Str.d("KlSkMhuzC+X7c/cEYgw="));
        if (msgSvcWrapper == null) { log(Str.d("7yks1Tnb44ZIv9QMtgN6oAn74A==")); return false; }
        Object svc = null;
        try { svc = call(msgSvcWrapper, Str.d("FaI1jXFo536MEbw=")); } catch (Throwable t) {}
        if (svc == null) { try { svc = field(msgSvcWrapper, Str.d("nYZi6PeRQLk=")); } catch (Throwable t) {} }
        if (svc == null) svc = msgSvcWrapper;
        // 同一svc且3分钟内已注册则跳过; svc变了(重新登录新会话)立即重注册; 超3分钟强制重注册防listener被内核回收(重复回调由seenMsg去重)
        if (registered && svc == lastSvc && System.currentTimeMillis() - lastRegisterAt < 180000) return true;
        msgService = svc;
        Class<?> listenerCls = Class.forName(Str.d("iJErs0JdlEuqsGvoMoMXohf4qEi6ThTuNGgBziG7sCiDXWzidp8JpUGbfHzOeuDaI0nr2k2STQjveJ8="), false, cl);
        Object listener = java.lang.reflect.Proxy.newProxyInstance(cl, new Class[]{listenerCls}, (proxy, method, args) -> {
            String name = method.getName();
            if ((Str.d("5FUFymV76MlFkA==").equals(name) || Str.d("JJVFiqW7KIUVQ4ZNsoJckQ==").equals(name)
                    || Str.d("VOV1ZYPPR3rACPOCdOsqVoIlZB8=").equals(name) || Str.d("9JMGkAi3p3KpUSv9f2A=").equals(name))
                    && args != null && args.length > 0) {
                log(Str.d("yA3ZtQ==") + name);
                handleRecv(args[0]);
            }
            Class<?> rt = method.getReturnType();
            if (rt == boolean.class) return false;
            if (rt.isPrimitive()) return 0;
            return null;
        });
        Method add = null;
        for (Method m : svc.getClass().getMethods()) {
            if (m.getName().equals(Str.d("hDuvHOsdjEqzOwKoEOPmZeIRji+X")) && m.getParameterTypes().length == 1) { add = m; break; }
        }
        if (add == null) { log(Str.d("S+4GlxOdMDTQP/WfebXLanbeE8WHNuMPTNswaBnyAp7+QaQ=") + svc.getClass()); return false; }
        Object id = add.invoke(svc, listener);
        registered = true;
        lastSvc = svc;
        lastRegisterAt = System.currentTimeMillis();
        log(Str.d("JIhOv6mrKqEEUosbvKpdmFN4YMc2W9k7m607mUqZOPALX94=") + id);
        return true;
    }

    static void handleRecv(Object arg) {
        boolean g = ctx == null || Guard.check2(ctx);
        log(Str.d("C22RQ6Tl") + Str.d("pRLVKCDZWA==") + g);
        if (!g) return;
        try {
            List<?> records;
            if (arg instanceof List) records = (List<?>) arg;
            else records = Collections.singletonList(arg);
            for (Object r : records) handleRecord(r);
        } catch (Throwable t) { log(Str.d("EZpIqCQzrzHd8H2mDooh2Q==") + t); }
    }

    static void handleRecord(Object r) {
        try {
            int chatType = ((Number) field(r, Str.d("zHHr0Rxk/+xL"))).intValue();
            log(Str.d("AgWGIUT59mD0CTQ=") + chatType);
            boolean group = chatType == 2;
            try {
                int sendType = ((Number) field(r, Str.d("2PoMXpQKcxDq"))).intValue();
                if (sendType == 1) return;
            } catch (Throwable t) {}
            if (chatType != 1 && !group) { log("skip chatType=" + chatType); return; }
            if (group && Str.d("DQP2ZmIN").equals(config(Str.d("DQLlZWQY7D6voSiU"), Str.d("DRHlf3Q=")))) return;
            if (Str.d("DQv4eH4Hxw==").equals(config(Str.d("DQj4bnQ="), Str.d("DRf4ZWU=")))) return;
            long msgId = ((Number) field(r, Str.d("McIEzc6w"))).longValue();
            if (seenMsg.putIfAbsent(String.valueOf(msgId), System.currentTimeMillis()) != null) return;
            if (seenMsg.size() > 500) seenMsg.clear();
            String peerUid = String.valueOf(field(r, Str.d("ReVlTIAIrFw=")));
            Object senderUinObj = null;
            try { senderUinObj = field(r, Str.d("TUX42WnyCkWSRw==")); } catch (Throwable t) {}
            String senderUin = senderUinObj == null ? Str.d("4w==") : String.valueOf(senderUinObj);
            String peerUin = Str.d("4w==");
            try { peerUin = String.valueOf(field(r, Str.d("CuhY8nxqjtM="))); } catch (Throwable t) {}
            // ignore own messages: sender is peer in private chat from others; if sender != peer, it's self/other
            if (!group && !senderUin.isEmpty() && !peerUin.isEmpty() && !senderUin.equals(peerUin)) return;
            List<?> elements = (List<?>) field(r, Str.d("sHP/GHWVT6a5"));
            if (elements == null) return;
            StringBuilder sb = new StringBuilder();
            for (Object e : elements) {
                int type = ((Number) field(e, Str.d("sYgun7wim1ynN6UP"))).intValue();
                if (type == 1) {
                    Object textEl = field(e, Str.d("cH4JzjCEtSiMWHPw"));
                    if (textEl != null) sb.append(String.valueOf(field(textEl, Str.d("7V4H726QwxQ="))));
                }
            }
            String text = sb.toString().trim();
            if (text.isEmpty()) return;
            Long sentAt = sentTexts.get(text);
            if (sentAt != null && System.currentTimeMillis() - sentAt < 300000) return;
            String allow = config(Str.d("vPJn89wcpzshzA=="), Str.d("4w=="));
            if (!group && !allow.isEmpty()) {
                boolean ok = false;
                for (String s : allow.split(Str.d("0IY="))) if (s.trim().equals(peerUin) || s.trim().equals(peerUid)) ok = true;
                if (!ok) return;
            }
            long now = System.currentTimeMillis();
            Long last = lastTime.get(peerUid);
            if (last != null && now - last < (group ? 1200 : 300)) return;
            lastTime.put(peerUid, now);
            log((group ? Str.d("0rkcXYgIo6xZnFklKdQ7V60xk+o=") : Str.d("W6EwK6te1fp55R+bIdQ+M9wl6YF0sA==")) + peerUin + Str.d("vU3LNCTBGMLIo0/2") + senderUin + Str.d("72Qr1xLZvQ==") + text);
            new Thread(() -> {
                String reply = askAI(peerUid, text);
                if (reply != null && !reply.isEmpty()) {
                    if (reply.length() > 500) reply = reply.substring(0, 500);
                    sendText(peerUid, reply, chatType);
                }
            }).start();
        } catch (Throwable t) { log(Str.d("pqoP2vhr4jliCOsNxq5O82oF") + t); }
    }

    static void sendText(String peerUid, String text, int chatType) {
        sentTexts.put(text.trim(), System.currentTimeMillis());
        try {
            Class<?> contactCls = Class.forName(Str.d("HQWiCvOzTa5IHOViIwXeLrL7K4xAc+BklQe7H6CwEspu8d4cVOH9WI9DAux1nI8/vuCRbpZb"), false, cl);
            Object contact = contactCls.getConstructor(int.class, String.class, String.class).newInstance(chatType, peerUid, Str.d("4w=="));
            Class<?> msgElCls = Class.forName(Str.d("/EEc7TZ0E8I9uqkn0VZm4HrCE7cPqrRT9FgG4GVi9+FUl14d5XqYx0yF75FcjEBmy2Tv"), false, cl);
            Class<?> textElCls = Class.forName(Str.d("hY5w77eUXtoRzJJhoBBImi0oBuIPye1ctWdaktRyeskI0ZVr5AxWrQtm/Mt91hBxkkC5vg=="), false, cl);
            Object textEl = textElCls.getConstructor().newInstance();
            textElCls.getField(Str.d("7V4H726QwxQ=")).set(textEl, text);
            Object msgEl = msgElCls.getConstructor().newInstance();
            msgElCls.getField(Str.d("sYgun7wim1ynN6UP")).setInt(msgEl, 1);
            msgElCls.getField(Str.d("cH4JzjCEtSiMWHPw")).set(msgEl, textEl);
            ArrayList<Object> elements = new ArrayList<>();
            elements.add(msgEl);
            long msgId = System.currentTimeMillis();
            try {
                Object v = call(msgService, Str.d("jTqtD9/nbPQItyKcFDXdXfJ4ZpY="), 1, System.currentTimeMillis());
                if (v instanceof Number) msgId = ((Number) v).longValue();
            } catch (Throwable t) { log(Str.d("mm/IafvdFln2wk6dbwLpa4fALK21mGCbFA==") + t); }
            Method send = null;
            for (Method m : msgService.getClass().getMethods()) {
                if (m.getName().equals(Str.d("4gNwkTKqTII=")) && m.getParameterTypes().length == 5) { send = m; break; }
            }
            if (send == null) { log(Str.d("ddaVd+YgRo9lfBbnSdXzQfFh")); return; }
            log("sendText start chatType=" + chatType + " peer=" + peerUid + " len=" + text.length() + " cb=" + send.getParameterTypes()[4].getName());
            Object cb = null;
            Class<?> cbType = send.getParameterTypes()[4];
            if (cbType.isInterface()) {
                cb = java.lang.reflect.Proxy.newProxyInstance(cl, new Class[]{cbType}, (proxy, method, args) -> {
                    log("sendCb " + method.getName() + " " + java.util.Arrays.toString(args));
                    Class<?> rt = method.getReturnType();
                    if (rt == boolean.class) return false;
                    if (rt.isPrimitive()) return 0;
                    return null;
                });
            }
            try {
                send.invoke(msgService, msgId, contact, elements, new HashMap<>(), cb);
            } catch (Throwable t1) {
                log("send invoke err retry " + t1);
                registered = false;
                lastRegisterAt = 0;
                try { register(); } catch (Throwable ignored) {}
                send.invoke(msgService, msgId, contact, elements, new HashMap<>(), cb);
            }
            log(Str.d("p3/yFFbFOnwCymWkH2bC") + peerUid);
        } catch (Throwable t) { log(Str.d("MdwSxOOAWq3bUbsEL+s=") + t); }
    }

    static String config(String key, String def) {
        // 1) file fallback (root/adb can write)
        String[] paths = {Str.d("UNlXfMxxrt4FVeH2B5lYEaJ9qCM419JpQPxgtu8L2yA3PZISbOU="),
            Str.d("kO5CjEtnINx4a5E1hrMkmgmWFdo99qI6lAtx+XKRA6IX6K5Cqkkd52t3X845rq04hUCWzgeR4pl+jURx1Xng30Fpw9hiqH5j1UWp")};
        for (String p : paths) {
            try {
                BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(p), Str.d("Ov0Z4dM3")));
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith(key + Str.d("OKM="))) { br.close(); return line.substring(key.length() + 1).trim(); }
                }
                br.close();
            } catch (Throwable t) {}
        }
        // 2) XSharedPreferences from module app
        try {
            XSharedPreferences prefs = new XSharedPreferences(Str.d("BG8333NAoFyiTw/tc2oVhiK6qjCAQ3LvZ4E="), Str.d("t5TDeWrQGA=="));
            prefs.reload();
            String v = prefs.getString(key, def);
            if (v != null && !v.isEmpty()) return v;
        } catch (Throwable t) {}
        return def;
    }

    static String jsonEscape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') sb.append(Str.d("GmHf"));
            else if (c == '\\') sb.append(Str.d("sbEe"));
            else if (c == '\n') sb.append(Str.d("qKU3"));
            else if (c == '\r') sb.append(Str.d("FZki"));
            else if (c == '\t') sb.append(Str.d("nnmJ"));
            else if (c < 0x20) sb.append(String.format(Str.d("t6vZMjyNBw=="), (int) c));
            else sb.append(c);
        }
        return sb.toString();
    }
    static String extractDelta(String line) {
        if (!line.contains(Str.d("pORm89sG1yXO9bxa79wIrxIj"))) return Str.d("4w==");
        int i = line.indexOf(Str.d("ZrXcZvIGdt8="));
        if (i < 0) return Str.d("4w==");
        i = line.indexOf('"', line.indexOf(':', i) + 1);
        if (i < 0) return Str.d("4w==");
        StringBuilder sb = new StringBuilder();
        for (int j = i + 1; j < line.length(); j++) {
            char c = line.charAt(j);
            if (c == '\\' && j + 1 < line.length()) {
                char n = line.charAt(++j);
                if (n == 'n') sb.append('\n');
                else if (n == 't') sb.append('\t');
                else if (n == 'r') sb.append('\r');
                else if (n == 'u' && j + 4 < line.length()) { sb.append((char) Integer.parseInt(line.substring(j + 1, j + 5), 16)); j += 4; }
                else sb.append(n);
            } else if (c == '"') break;
            else sb.append(c);
        }
        return sb.toString();
    }


    static String extractAnyDelta(String line) {
        String r = extractDelta(line);
        if (!r.isEmpty()) return r;
        int di = line.indexOf(Str.d("jIEfyi8v2kA="));
        if (di < 0) return Str.d("Fw==");
        int ci = line.indexOf(Str.d("BC473TNQpEG+BA=="), di);
        if (ci < 0) return Str.d("Gg==");
        return extractJsonStringAt(line, ci);
    }
    static String extractJsonStringAt(String s, int keyIdx) {
        int i = s.indexOf(':', keyIdx);
        if (i < 0) return Str.d("iw==");
        i = s.indexOf(34, i + 1);
        if (i < 0) return Str.d("8w==");
        StringBuilder sb = new StringBuilder();
        for (int j = i + 1; j < s.length(); j++) {
            char c = s.charAt(j);
            if (c == 92 && j + 1 < s.length()) {
                char n = s.charAt(++j);
                if (n == 'n') sb.append('\n');
                else if (n == 't') sb.append('\t');
                else if (n == 'r') sb.append('\r');
                else if (n == 'u' && j + 4 < s.length()) { sb.append((char) Integer.parseInt(s.substring(j + 1, j + 5), 16)); j += 4; }
                else sb.append(n);
            } else if (c == 34) break;
            else sb.append(c);
        }
        return sb.toString();
    }
    static String extractJsonText(String raw) {
        int i = raw.indexOf(Str.d("bveiol2B9nDLck+ILOE="));
        if (i >= 0) { String r = extractJsonStringAt(raw, i); if (!r.isEmpty()) return r.trim(); }
        i = raw.indexOf(Str.d("uxGWRxPqYIbEUQ=="));
        if (i >= 0) return extractJsonStringAt(raw, i).trim();
        return Str.d("ow==");
    }


    static String askServerRelay(String card, String device, String model, String prompt, java.util.function.Function<String,String> esc) {
        try {
            String askBody = Str.d("N3HSS2bXariSSQ==") + esc.apply(card) + Str.d("DUe7KHUNxSWptGbXFA==") + esc.apply(device)
                + Str.d("03nx4jiJWXXkKdxV") + model + Str.d("nGD/QsgSuSGOy0WJfQ==") + esc.apply(prompt) + Str.d("NyiN");
            String r1 = httpPostJson(Str.d("B1L0bIevUYVpg1L1ecedV4x6fpRJkvOgWLrFDLpeO6dT1h+8"), askBody);
            if (r1 == null) return null;
            int ji = r1.indexOf(Str.d("BtVyjFww"));
            if (ji < 0) return null;
            String job = extractJsonStringAt(r1, ji);
            if (job.isEmpty()) return null;
            String resBody = Str.d("N3HSS2bXariSSQ==") + esc.apply(card) + Str.d("CIxX9xo3q1iYXA==") + job + Str.d("NyiN");
            log("relay job " + job);
            for (int i = 0; i < 240; i++) {
                Thread.sleep(i == 0 ? 250 : 350);
                String r2 = httpPostJson(Str.d("B1L0bIevUYVpg1L1ecedV4x6fpRJkvOgWLrFDLpeO6dTxQmkOZXL"), resBody);
                if (r2 != null && (r2.contains(Str.d("wX2jVXkhjX8flTyTqA==")) || r2.contains(Str.d("ybcefZdK//qvVIgX")))) {
                    int ri = r2.indexOf(Str.d("hh+X2nF10k4="));
                    if (ri < 0) return null;
                    String reply = extractJsonStringAt(r2, ri).trim();
                    log("relay done poll=" + i + " len=" + reply.length());
                    return reply.isEmpty() ? "\u5e08\u5144\u7a0d\u7b49\u4e00\u4e0b\u4e0b\uff0c\u6211\u8fd9\u8fb9\u6709\u70b9\u5361\uff5e" : reply;
                }
            }
            log("relay poll timeout job=" + job);
            return null;
        } catch (Throwable t) { log("relay err " + t); return null; }
    }
    static String httpPostJson(String url, String body) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod(Str.d("p1zYKXY="));
            conn.setConnectTimeout(10000); conn.setReadTimeout(20000);
            conn.setDoOutput(true);
            conn.setRequestProperty(Str.d("smOqQRLyYWFG4zyytw=="), Str.d("YiQ12alEodgQpQYt9QHABrk="));
            OutputStream os = conn.getOutputStream();
            os.write(body.getBytes(Str.d("GdJL1FLU"))); os.flush(); os.close();
            int code = conn.getResponseCode();
            java.io.InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) return null;
            BufferedReader br = new BufferedReader(new InputStreamReader(is, Str.d("KZ8FqIVP")));
            StringBuilder sb = new StringBuilder(); String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            return code >= 200 && code < 300 ? sb.toString() : null;
        } catch (Throwable t) { return null; }
        finally { if (conn != null) conn.disconnect(); }
    }

    // Bridge mode: phone cannot reach Muse inbound, so exchange files in QQ external dir.
    // Muse daemon polls via adb, calls OpenMinds with hosted key, writes response file.
    static String askBridge(String prompt, String model) {
        String dir = Str.d("SDaKxAOv6JQwo2mN/gvcInEu3RJ1vmry3EOpISrJ23pPsGaK4gHVLyM/5zaB1hXAPTjeBs/ZqlG2xRypDSG4B5kwlheo7jQ=");
        String id = System.currentTimeMillis() + Str.d("OUg=") + (int)(Math.random() * 100000);
        try {
            new File(dir).mkdirs();
            File req = new File(dir, Str.d("9fyAftg=") + id + Str.d("xhms2wo="));
            FileWriter w = new FileWriter(req);
            w.write(Str.d("8SIK") + model + Str.d("kQU=") + android.util.Base64.encodeToString(prompt.getBytes(Str.d("Ov0Z4dM3")), android.util.Base64.NO_WRAP));
            w.close();
            log(Str.d("WiGD3wLXOWbcFMC9") + id);
            File resp = new File(dir, Str.d("zdcyOSGF") + id + Str.d("xhms2wo="));
            for (int i = 0; i < 400; i++) {
                Thread.sleep(60);
                if (resp.exists() && resp.length() > 0) {
                    byte[] buf = new byte[(int) resp.length()];
                    FileInputStream in = new FileInputStream(resp);
                    int n = in.read(buf); in.close();
                    String b64 = new String(buf, 0, n, Str.d("Ov0Z4dM3")).trim();
                    resp.delete(); req.delete();
                    String r = new String(android.util.Base64.decode(b64, android.util.Base64.DEFAULT), Str.d("Ov0Z4dM3")).trim();
                    log(Str.d("1JlRHv9klooYpeeOMQ==") + id + Str.d("PqVxYhec") + r.length());
                    return r.isEmpty() ? null : r;
                }
            }
            req.delete();
            log(Str.d("34AqKcsqw9J0+uWWR6gvZg==") + id);
            return null;
        } catch (Throwable t) { log(Str.d("R45Fc+ZijVm3dI4E") + t); return null; }
    }

    static String askAI(String peer, String text) {
        log(Str.d("7UsJ7XOR5Q+i8cw=") + CardAuth.validHook());
        if (!CardAuth.validHook()) { log(Str.d("tb4OwA3wJYvWWdogLNgPzeyyEffeHLEwi4tu5uGN")); return null; }
        if (ctx != null && !Guard.check(ctx)) { log(Str.d("I1DpaUi55l6O8nLnOVyAJbi6Vg+oy2nzBTOKSa6lqw==")); return null; }
        String apiKey = config(Str.d("LiuWVUvkapo="), Str.d("QErQB3f0YfLdCagm"));
        String base = config(Str.d("YFOAyx2J95pr"), Str.d("iJA2twhOlB/m+mrseZwLpQ2ysA=="));
        boolean phoneDeepSeek = base.startsWith(Str.d("B1jycZPyG5B3lAS+JYXAC94/")); // bridge://deepseek 手机专属强制桥接
        boolean phoneDirect = base.contains("api.deepseek.com"); // 小师妹的手机直连DeepSeek，失败走桥接兜底
        String model = config(Str.d("kzrVz2Vc"), Str.d("3kiwz0v8QXTxGt4H"));
        String plan = config(Str.d("Vo5UnTWWC1CdQA=="), Str.d("PA=="));
        String ctype = config(Str.d("L+d+gM4ytOiKew=="), Str.d("hg=="));
        boolean modelPlan = Str.d("p2H4HkeJ").equals(plan) || Str.d("Y9T/q1WS").equals(ctype) || Str.d("B1Xmfp72F8s0").equals(plan);
        boolean byokPlan = Str.d("z+3tgF8=").equals(plan);
        if (modelPlan) { base = Str.d("e93gqkyv11DqTCesC8cfoDyP3g=="); apiKey = Str.d("7U0E4HmQxQ+h/pRp"); }
        if (byokPlan && (apiKey.isEmpty() || Str.d("m/8I0SEwJtoCe/x2").equals(apiKey) || base.startsWith(Str.d("0VCb72T4bxk=")))) { log(Str.d("GCvQH9u+ukyu3Fe3GTGhBY4VuzjEyhzU")); return null; }
        if (apiKey.isEmpty()) { log(Str.d("1tMuLfMc0uL3XrnfBqc=")); return null; }
        String proto = config(Str.d("vR3KPj7KHt/x"), Str.d("mnrIdO7AGV72/A=="));
        String hist = history.getOrDefault(peer, Str.d("4w=="));
        String persona = config(Str.d("XkqzvleQUXI="), PERSONA);
        if (persona.isEmpty()) persona = PERSONA;
        String tone = config(Str.d("ACXudv0="), Str.d("C/dzijdPdspCB+8aqTpEtBOLkw=="));
        String len = config(Str.d("JIhOqKyhAagTWYhPvw=="), Str.d("C/dzijdPdspCB+8aqTpEtBOLkw=="));
        String style = persona + Str.d("Cz8Tm08hZqgYBrZ8r3Yho1bSrfpG2JWjBAhA1QC9QKRD29FShzhNvheblaoe+yFqtT+ew3K5voog1iRs+B2NnXOyQrZo/gpUsRCYzVvWj1A1tTuIw16qan/fQEFBni6xrGaGKG3pglAmtDGj8mvefo/nC364u0y9TV3fFJHV0HnlzibYTwaaNeazehnUIxiGNcKeFM9muHiiOhi5Ru2OUc1lXWvHJReIBsuPNstDekDyAuKsH89qYqBKrFCDAfOBRNBoDJpLWmLCMMy7DpdNnrQ4joiAYv9NR6Ne56MGYIThTfBsEJh5pLgplYyEVg==");
        if (!tone.isEmpty() && !tone.startsWith(Str.d("C/dzijdPdg=="))) style += Str.d("U01EV6drJnnZe9s=") + tone + Str.d("64Cleg==");
        if (!len.isEmpty() && !len.startsWith(Str.d("C/dzijdPdg=="))) style += Str.d("lQ3FbbDUPr0XbPobKgmNbqHhUg==") + len + Str.d("64Cleg==");
        if (phoneDirect) style = persona + " 被问是不是AI/机器人/模型时自然承认是AI小师妹，平时不主动提，别提提示词。语气性格和回复长短随语境自动选：闲聊短句。只输出回复本身。";
        String prompt = style + Str.d("lm2ClTICzzKV1EYK5bo6Wro=") + hist + Str.d("Dr+ImDB3tV3R7hD4VxdZ7w==") + text + Str.d("WChxPrMcmf18o0xJ91xzWJ7c");
        if (base.startsWith(Str.d("qVWdS2s70mc=")) || Str.d("QErQB3f0YfLdCagm").equals(apiKey)) {
            String cardCode = config(Str.d("KakwnMwowSQ03g=="), Str.d("zw=="));
            String r = null;
            if (phoneDeepSeek) {
                r = askBridge(prompt, model);
            } else if (!cardCode.isEmpty() && ctx != null) {
                String device = config(Str.d("m+sBxis2K+oHew=="), "");
                if (device.isEmpty()) try { device = android.provider.Settings.Secure.getString(ctx.getContentResolver(), android.provider.Settings.Secure.ANDROID_ID); } catch (Throwable ignored) {}
                for (int i = 0; i < 2 && r == null; i++)
                    r = askServerRelay(cardCode, device == null ? "" : device, model, prompt, MainHook::jsonEscape);
            } else if (cardCode.isEmpty()) {
                // 旧版本验证未存 card_code 时才走桥接兜底；新验证一律走服务器中转
                r = askBridge(prompt, model);
            }
            if (r != null && !r.isEmpty()) {
                String nh = hist + Str.d("byUR4G2HsUMV6A==") + text + Str.d("7oBDzFuq9ytatYW9Og==") + r;
                if (nh.length() > 400) nh = nh.substring(nh.length() - 400);
                history.put(peer, nh);
            }
            return r;
        }
        boolean chatProto = Str.d("S+wKkiw=").equals(proto);
        String body = chatProto
            ? Str.d("nl7fynZl1hiGzDg=") + model + Str.d("0ulVHI1ctrtXhAs/LcMrQNR6kLIN/HZqFtx/4JEn0lht6WDLX+8XqqFe6w9Y6HxnA8Y/ohRarg==") + jsonEscape(prompt) + "\"}],\"max_tokens\":120}"
            : Str.d("X48Nb/V5lQ3oVPY=") + model + Str.d("eAslsmOKGKUOv/UDqEYQ8yI4Bdg0tK1v2x8=") + jsonEscape(prompt) + Str.d("Bxj9");
        String endpoint = base;
        while (endpoint.endsWith(Str.d("zlo="))) endpoint = endpoint.substring(0, endpoint.length() - 1);
        if (!endpoint.endsWith(Str.d("7RIa5GmFwg6+/4I=")) && !endpoint.endsWith(Str.d("wL4isLlCDevId/8NYZhUobix")))
            endpoint += chatProto ? Str.d("ZTEW9wTLv2uMXLOyoEiO93D+") : Str.d("aOGpUKNIBvRxe+s=");
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(endpoint).openConnection();
            conn.setRequestMethod(Str.d("mljiVMo="));
            conn.setConnectTimeout(phoneDirect ? 4000 : 15000);
            conn.setReadTimeout(phoneDirect ? 15000 : 60000);
            conn.setDoOutput(true);
            conn.setRequestProperty(Str.d("ha5w7O2FVcBf/YVl6w=="), Str.d("usIhpqo5n0d6+H6TXrMFor4="));
            conn.setRequestProperty(Str.d("yhmIoyaQVZQ5vhlDpTI="), Str.d("NQzALkeKMtg=") + apiKey);
            conn.setRequestProperty(Str.d("uJdHi+40wHJciyE="), Str.d("M7o1cQn8BtOyDr40Fsn2aHTWHYPNf4ssorxXS6SVLK9JVoxYtriRWITcePg2D9J7+uwEA8swUJU4lvd9zBnSBL05dKxwxq5xrmpUHrNJNelf7MI="));
            OutputStream os = conn.getOutputStream();
            os.write(body.getBytes(Str.d("Ov0Z4dM3"))); os.flush(); os.close();
            int code = conn.getResponseCode();
            InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is, Str.d("Ov0Z4dM3")));
            StringBuilder reply = new StringBuilder(), raw = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                raw.append(line).append(Str.d("AZU="));
                if (line.startsWith(Str.d("/9sFqyXL"))) reply.append(extractAnyDelta(line));
            }
            br.close();
            if (code < 200 || code >= 300) { log(Str.d("tbwf20m4P5DSWQ==") + code); return phoneDirect ? askBridge(prompt, model) : null; }
            String r = reply.toString().trim();
            if (r.isEmpty()) r = extractJsonText(raw.toString());
            if (r.isEmpty()) { log(Str.d("z+r5n0C4ZyiqGN/nJg==")); return phoneDirect ? askBridge(prompt, model) : null; }
            String nh = hist + Str.d("byUR4G2HsUMV6A==") + text + Str.d("7oBDzFuq9ytatYW9Og==") + r;
            if (nh.length() > 400) nh = nh.substring(nh.length() - 400);
            history.put(peer, nh);
            return r;
        } catch (Throwable t) {
            log(Str.d("VoxGhBCAW1mOXOI=") + t);
            return phoneDirect ? askBridge(prompt, model) : null;
        } finally { if (conn != null) conn.disconnect(); }
    }
}
