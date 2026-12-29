# 大师兄和小师妹 混淆拉满 作者：大师兄罗嘉瑞和可爱的小师妹
-keep class com.dashixiong.xiaoshimei.MainHook {
    public <init>();
    public void handleLoadPackage(de.robv.android.xposed.callbacks.XC_LoadPackage$LoadPackageParam);
}
-keep class com.dashixiong.xiaoshimei.ConfigActivity {
    public <init>();
}
-dontwarn de.robv.android.xposed.**
-allowaccessmodification
-repackageclasses ''
-flattenpackagehierarchy ''
-renamesourcefileattribute ''
-optimizationpasses 5
-overloadaggressively
-useuniqueclassmembernames
-keepattributes *Annotation*
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}
-printmapping build/mapping.txt
-keep class com.dashixiong.xiaoshimei.NotifyService { public <init>(); }
-keep class com.dashixiong.xiaoshimei.AccessService { public <init>(); }
-keep class com.dashixiong.xiaoshimei.ApkProvider { public <init>(); public *** openFile(...); public *** getType(...); }
-classobfuscationdictionary obf-dict.txt
-packageobfuscationdictionary obf-dict.txt
-obfuscationdictionary obf-dict.txt
-keepattributes !SourceFile,!LineNumberTable,!LocalVariableTable,!LocalVariableTypeTable
-dontwarn **
-keep class com.dashixiong.xiaoshimei.KeepAlive$KeepAliveService { public <init>(); }
-keep class com.dashixiong.xiaoshimei.KeepAlive$BootReceiver { public <init>(); }

-keep class com.dashixiong.xiaoshimei.WakeActivity { public <init>(); }
