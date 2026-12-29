package com.dashixiong.xiaoshimei;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;
// 云更新 APK 文件提供者（自写 FileProvider，不依赖 androidx）。作者：大师兄罗嘉瑞和可爱的小师妹
public class ApkProvider extends ContentProvider {
    public boolean onCreate() { return true; }
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        try {
            File dir = new File(getContext().getCacheDir(), "updates");
            File f = new File(dir, "zidonghuifu.apk");
            String canon = f.getCanonicalPath();
            if (!canon.startsWith(dir.getCanonicalPath()) || !f.isFile())
                throw new FileNotFoundException("apk not found");
            return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
        } catch (FileNotFoundException e) { throw e; }
        catch (Exception e) { throw new FileNotFoundException(String.valueOf(e)); }
    }
    public String getType(Uri uri) { return "application/vnd.android.package-archive"; }
    public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    public Uri insert(Uri u, ContentValues v) { return null; }
    public int delete(Uri u, String s, String[] a) { return 0; }
    public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
