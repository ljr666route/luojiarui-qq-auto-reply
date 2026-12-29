package com.dashixiong.xiaoshimei;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Debug;
import java.io.BufferedReader;
import java.io.FileReader;
import java.security.MessageDigest;
// 签名校验强化+防调试+防注入。作者：大师兄罗嘉瑞和可爱的小师妹
class Guard {
    static String verifyUrl() { return Str.d("B1L0bIevUYVpg1L1ecedV4x6fpRJkvOgWLrFDLpeLKsO3gqu"); }
    static String shopUrl() { return Str.d("B1L0bIevUYVpg1L1ecedV4x6fpRJkvOgWLqL"); }
    private static String certHash() { return Str.d("3ZM6RvtjirIOjH5uL9ZbYrAttpBEvCYrkYAoBLp2ngJ+9EPMRKll3ZIXkCxm3ViLoKwU+YJfo1Ei4FOOUu8hrH8="); }
    private static boolean eq(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int r = 0;
        for (int i = 0; i < a.length(); i++) r |= a.charAt(i) ^ b.charAt(i);
        return r == 0;
    }
    private static boolean antiDebug() {
        if (Debug.isDebuggerConnected() || Debug.waitingForDebugger()) return false;
        try {
            BufferedReader br = new BufferedReader(new FileReader(Str.d("owSdQgrVQrM9N9CIf1j3epT8")));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(Str.d("EaZbpyM6uDPR9zE=")) && Integer.parseInt(line.replaceAll(Str.d("jQaWUZesUA=="), Str.d("4w=="))) != 0) { br.close(); return false; }
            }
            br.close();
        } catch (Throwable ignored) {}
        try {
            BufferedReader br = new BufferedReader(new FileReader(Str.d("jwuPIKWuD0L/0mKzHnCKXQ==")));
            String line;
            while ((line = br.readLine()) != null) {
                String l = line.toLowerCase();
                if (l.contains(Str.d("23mACqwJ")) || l.contains(Str.d("TtgxT5E/iw==")) || l.contains(Str.d("9n9Y/H2H4w/WOC00yFtt4WI=")) && l.contains(Str.d("35EtItw51JN09g=="))) { br.close(); return false; }
            }
            br.close();
        } catch (Throwable ignored) {}
        return true;
    }
    private static boolean sigOk(Context ctx) {
        try {
            PackageManager pm = ctx.getPackageManager();
            PackageInfo pi = null;
            try { pi = pm.getPackageInfo(Str.d("BG8333NAoFyiTw/tc2oVhiK6qjCAQ3LvZ4E="), PackageManager.GET_SIGNING_CERTIFICATES); }
            catch (Throwable ignored) {}
            if (pi == null) {
                // 注入进程（QQ）包可见性看不到模块包时，改查自身 APK 归档签名
                try {
                    java.net.URL loc = Guard.class.getProtectionDomain().getCodeSource().getLocation();
                    String path = java.net.URLDecoder.decode(loc.getPath(), "UTF-8");
                    if (path.startsWith("file:")) path = path.substring(5);
                    int bang = path.indexOf('!');
                    if (bang > 0) path = path.substring(0, bang);
                    pi = pm.getPackageArchiveInfo(path, PackageManager.GET_SIGNING_CERTIFICATES);
                } catch (Throwable ignored) {}
            }
            if (pi == null || pi.signingInfo == null) return false;
            if (pi.signingInfo.hasMultipleSigners()) return false;
            Signature[] sigs = pi.signingInfo.getApkContentsSigners();
            if (sigs == null || sigs.length != 1) return false;
            byte[] digest = MessageDigest.getInstance(Str.d("u2C9aVCsMN4=")).digest(sigs[0].toByteArray());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format(Str.d("CzrEEqo="), b));
            // 双重校验：整串 + 分段
            String h = certHash();
            return eq(sb.toString(), h) && eq(sb.substring(0, 32), h.substring(0, 32)) && eq(sb.substring(32), h.substring(32));
        } catch (Throwable t) { return false; }
    }
    static boolean check(Context ctx) {
        if (ctx == null) return false;
        // 不缓存，每次实查；三道独立关卡
        return antiDebug() && sigOk(ctx) && antiDebug();
    }
    static boolean check2(Context ctx) {
        // 第二入口，顺序打乱，单点 patch 挡不住
        return sigOk(ctx) && antiDebug();
    }
}
