package com.dashixiong.xiaoshimei;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;
import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;
// 无root模式 AI 生成：与 root 模式同一套人设/中转。作者：大师兄罗嘉瑞和可爱的小师妹
class AiClient {
    static final String TAG = Str.d("aIq6RrhREfNtcP/aWZRCCv1ojN0R");
    static final ConcurrentHashMap<String,String> history = new ConcurrentHashMap<>();
    static SharedPreferences prefs(Context c){ return c.getSharedPreferences(Str.d("iJErsApAlg=="), Context.MODE_PRIVATE); }
    static boolean enabled(Context c){
        SharedPreferences p = prefs(c);
        String m=p.getString(Str.d("bN+MdO0="),Str.d("iIArsRg="));
        return (Str.d("96TfGqgKOg==").equals(m) || "rootnolsp".equals(m))
            && CardAuth.validPrefs(p)
            && Guard.check2(c);
    }
    static boolean groupOn(Context c){ return !Str.d("skakQxXy").equals(prefs(c).getString(Str.d("lgD6HNvyeP9hQYXK"),Str.d("fACSP4A="))); }
    static String ask(Context ctx, String peer, String text){
        try{
            SharedPreferences p = prefs(ctx);
            if(!CardAuth.validPrefs(p)) return null;
            if(!Guard.check(ctx)) return null;
            String apiKey = p.getString(Str.d("oSOpP4+kP4o="),Str.d("AlWJKEboynboCGyR"));
            String base = p.getString(Str.d("WED1/VmmVAf1"),Str.d("rbRPvskQvUp05hTWGKoyuTghow=="));
            String model = p.getString(Str.d("W746LLgS"),Str.d("qJ4ptO0YFKGScYgl"));
            String plan = p.getString(Str.d("braspU2u82j1aA=="),Str.d("YQ=="));
            String ctype = p.getString(Str.d("2p5cYyn6PkicIQ=="),Str.d("Yw=="));
            boolean modelPlan = Str.d("quBihRi5").equals(plan) || Str.d("PJFGsL2y").equals(ctype) || Str.d("B1Xmfp72F8s0").equals(plan);
            boolean byokPlan = Str.d("pqAX2/c=").equals(plan);
            if (modelPlan) { base = Str.d("madYq00Y6CokWcIyobUjjlJ79A=="); apiKey = Str.d("Ts88SpU/l7ognUSJ"); }
            if (byokPlan && (apiKey.isEmpty() || Str.d("2PkFUZM7Yg/jFtLr").equals(apiKey) || base.startsWith(Str.d("9J4aqwmztAU=")))) return null;
            String proto = p.getString(Str.d("tBrJJyQnzRtq"),Str.d("m/0BwzI6IMYLbA=="));
            String persona = p.getString(Str.d("ksUQq+aSfIg="),Str.d("9g=="));
            if(persona.isEmpty()) persona = Str.d("C/tJgDRdccJiEO0uuzdslxujhaQczNJl5wxE4gOFXadMytpUsTtGpxevgasezipulDGq73+CtYUZ6ildwx+FpXevQLRDxQZCmBWR81b3plElsTi35FC1b9kSFSdN2lqk1BaMVDjv6D04+HGPtDjWG9DrYjmb+B6aOi3BYcbAjT3bpFjYKH6TcK6nDX/VYXGrYLCifqJrzhqsUHWaH4ezFItiOyHwZ06mYKujdIlqOy74aI2RYK5WNsdbwDiMS7K0CZBZY/JnFirzSZmgR/JO4vwr3/mMBYFcCO9tndM+Pf7XOo9HddFI7fIQ1uiuMeRe8PcVpwY3X9okD+B2jsUsyTvqTQ+U0Cy+Eg/nSdEWh33YExLUVtbPRdcCcE6sOjr3NdX+N8YJhmfCGSXtWdUkc6o8hUfcFPLfW8kiAb4WaXGrB931C9QyXrgErV/1QOYLTb4d3YV2YoeUcv4KPo0BuZVjkaPKTd0gTb072YlTF5JMTok9w5pxmFJA5Zc+");
            String tone = p.getString(Str.d("Wc4OcP0="),Str.d("C/dzijdPdspCB+8aqTpEtBOLkw=="));
            String len = p.getString(Str.d("y61REP58QQnbIa6gKQ=="),Str.d("C/dzijdPdspCB+8aqTpEtBOLkw=="));
            String hist = history.getOrDefault(peer,Str.d("9Q=="));
            String style = persona + Str.d("Cz8Tm08hZqgYBrZ8r3Yho1bSrfpG2JWjBAhA1QC9QKRD29FShzhNvheblaoe+yFqtT+ew3K5voog1iRs+B2NnXOyQrZo/gpUsRCYzVvWj1A1tTuIw16qan/fQEFBni6xrGaGKG3pglAmtDGj8mvefo/nC364u0y9TV3fFJHV0HnlzibYTwaaNeazehnUIxiGNcKeFM9muHiiOhi5Ru2OUc1lXWvHJReIBsuPNstDekDyAuKsH89qYqBKrFCDAfOBRNBoDJpLWmLCMMy7DpdNnrQ4joiAYv9NR6Ne56MGYIThTfBsEJh5pLgplYyEVg==");
            if (!tone.isEmpty() && !tone.startsWith(Str.d("C/dzijdPdg=="))) style += Str.d("avJ12AO598lMw5c=") + tone + Str.d("2aRfUA==");
            if (!len.isEmpty() && !len.startsWith(Str.d("C/dzijdPdg=="))) style += Str.d("8Yy3aKKP4XDLPHejIu6DQlC2iw==") + len + Str.d("2aRfUA==");
            String prompt = style
                + Str.d("GY0VdONsr1LGrAnnXUyMtp0=") + hist + Str.d("kr+QdiwbhFDRlCP7JQ9ZGQ==") + text + Str.d("BXQwz0o6iCDmNxqbvgJinHMX");
            String r;
            if(base.startsWith(Str.d("cGge3yCmvHc=")) || Str.d("vR3UMCnAFd/xrkS5").equals(apiKey)) {
                String cardCode = p.getString(Str.d("6PGFTKgWMqoN0A=="),Str.d("9Q=="));
                r = null;
                if (!cardCode.isEmpty()) {
                    String device = "";
                    try { device = android.provider.Settings.Secure.getString(ctx.getContentResolver(), android.provider.Settings.Secure.ANDROID_ID); } catch (Throwable ignored) {}
                    for (int i = 0; i < 3 && r == null; i++)
                        r = askServerRelay(cardCode, device == null ? "" : device, model, prompt, AiClient::jsonEscape);
                } else {
                    // 旧版本验证未存 card_code 时才走桥接兜底；新验证一律走服务器中转
                    r = askBridge(ctx, prompt, model);
                }
            }
            else r = askDirect(base, apiKey, model, prompt, proto);
            if(r != null && !r.isEmpty()){
                String nh = hist + Str.d("3iUlFN8s+fzmSQ==") + text + Str.d("EGAp5mtEwSWk+wRehA==") + r;
                if(nh.length() > 400) nh = nh.substring(nh.length()-400);
                history.put(peer, nh);
                if(r.length() > 500) r = r.substring(0,500);
            }
            return r;
        }catch(Throwable t){ Log.i(TAG,Str.d("A6lFSf8vTsIsmKt0g0OYcQ==")+t); return null; }
    }
    static String askBridge(Context ctx, String prompt, String model){
        try{
            File ext = ctx.getExternalFilesDir(null);
            if(ext == null) return null;
            File dir = new File(ext, Str.d("UyXekW7q8w==")); dir.mkdirs();
            String id = System.currentTimeMillis() + Str.d("MEw=") + (int)(Math.random()*100000);
            File req = new File(dir, Str.d("LjiDTTk=") + id + Str.d("oPQovgA="));
            FileWriter w = new FileWriter(req);
            w.write(Str.d("BTPo") + model + Str.d("iWA=") + Base64.encodeToString(prompt.getBytes(Str.d("Sjj5x/AN")), Base64.NO_WRAP)); w.close();
            File resp = new File(dir, Str.d("QEjZFWS8") + id + Str.d("q0G264w="));
            for(int i=0;i<400;i++){
                Thread.sleep(60);
                if(resp.exists() && resp.length() > 0){
                    byte[] buf = new byte[(int)resp.length()];
                    FileInputStream in = new FileInputStream(resp);
                    int n = in.read(buf); in.close();
                    String b64 = new String(buf,0,n,Str.d("PtBJQVSZ")).trim();
                    resp.delete(); req.delete();
                    String r = new String(Base64.decode(b64, Base64.DEFAULT),Str.d("y4pgJr89")).trim();
                    return r.isEmpty()?null:r;
                }
            }
            req.delete(); return null;
        }catch(Throwable t){ Log.i(TAG,Str.d("LZNHs7VamQBvKNg/Rp50qVUPrw==")+t); return null; }
    }
    static String askDirect(String base, String apiKey, String model, String prompt, String proto){
        HttpURLConnection conn = null;
        try{
            boolean chatProto = Str.d("9J8Aoxk=").equals(proto);
            String body = chatProto
                ? Str.d("5iZnMs4dbuBOhHA=") + model + Str.d("4lI53SWTTYA6qlcIlkatpwbfUHQuxjtGmSfT4RmICYMgpxwc5GqRTXP7K8lbshGrrF2zQ1y1NQ==") + jsonEscape(prompt) + Str.d("lcw4sig=")
                : Str.d("5iZnMs4dbuBOhHA=") + model + Str.d("qRXDAHwoxThGlHT0UQH0eStQwDigui7REiE=") + jsonEscape(prompt) + Str.d("k3XH");
            String endpoint = base;
            while (endpoint.endsWith(Str.d("wso="))) endpoint = endpoint.substring(0, endpoint.length() - 1);
            if (!endpoint.endsWith(Str.d("KeUji9sHzSUj3hA=")) && !endpoint.endsWith(Str.d("e5Dxq0m8nQmqDjiwC90bpjyY")))
                endpoint += chatProto ? Str.d("XaJ7WYsx8rNSR/HHdP8Nc5le") : Str.d("JNVZvbOoMaoFUpw=");
            conn = (HttpURLConnection)new URL(endpoint).openConnection();
            conn.setRequestMethod(Str.d("VNpUe6Q=")); conn.setConnectTimeout(15000); conn.setReadTimeout(60000);
            conn.setDoOutput(true);
            conn.setRequestProperty(Str.d("0ogWUIpNqqobvVB1PA=="),Str.d("PuRtdxXIMLWwP5VOJ/lgkB0="));
            conn.setRequestProperty(Str.d("tZwaxgG/OY3YGNgsMd8="),Str.d("mHyOJJKtK8o=") + apiKey);
            conn.setRequestProperty(Str.d("zEfw1Rodx/tLgUM="),Str.d("S8INiTGULjuaZpbcPtHucGzOBZvVV+MESpQ/Y0ytVJexbvRgTpD5cGz0ENDeF8pj4vQcG9PYeP0Qft8V5OHqfIXBTNRILoYZhoJ8dptRLfFH9No="));
            OutputStream os = conn.getOutputStream();
            os.write(body.getBytes(Str.d("PLdnhvX4"))); os.flush(); os.close();
            int code = conn.getResponseCode();
            InputStream is = code>=200&&code<300 ? conn.getInputStream() : conn.getErrorStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is,Str.d("vMZf2Z5T")));
            StringBuilder reply = new StringBuilder(), raw = new StringBuilder(); String line;
            while((line=br.readLine())!=null){ raw.append(line); if(line.startsWith(Str.d("s8Nt7MtX"))) reply.append(extractAnyDelta(line)); }
            br.close();
            if(code<200||code>=300) return null;
            String r = reply.toString().trim();
            if(r.isEmpty()) r = extractJsonText(raw.toString());
            return r.isEmpty()?null:r;
        }catch(Throwable t){ Log.i(TAG,Str.d("DyE73Rtu8zru2Br+IzPenQ==")+t); return null; }
        finally{ if(conn!=null) conn.disconnect(); }
    }
    static String jsonEscape(String s){
        StringBuilder sb = new StringBuilder();
        for(int i=0;i<s.length();i++){
            char c = s.charAt(i);
            if(c==34) sb.append(Str.d("6q+j"));
            else if(c==92) sb.append(Str.d("hbFD"));
            else if(c==10) sb.append(Str.d("JRGR"));
            else if(c==13) sb.append(Str.d("kwvI"));
            else if(c==9) sb.append(Str.d("gYFG"));
            else if(c<0x20) sb.append(String.format(Str.d("fCiVb9VoMQ=="),(int)c));
            else sb.append(c);
        }
        return sb.toString();
    }
    static String extractDelta(String line){
        if(!line.contains(Str.d("WdUUauhy5uQUris6jdR+Xf98"))) return Str.d("cQ==");
        int i = line.indexOf(Str.d("BVyxGqmrUYo="));
        if(i<0) return Str.d("kQ==");
        i = line.indexOf(34, line.indexOf(58,i)+1);
        if(i<0) return Str.d("UQ==");
        StringBuilder sb = new StringBuilder();
        for(int j=i+1;j<line.length();j++){
            char c = line.charAt(j);
            if(c==92 && j+1<line.length()){
                char n = line.charAt(++j);
                if(n==110) sb.append((char)10);
                else if(n==116) sb.append((char)9);
                else if(n==114) sb.append((char)13);
                else if(n==117 && j+4<line.length()){ sb.append((char)Integer.parseInt(line.substring(j+1,j+5),16)); j+=4; }
                else sb.append(n);
            }else if(c==34) break;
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
            for (int i = 0; i < 240; i++) {
                Thread.sleep(i == 0 ? 250 : 350);
                String r2 = httpPostJson(Str.d("B1L0bIevUYVpg1L1ecedV4x6fpRJkvOgWLrFDLpeO6dTxQmkOZXL"), resBody);
                if (r2 != null && (r2.contains(Str.d("wX2jVXkhjX8flTyTqA==")) || r2.contains(Str.d("ybcefZdK//qvVIgX")))) {
                    int ri = r2.indexOf(Str.d("hh+X2nF10k4="));
                    if (ri < 0) return null;
                    String reply = extractJsonStringAt(r2, ri).trim();
                    return reply.isEmpty() ? "\u5e08\u5144\u7a0d\u7b49\u4e00\u4e0b\u4e0b\uff0c\u6211\u8fd9\u8fb9\u6709\u70b9\u5361\uff5e" : reply;
                }
            }
            return null;
        } catch (Throwable t) { return null; }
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
}
