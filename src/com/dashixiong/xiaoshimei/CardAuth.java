package com.dashixiong.xiaoshimei;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;
import android.util.Base64;
import de.robv.android.xposed.XSharedPreferences;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
// 服务器签名验证 + 加密令牌，改配置无效。
// 作者：大师兄罗嘉瑞和可爱的小师妹
class CardAuth {
    static final String KEY_TOKEN = Str.d("C3yVUraaqkqV6mfLd+A=");
    static final String KEY_CODE = Str.d("C3yVUraavUqa6g==");
    private static final long GRACE_MS = 30L * 24 * 3600 * 1000; // 断网宽限 30 天
    private static String secret() {
        return Str.d("FaRgm0Q+9GyGQe4VrbEFsApWpWsoWg==") + Str.d("FhSqMN2ET72vzyCNAy+OILyDCALtog==") + Str.d("F9pSrGVt3J81D7QlzatCnzZ3MZ1EOeY=");
    }
    static String sha256(String s) {
        try {
            byte[] d = MessageDigest.getInstance(Str.d("B2nIWdqnS5w=")).digest(s.trim().getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format(Str.d("Bx+wKo8="), b));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
    private static String hmac(String data) {
        try {
            Mac m = Mac.getInstance(Str.d("B3LteZTGNutqjlY="));
            m.init(new SecretKeySpec(secret().getBytes(StandardCharsets.UTF_8), Str.d("B3LteZTGNutqjlY=")));
            byte[] d = m.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format(Str.d("Bx+wKo8="), b));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
    private static boolean eq(String a, String b) {
        if (a == null || b == null || a.length() != b.length() || a.isEmpty()) return false;
        int r = 0;
        for (int i = 0; i < a.length(); i++) r |= a.charAt(i) ^ b.charAt(i);
        return r == 0;
    }
    // 校验服务器验卡响应签名：v2|卡密哈希|设备|类型|套餐|到期|时间戳|随机数
    static boolean verifyServerSig(String card, String device, String type, String plan,
                                   long expire, long ts, String nonce, String sig) {
        if (sig == null || nonce == null || nonce.isEmpty()) return false;
        long now = System.currentTimeMillis() / 1000;
        if (Math.abs(now - ts) > 900) return false;
        String data = Str.d("C2nGXA==") + sha256(card) + "|" + device + "|" + type + "|" + plan + "|" + expire + "|" + ts + "|" + nonce;
        return eq(hmac(data), sig.toLowerCase());
    }
    static String deviceId(Context ctx) {
        try {
            String id = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
            return id == null ? "" : id;
        } catch (Throwable t) { return ""; }
    }
    // 跨进程一致的设备指纹（root 注入在 QQ 进程里，ANDROID_ID 与模块 App 不同，不能用它绑令牌）
    private static String buildFp() {
        return Build.MANUFACTURER + "|" + Build.MODEL + "|" + Build.DEVICE + "|" + Build.BOARD + "|" + Build.FINGERPRINT;
    }
    private static SecretKeySpec tokenKey(String card) throws Exception {
        byte[] d = MessageDigest.getInstance(Str.d("B2nIWdqnS5w="))
            .digest((secret() + "|" + card.trim() + "|" + buildFp()).getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(d, Str.d("B3vFSw=="));
    }
    // 加密令牌（服务器验签通过后签发，绑定卡密+设备）
    static String issueToken(String card, String type, String plan, long expire, String device) {
        try {
            String plain = Str.d("B0yzZA==") + type + "|" + plan + "|" + expire + "|" + device + "|" + System.currentTimeMillis();
            byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);
            Cipher c = Cipher.getInstance(Str.d("B3vFS9jSPed39Q+LIZHXB9Uz"));
            c.init(Cipher.ENCRYPT_MODE, tokenKey(card), new GCMParameterSpec(128, iv));
            byte[] enc = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] all = new byte[iv.length + enc.length];
            System.arraycopy(iv, 0, all, 0, iv.length);
            System.arraycopy(enc, 0, all, iv.length, enc.length);
            return Base64.encodeToString(all, Base64.NO_WRAP);
        } catch (Exception e) { return ""; }
    }
    // 校验令牌：能解密（密钥绑定卡密+设备指纹）+ 未过期 + 复验宽限内。返回 type|plan|expire 或 null
    static String checkToken(String token, String card) {
        try {
            if (token == null || token.isEmpty() || card == null || card.trim().isEmpty()) return null;
            byte[] all = Base64.decode(token, Base64.DEFAULT);
            if (all.length <= 12) return null;
            byte[] iv = new byte[12];
            System.arraycopy(all, 0, iv, 0, 12);
            Cipher c = Cipher.getInstance(Str.d("B3vFS9jSPed39Q+LIZHXB9Uz"));
            c.init(Cipher.DECRYPT_MODE, tokenKey(card), new GCMParameterSpec(128, iv));
            String plain = new String(c.doFinal(all, 12, all.length - 12), StandardCharsets.UTF_8);
            String[] f = plain.split("\\|", -1);
            if (f.length != 6 || !Str.d("B0yz").equals(f[0])) return null;
            String type = f[1], plan = f[2];
            if (!(Str.d("B0n1aJLn").equals(type) || Str.d("B1Tvapr0Eg==").equals(type))) return null;
            if (!(Str.d("B1fvfJL5").equals(plan) || Str.d("B1j5d5w=").equals(plan) || Str.d("B1Xmfp72F8s0").equals(plan))) return null;
            long expire = Long.parseLong(f[3]);
            long lastOk = Long.parseLong(f[5]);
            long now = System.currentTimeMillis();
            if (expire > 0 && expire * 1000 < now) return null;
            if (now - lastOk > GRACE_MS) return null;
            return type + "|" + plan + "|" + expire;
        } catch (Throwable t) { return null; }
    }
    static boolean validPrefs(SharedPreferences p) {
        return checkToken(p.getString(KEY_TOKEN, ""), p.getString(KEY_CODE, "")) != null;
    }
    // root 注入路径（QQ进程）：优先读模块 App 的 SharedPreferences，文件配置只作兜底
    static boolean validHook() {
        try {
            XSharedPreferences prefs = new XSharedPreferences(Str.d("B1nvddnxH9kw0hiyL5vUQMM9Ls0J1fmsT7c="), Str.d("B1nvdpH8GQ=="));
            prefs.reload();
            if (checkToken(prefs.getString(KEY_TOKEN, ""), prefs.getString(KEY_CODE, "")) != null) return true;
        } catch (Throwable ignored) {}
        return checkToken(MainHook.config(KEY_TOKEN, ""), MainHook.config(KEY_CODE, "")) != null;
    }
    static String nonce() {
        byte[] b = new byte[12];
        new SecureRandom().nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format(Str.d("Bx+wKo8="), x));
        return sb.toString();
    }
}
