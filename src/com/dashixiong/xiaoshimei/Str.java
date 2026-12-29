package com.dashixiong.xiaoshimei;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
// 字符串加密。作者：大师兄罗嘉瑞和可爱的小师妹
final class Str {
    private static final int[] K = {0x51,0x9e,0x27,0xc4,0x08,0x7b,0xf1,0x3d,0xa6,0x5c,0x92,0x14,0xde,0x68,0xbb,0x40,0x7a,0xe3,0x19,0x88,0x2f,0xd0,0x64,0xab};
    static String d(String s) {
        byte[] b = Base64.decode(s, Base64.DEFAULT);
        int salt = b[0] & 0xff;
        byte[] out = new byte[b.length - 1];
        for (int i = 0; i < out.length; i++)
            out[i] = (byte) ((b[i + 1] & 0xff) ^ K[(i + salt) % K.length] ^ ((i * 31 + salt) & 0xff) ^ ((i >> 1) & 0xff));
        return new String(out, StandardCharsets.UTF_8);
    }
}
