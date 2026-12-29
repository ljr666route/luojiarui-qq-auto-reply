package com.dashixiong.xiaoshimei;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
// 模式选择（root/无root）+ 权限授权状态。作者：大师兄罗嘉瑞和可爱的小师妹
public class ModeUi {
    static Runnable refresher;
    static volatile Boolean rootCache;
    static int dp(Activity a,int v){ return (int)(v*a.getResources().getDisplayMetrics().density); }
    static GradientDrawable bg(Activity a,int c1,int c2,int r){
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{c1,c2});
        g.setCornerRadius(dp(a,r)); return g;
    }
    public static boolean installed(Activity a,String pkg){
        try{ a.getPackageManager().getPackageInfo(pkg,0); return true; }catch(Exception e){ return false; }
    }
    public static boolean accessibilityOn(Activity a){
        try{
            String s=Settings.Secure.getString(a.getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            return s!=null && s.contains(a.getPackageName());
        }catch(Exception e){ return false; }
    }
    public static boolean notifyOn(Activity a){
        try{
            String s=Settings.Secure.getString(a.getContentResolver(),Str.d("LGb1bkGXPqadRlPi0GaMKI++ModetzKtBUOKVbK9TA=="));
            return s!=null && s.contains(a.getPackageName());
        }catch(Exception e){ return false; }
    }
    public static boolean batteryOk(Activity a){
        try{
            PowerManager pm=(PowerManager)a.getSystemService(Context.POWER_SERVICE);
            return pm!=null && pm.isIgnoringBatteryOptimizations(a.getPackageName());
        }catch(Exception e){ return false; }
    }
    public static boolean bgPopOk(Activity a){
        // MIUI「后台弹出界面」MIUIOP 10021：不开则通知监听无法从后台拉起 QQ 聊天页
        try{
            String miui=Build.MANUFACTURER==null?"":Build.MANUFACTURER.toLowerCase();
            if(!miui.contains("xiaomi") && !miui.contains("redmi")) return true;
            android.app.AppOpsManager om=(android.app.AppOpsManager)a.getSystemService(Context.APP_OPS_SERVICE);
            java.lang.reflect.Method m=om.getClass().getMethod("checkOpNoThrow",int.class,int.class,String.class);
            int r=(Integer)m.invoke(om,10021,android.os.Process.myUid(),a.getPackageName());
            return r==android.app.AppOpsManager.MODE_ALLOWED;
        }catch(Exception e){ return false; }
    }
    static boolean netOk(Activity a){
        try{
            ConnectivityManager cm=(ConnectivityManager)a.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo ni=cm==null?null:cm.getActiveNetworkInfo();
            return ni!=null && ni.isConnected();
        }catch(Exception e){ return false; }
    }
    static void checkRoot(Activity a,Runnable done){
        if(rootCache!=null){ done.run(); return; }
        new Thread(()->{
            boolean ok=false;
            try{
                java.lang.Process p=Runtime.getRuntime().exec(new String[]{Str.d("t4TZ"),Str.d("dHYg"),Str.d("kz7e")});
                BufferedReader br=new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line=br.readLine();
                ok=line!=null && line.contains(Str.d("5E8C/D0o"));
                p.waitFor();
            }catch(Exception ignored){}
            rootCache=ok;
            a.runOnUiThread(done);
        }).start();
    }
    static void open(Activity a,Intent i){
        try{ a.startActivity(i); }catch(Exception e){
            Toast.makeText(a,Str.d("a5ndU5Yd8yDib0HLOJYRLvQ5xAz9TrPjGKQceOAIEQSwe7DAbZkWM/co4QfqKokLN94bhN9RNg=="),Toast.LENGTH_SHORT).show();
        }
    }
    static void row(Activity a,LinearLayout root,String name,Boolean ok,String goLabel,Runnable go){
        LinearLayout r=new LinearLayout(a); r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL); r.setPadding(0,dp(a,7),0,dp(a,7));
        TextView t=new TextView(a);
        String state=ok==null?Str.d("uDKrcT05aIm5A9xHKaieexKoe9O8"):(ok?Str.d("xtVEJl43wO8SjxFlYKY="):Str.d("Naw4wxUJ3FI1z3vIaM8="));
        t.setText(name+Str.d("hHrr")+state); t.setTextSize(15);
        t.setTextColor(ok!=null&&ok?0xFF16A34A:0xFFB45309);
        r.addView(t,new LinearLayout.LayoutParams(0,-2,1f));
        if(go!=null && (ok==null || !ok)){
            Button b=new Button(a); b.setText(goLabel); b.setTextSize(13);
            b.setTextColor(0xFFFFFFFF); b.setBackground(bg(a,0xFF38BDF8,0xFF2563EB,10));
            b.setOnClickListener(v->go.run());
            r.addView(b,new LinearLayout.LayoutParams(dp(a,92),dp(a,40)));
        }
        root.addView(r);
    }
    static void build(final Activity a, LinearLayout root, final SharedPreferences prefs, final Runnable makeReadable){
        LinearLayout c=new LinearLayout(a); c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(a,18),dp(a,14),dp(a,18),dp(a,16));
        c.setBackground(bg(a,0xF2FFFFFF,0xE6EFF6FF,20));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(a,8),0,dp(a,8)); c.setLayoutParams(lp);
        TextView title=new TextView(a); title.setText(Str.d("cXATvw+H5aPwTDuOahQVsULQpg2NB8O21jWEiwQ="));
        title.setTextSize(17); title.setTextColor(0xFF1D4ED8); title.setTypeface(null,Typeface.BOLD);
        c.addView(title);
        TextView tip=new TextView(a);
        tip.setText(Str.d("1IlMGO/lWwuPfBsRrXJxQOZ98NUM1gXE+xqifAPrIcLeSxCh3gSDCR3GxSszMFTAu3a3EFzXIYQ1KDWsRUfXVlWDe9J310uTXRa6G8uQI8piHH39YSQb6A36O5UrRFm9F/DtBMsR"));
        tip.setTextColor(0xFF5B7AA6); tip.setPadding(0,dp(a,4),0,dp(a,6)); c.addView(tip);
        RadioGroup rg=new RadioGroup(a); rg.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton rbRoot=new RadioButton(a); rbRoot.setText(Str.d("kLNeh1zg+hmylnA=")); rbRoot.setTextSize(16);
        RadioButton rbNo=new RadioButton(a); rbNo.setText(Str.d("JnuSvxPWJLjK1jPtXDQ=")); rbNo.setTextSize(16);
        rg.addView(rbRoot); rg.addView(rbNo); c.addView(rg);
        String mode=prefs.getString(Str.d("yfgVdpw="),Str.d("DscCWP0="));
        if(Str.d("cGQDxCuurQ==").equals(mode)) rbNo.setChecked(true); else rbRoot.setChecked(true);
        LinearLayout perms=new LinearLayout(a); perms.setOrientation(LinearLayout.VERTICAL);
        c.addView(perms);
        final Runnable[] refresh=new Runnable[1];
        refresh[0]=()->{
            perms.removeAllViews();
            String m=prefs.getString(Str.d("lPGnRqg="),Str.d("MBO+Jzw="));
            TextView h=new TextView(a);
            h.setText(Str.d("x5QvKtg6yg==").equals(m)?Str.d("beOgSsNnfNiMGUXoKvbIQLHGIy79MPnsWaolQ0bVfhjhMYI="):Str.d("6oHuaeLmhFe7fU7E3Smum2GoWlayXaQDxkScq2LLdEg="));
            h.setTextColor(0xFF5B7AA6); h.setPadding(0,dp(a,10),0,dp(a,2)); perms.addView(h);
            boolean card=Str.d("V2N+Ask=").equals(prefs.getString(Str.d("QFndFHDOf/jDBKs9Md4="),Str.d("qA==")));
            if(Str.d("7VMH83Wa2Q==").equals(m)){
                row(a,perms,Str.d("RXOXiRvHWd+3z0/ftAbGRQ=="),accessibilityOn(a),Str.d("Eu43xVhmjHjrqg=="),
                    ()->open(a,new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
                row(a,perms,Str.d("GW6fCJhz4grM2EPOGQ=="),notifyOn(a),Str.d("fmouoGDkhwOhSg=="),
                    ()->open(a,new Intent(Str.d("EZNHojIwoweW4G7yH5E9njB7+2HdVmK+9FhC5j3tt1TNK261GVsjzCz1y2jISXan6k5Vx0bQUQ=="))));
                row(a,perms,Str.d("nsBCGv6UFpMwQ/wxyNdPx/b7Dg=="),batteryOk(a),Str.d("6HdqhSrH2SP0Ng=="),
                    ()->open(a,new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse(Str.d("LHP6bEiaPKf4")+a.getPackageName()))));
                boolean notif=true;
                if(Build.VERSION.SDK_INT>=33)
                    notif=a.checkSelfPermission(Str.d("DQT5bmMH2ijkoSGfW3DyD7jhiyGlYFP8XN/sKmzazmuveTHeRLY="))==PackageManager.PERMISSION_GRANTED;
                final boolean notifOk=notif;
                row(a,perms,Str.d("q4ZCCR+HR9yIMPEVLg=="),notifOk,Str.d("DDfNS85+zjrzrA=="),()->{
                    if(Build.VERSION.SDK_INT>=33) a.requestPermissions(new String[]{Str.d("o0qDVBfZBKR2K9PVYUXlfYjgCp4SCg3xIUHGQMjkMJcNA/PkToM=")},7);
                });
                row(a,perms,Str.d("muAqrXs/2MgZJxIfquJllUJN2ll9XJ4="),null,Str.d("g3LyE7IT2Dr7WQ=="),()->{
                    Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse(Str.d("o1uMUw7XCqVi")+a.getPackageName()));
                    open(a,i);
                });
                row(a,perms,Str.d("B98QlhIazk/kAoVc+hIm4lLJ7U3GNXVxpTkVzzbO3yvAN4NrxQ=="),bgPopOk(a),Str.d("B98OoxEb9kzFOA=="),()->{
                    try{
                        Intent i=new Intent(Str.d("B1fpbZ67F8Qs3g6vbpTQGtI7IYw77cCeepv2MYw0Hoco+D4="));
                        i.addCategory(Intent.CATEGORY_DEFAULT);
                        i.putExtra(Str.d("B1/4bIX0Idoz3A66LZA="),a.getPackageName());
                        a.startActivity(i);
                    }catch(Exception e){
                        open(a,new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse(Str.d("o1uMUw7XCqVi")+a.getPackageName())));
                    }
                });
            }else{
                boolean lsp=installed(a,Str.d("+DE5wm7Einr9/Y1W7ig8pwTW9Ho="))||installed(a,Str.d("jMoUgSQyzwrX6vJaqtAq2CvO1WXx5p9DsyU="));
                row(a,perms,Str.d("YH2y6Bel54zgVI7mNIp4N94="),lsp,Str.d("lHlGmSUazzjH+A=="),()->{
                    Intent i=a.getPackageManager().getLaunchIntentForPackage(Str.d("eEZ79z6SGbAAobJd8lkE+G99CcQ="));
                    if(i!=null) open(a,i);
                    else Toast.makeText(a,Str.d("iBT2f4SKdGmahWrveZaBYsIxU6studltpoqFJuAkSOMIrL55l3KPSNg3srzwR9XZHV/ocIxA3PAW"),Toast.LENGTH_LONG).show();
                });
            }
            if(!Str.d("7VMH83Wa2Q==").equals(m)){
                TextView guide=new TextView(a);
                guide.setText(Str.d("nleSyG3nG9VBSpVv1KkV1oCSJOPywWfyd1SNVKO0QPAG779Uu3NDxq88W5MylZN12Ep/KrtBfocS+5Zlo1tW0fMuhYZRhXNpmHSNLOFFuodH52VK9UeOeiZ+5oM09E0YxwbCi8V251IR9kT5vy7GX+y2GdwIiHHkyxLet8Jj4njzulQ="));
                guide.setTextColor(0xFF5B7AA6); guide.setPadding(0,dp(a,6),0,0); perms.addView(guide);
            }
            TextView foot=new TextView(a);
            foot.setText(Str.d("MIdfwK47Mf2ZBvpqCpow+6LuTqZ7E4Q/8aAty1oEdstJEIVN6aNR4F/uV6xQHIAN0qwJjmnpd7Vv7Qboc1JvgGc1f/Fw/p94yX49pg=="));
            foot.setTextColor(0xFF5B7AA6); foot.setPadding(0,dp(a,8),0,0); perms.addView(foot);
        };
        refresher=refresh[0];
        rg.setOnCheckedChangeListener((g,id)->{
            String m=(id==rbNo.getId())?Str.d("axE7sh3KCg=="):Str.d("m/0L3zY=");
            prefs.edit().putString(Str.d("HHkvziA="),m).commit();
            makeReadable.run();
            Toast.makeText(a,Str.d("nKdk0l3oUal2Dw==")+(Str.d("SbkgMMDTYw==").equals(m)?Str.d("p+oA2lCKJ20="):Str.d("OtoiyIo="))+Str.d("SP9RAYVyFR+jbu5uAYEl6Q8bk4CeB+ACAopJ26I/Ng=="),Toast.LENGTH_SHORT).show();
            refresh[0].run();
        });
        refresh[0].run();
        root.addView(c);
    }
}
