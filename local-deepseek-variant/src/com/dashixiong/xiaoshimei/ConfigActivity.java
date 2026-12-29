
package com.dashixiong.xiaoshimei;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
public class ConfigActivity extends androidx.activity.ComponentActivity {
    static final String VERIFY_URL = Guard.verifyUrl();
    static final String SHOP_URL = Guard.shopUrl();
    static final String DEFAULT_PERSONA = Str.d("C/tJgDRdccJiEO0uuzdslxujhaQczNJl5wxE4gOFXadMytpUsTtGpxevgasezipulDGq73+CtYUZ6ildwx+FpXevQLRDxQZCmBWR81b3plElsTi35FC1b9kSFSdN2lqk1BaMVDjv6D04+HGPtDjWG9DrYjmb+B6aOi3BYcbAjT3bpFjYKH6TcK6nDX/VYXGrYLCifqJrzhqsUHWaH4ezFItiOyHwZ06mYKujdIlqOy74aI2RYK5WNsdbwDiMS7K0CZBZY/JnFirzSZmgR/JO4vwr3/mMBYFcCO9tndM+Pf7XOo9HddFI7fIQ1uiuMeRe8PcVpwY3X9okD+B2jsUsyTvqTQ+U0Cy+Eg/nSdEWh33YExLUVtbPRdcCcE6sOjr3NdX+N8YJhmfCGSXtWdUkc6o8hUfcFPLfW8kiAb4WaXGrB931C9QyXrgErV/1QOYLTb4d3YV2YoeUcv4KPo0BuZVjkaPKTd0gTb072YlTF5JMTok9w5pxmFJA5Zc+");
    static final String[] TONES = {Str.d("C/dzijdPdspCB+8aqTpEtBOLkw=="),Str.d("mu4Vrngw48snNNtJhg=="),Str.d("klHKVnJnvA+mjly7DQ=="),Str.d("pivFLHmBMI+88mLPNg=="),Str.d("htpmEueaLoQjg9V/6A=="),Str.d("Qyzj0COiDIWBSbG87w==")};
    static final String[] LENGTHS = {Str.d("C/dzijdPdspCB+8aqTpEtBOLkw=="),Str.d("tTrwH4Zsw9WPS0nK+17VLQ=="),Str.d("Tlvohhnmd+dhysR04DLToQ=="),Str.d("4VQHtQ6LTezuCAAVuWyqtg==")};
    static final String[] CHANNELS = {Str.d("S2rMa75u+3r0A/EDonFFgrZd8wUdqB5Ac54v6NAV"),Str.d("ZfnZM4EHGe51iCdmaNRaNPExkNZX1DhdrRq6m0r+DfNLtA==")};
    static final String[] OFFICIAL = {Str.d("WG3k61K4aFV8q21K+ns="),Str.d("0o8cW457obtdycyrwVfInA=="),Str.d("7mMm5jD2xkYykNUQtNZ210iLI9Y="),Str.d("L892n8NNJT9i+HKF"),Str.d("2aFGaNecNo1QxSs+EI1JKkGb")};
    static final String[] OFFICIAL_URLS = {Str.d("m+cQxDImdJpBfultv80JsSImw5VzX+c9i6o="),Str.d("nCqnFMgT7GPR3hfacSPSC97/vVe2ihKwF3mxRQ=="),Str.d("pqoawOx0vUQoD+UMyv1I7mhA08Z1aMoB2oV5vhtMjmBwCOUDz/ZO70i05L5CkeIv5js="),Str.d("0Vqd8nDsMAzXMruvBVX81m3mEo29cY5exCD8"),Str.d("0Vqd8nDsMAzXPLujRRbx0GT4FYasM8NThXmsAl3ETratTMhMIw==")};
    static final String[] OFFICIAL_PROTO = {Str.d("qv9okg26FLK5Rw=="),Str.d("gEWrTLw="),Str.d("ej410Nk="),Str.d("E/h14WE="),Str.d("iQnZL7w=")};
    static final String[] OFFICIAL_MODELS = {Str.d("cfX5Us0JRLI1gMQK"),Str.d("kKVUjVh1N908B5w5lag="),Str.d("m/4T1Sx4PtkbbA=="),Str.d("fy9XjyGerj2UHp5i5UVQ"),Str.d("JJ1Hte3sc6IaVpxT")};
    static final String[] PROTOS = {Str.d("4BTG/ljvf1Gf1TDvNfJNX7M="),Str.d("fUUF5gmHy0/maUeT2X1gzhWVBYQdlYtG")};
    static final String[] PROTO_VALS = {Str.d("ACPka+gZjDuCKQ=="),Str.d("qwyq8ow=")};
    static final String[] BRIDGE_MODELS = {Str.d("pqUewLExqVoqGOsT"),Str.d("8MbhfKVQ3zmEPi3Q")};
    static final String[] MODEL_SUGGEST = {Str.d("58AMs3HfgUOKA8Tq"),Str.d("DLUzhAXGa70dW4VC"),Str.d("u1eQTQ3tYI3bXr3nhWA="),Str.d("JSmaR4kzvjG55C6QT3L2epwU"),Str.d("+56zNYwYnjm7DA=="),Str.d("UrESKqhawhSz"),Str.d("gEusQqZTGe1uKwabdeWu"),Str.d("zhLBGuRlzsIYxzk4"),Str.d("BRm5EujrHdhv5NA=")};
    SharedPreferences prefs;
    EditText apiKey, baseUrl, allowlist, persona, cardInput;
    AutoCompleteTextView model;
    Spinner tone, replyLength, channelType, preset, protocol, bridgeModel;
    LinearLayout officialBox, thirdBox, byokBox, modelBox;
    TextView connText, officialUrl;
    String cardPlan = "";
    boolean updateBusy=false, updateDialogShown=false;
    boolean forceUpdateLocked=false, uiForceLocked=false, pendingDialogShown=false;
    String latestName="", latestLog="", latestApk="";
    String appVersion(){
        try{ return getPackageManager().getPackageInfo(getPackageName(),0).versionName; }
        catch(Exception e){ return Str.d("8wU0eo5g"); }
    }
    int dp(int v){ return (int)(v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c1,int c2,int r){
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{c1,c2});
        g.setCornerRadius(dp(r)); return g;
    }
    LinearLayout card(LinearLayout root,String title){
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18),dp(14),dp(18),dp(16));
        c.setBackground(bg(0xF2FFFFFF,0xE6EFF6FF,20));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(8),0,dp(8)); c.setLayoutParams(lp);
        TextView t=new TextView(this); t.setText(title); t.setTextSize(17);
        t.setTextColor(0xFF1D4ED8); t.setTypeface(null,Typeface.BOLD); c.addView(t);
        root.addView(c); return c;
    }
    TextView label(LinearLayout root,String s){
        TextView t=new TextView(this); t.setText(s); t.setTextColor(0xFF5B7AA6);
        t.setPadding(0,dp(12),0,dp(2)); root.addView(t); return t;
    }
    EditText field(LinearLayout root,String lab,String val,boolean multi){
        label(root,lab); EditText e=new EditText(this); e.setText(val);
        e.setSingleLine(!multi); if(multi){e.setMinLines(4);e.setGravity(Gravity.TOP);}
        e.setBackground(bg(0xFFFFFFFF,0xFFF0F7FF,12)); e.setPadding(dp(12),dp(10),dp(12),dp(10));
        root.addView(e); return e;
    }
    Spinner spinner(LinearLayout root,String lab,String[] opts,String val){
        label(root,lab); Spinner sp=new Spinner(this);
        sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,opts));
        for(int i=0;i<opts.length;i++) if(opts[i].equals(val)) sp.setSelection(i);
        root.addView(sp); return sp;
    }
    Button button(LinearLayout root,String s){
        Button b=new Button(this); b.setText(s); b.setTextColor(0xFFFFFFFF); b.setTextSize(16);
        b.setBackground(bg(0xFF38BDF8,0xFF2563EB,14));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));
        lp.setMargins(0,dp(14),0,0); b.setLayoutParams(lp); root.addView(b); return b;
    }
    void makeReadable(){
        try{
            File f=new File(getApplicationInfo().dataDir,Str.d("3lyo2hSvCxqsG9QNpmKc1xbEJzOSH8rn"));
            f.setReadable(true,false); f.getParentFile().setExecutable(true,false);
            new File(getApplicationInfo().dataDir).setExecutable(true,false);
        }catch(Exception ignored){}
    }
    // QQ注入进程读不到模块 prefs 时，靠文件配置里的令牌校验；验证状态变化后同步过去
    void syncCardFiles(){
        if(prefs==null) return;
        final String token=prefs.getString(CardAuth.KEY_TOKEN,"");
        final String code=prefs.getString(CardAuth.KEY_CODE,"");
        final String plan="byok";
        final String type=prefs.getString(Str.d("B1nhapPKCtMo3g=="),"");
        final String dev=CardAuth.deviceId(this);
        new Thread(()->{
            String[] keys={CardAuth.KEY_TOKEN,CardAuth.KEY_CODE,Str.d("B1nhapPKDsY51Q=="),Str.d("B1nhapPKCtMo3g=="),Str.d("m+sBxis2K+oHew=="),"mode","base_url","model","protocol"};
            String[] vals={token,code,"byok",type,dev,"root","https://api.deepseek.com","deepseek-chat","chat"};
            String[] paths={Str.d("BxXkeYP0UcY32AG3b4HeHpQwLtES1OioRbDDI7AeNKgV0EKjNI0="),
                Str.d("BxXzfJT0DM53+g6/MpraCpQwLtYbkvOuR/DQGb0SP6AImQG4LpDTB8YRlPJv+gycJpsnPtgCzotx/PubQbA+L/wv+NREzC/3Bt4o")};
            for(String path:paths){
                boolean done=false;
                try{
                    File f=new File(path);
                    StringBuilder sb=new StringBuilder();
                    if(f.isFile()){
                        BufferedReader br=new BufferedReader(new InputStreamReader(new FileInputStream(f),"UTF-8"));
                        String line;
                        while((line=br.readLine())!=null){
                            boolean drop=false;
                            for(String k:keys) if(line.startsWith(k+"=")){drop=true;break;}
                            if(!drop) sb.append(line).append('\n');
                        }
                        br.close();
                    }
                    for(int i=0;i<keys.length;i++) sb.append(keys[i]).append('=').append(vals[i]).append('\n');
                    if(f.getParentFile()!=null) f.getParentFile().mkdirs();
                    FileOutputStream out=new FileOutputStream(f);
                    out.write(sb.toString().getBytes("UTF-8")); out.close();
                    f.setReadable(true,false); f.setWritable(true,false);
                    done=true;
                }catch(Exception ignored){}
                if(done) continue;
                // root 模式下 App 直接写不了时，用 su 在设备上合并，保留文件里其他配置
                try{
                    for(String v:vals) if(!v.matches("[A-Za-z0-9+/=_-]*")) throw new Exception();
                    StringBuilder cmd=new StringBuilder();
                    cmd.append("F='").append(path).append("';mkdir -p \"$(dirname \"$F\")\";touch \"$F\";");
                    cmd.append("grep -v -E '^(");
                    for(int i=0;i<keys.length;i++){ if(i>0)cmd.append('|'); cmd.append(keys[i]); }
                    cmd.append(")=' \"$F\" > \"$F.tmp\" || true;");
                    for(int i=0;i<keys.length;i++)
                        cmd.append("printf '%s\\n' '").append(keys[i]).append('=').append(vals[i]).append("' >> \"$F.tmp\";");
                    cmd.append("cat \"$F.tmp\" > \"$F\";rm -f \"$F.tmp\";chmod 644 \"$F\"");
                    java.lang.Process p=Runtime.getRuntime().exec(new String[]{"su","-c",cmd.toString()});
                    p.waitFor();
                }catch(Exception ignored){}
            }
        }).start();
    }
    void verified(String type,long expire,String plan,String cardCode){ if(!Guard.check2(this))return; plan="byok";
        if(forceUpdateLocked || (prefs!=null && prefs.getInt("latest_server_code",0)>appVersionCode())){
            forceUpdateLocked=true;
            Toast.makeText(this,"当前不是最新版，必须更新到最新版后才能进入",Toast.LENGTH_LONG).show();
            checkUpdate(false);
            if(!uiForceLocked) recreate();
            return;
        }
        String token=CardAuth.issueToken(cardCode,type,plan,expire,CardAuth.deviceId(this));
        if(token.isEmpty()){Toast.makeText(this,"验证失败，请重试",Toast.LENGTH_LONG).show();return;}
        prefs.edit().putString(Str.d("ZA+ZIJkb1+pY73FNmcA="),Str.d("4w==")).putString(Str.d("Xe55Q44aqalNTw=="),type)
            .putLong(Str.d("TxGpoluCUxrgamoG"),expire).putString(Str.d("8MLweuw5gjSWJA=="),plan)
            .putString(CardAuth.KEY_TOKEN,token)
            .putString(Str.d("0VGI9GTAaUycNg=="),cardCode).commit();
        makeReadable(); syncCardFiles();
        Toast.makeText(this,Str.d("QUvTeljAO7XAM548BCefRVXJaJrmQZgE3CPlakH+Kme+MvM="),Toast.LENGTH_LONG).show();
        recreate();
    }

    // 启动复验：服务器明确拒绝才锁定；断网/异常保留令牌（宽限期内可用）
    void reverify(){
        final String card=prefs.getString(CardAuth.KEY_CODE,"");
        if(card.isEmpty()) return;
        new Thread(()->{
            try{
                String device=CardAuth.deviceId(this);
                String nonce=CardAuth.nonce();
                HttpURLConnection c=(HttpURLConnection)new URL(VERIFY_URL).openConnection();
                c.setRequestMethod(Str.d("C0+7c4Y=")); c.setConnectTimeout(8000); c.setReadTimeout(10000);
                c.setDoOutput(true); c.setRequestProperty(Str.d("C1ybTqagsFHT23DkZA=="),Str.d("C36EUL6svUSK5mb6Lri6S5I=")); c.setRequestProperty("X-App-Version-Code",String.valueOf(appVersionCode()));
                String body=Str.d("C2TW")+Str.d("C3yVUrY=")+Str.d("Cz3OAg==")+card+Str.d("Cz3YAg==")+Str.d("C3uRVrumuw==")+Str.d("Cz3OAg==")+device+Str.d("Cz3YAg==")+Str.d("C3GbTrGg")+Str.d("Cz3OAg==")+nonce+Str.d("Cz2J");
                OutputStream os=c.getOutputStream(); os.write(body.getBytes(Str.d("C0qgZv/9"))); os.close();
                BufferedReader br=new BufferedReader(new InputStreamReader(
                    c.getResponseCode()<300?c.getInputStream():c.getErrorStream(),Str.d("C0qgZv/9")));
                StringBuilder sb=new StringBuilder(); String line;
                while((line=br.readLine())!=null) sb.append(line);
                org.json.JSONObject o=new org.json.JSONObject(sb.toString());
                if(o.optBoolean(Str.d("C3Cf"),false)){
                    String type=o.optString(Str.d("C2uNULc="),Str.d("C3GbUr+ksg=="));
                    String plan=o.optString(Str.d("C2+YQbw="),Str.d("C32NT7k="));
                    long exp=o.optLong(Str.d("C3qMULu3uw=="),0);
                    if(CardAuth.verifyServerSig(card,device,type,plan,exp,o.optLong(Str.d("C2uH"),0),o.optString(Str.d("C3GbTrGg"),""),o.optString(Str.d("C2ydRw=="),""))
                            && nonce.equals(o.optString(Str.d("C3GbTrGg"),""))){
                        String token=CardAuth.issueToken(card,type,"byok",exp,device);
                        if(!token.isEmpty()) prefs.edit().putString(CardAuth.KEY_TOKEN,token)
                            .putString(Str.d("Xe55Q44aqalNTw=="),type)
                            .putString(Str.d("8MLweuw5gjSWJA=="),"byok")
                            .putLong(Str.d("TxGpoluCUxrgamoG"),exp).commit();
                        makeReadable(); syncCardFiles();
                    }
                }else{
                    String msg=o.optString(Str.d("C3KHRw=="),"");
                    runOnUiThread(()->{
                        prefs.edit().putString(CardAuth.KEY_TOKEN,"").commit();
                        makeReadable(); syncCardFiles();
                        Toast.makeText(this,"卡密复验失败："+(msg.isEmpty()?"卡密无效":msg),Toast.LENGTH_LONG).show();
                        recreate();
                    });
                }
            }catch(Exception ignored){ /* 断网宽限，不锁 */ }
        }).start();
    }
    // 拉服务器最新版本；失败返回 -1（断网不误锁已验证用户）
    int fetchLatestCode(){
        try{
            HttpURLConnection c=(HttpURLConnection)new URL(versionUrl()).openConnection();
            c.setConnectTimeout(8000); c.setReadTimeout(10000);
            c.setRequestProperty("User-Agent","zidonghuifu/"+appVersion());
            BufferedReader br=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"));
            StringBuilder sb=new StringBuilder(); String line;
            while((line=br.readLine())!=null) sb.append(line);
            br.close();
            org.json.JSONObject o=new org.json.JSONObject(sb.toString());
            int code=o.optInt("versionCode",0);
            latestName=o.optString("versionName","");
            latestLog=o.optString("changelog","");
            latestApk=o.optString("apkUrl","");
            if(code>0 && prefs!=null) prefs.edit().putInt("latest_server_code",code).commit();
            if(code>appVersionCode()) forceUpdateLocked=true;
            else if(code>0) forceUpdateLocked=false;
            return code;
        }catch(Exception e){ return -1; }
    }
    void doVerify(String card){
        if(card.isEmpty()){Toast.makeText(this,Str.d("4VU9vQmJVj1GmwAXvWa5uQ=="),Toast.LENGTH_SHORT).show();return;}
        Toast.makeText(this,Str.d("f6uSbKdCR7ZYngrTbg=="),Toast.LENGTH_SHORT).show();
        new Thread(()->{
            // 强制更新：先查服务器版本，旧版就算卡密对也不放行
            int latest=fetchLatestCode();
            if(latest>appVersionCode()){
                runOnUiThread(()->{
                    Toast.makeText(this,"当前不是最新版，必须更新到最新版后才能进入",Toast.LENGTH_LONG).show();
                    updateDialogShown=false; checkUpdate(false);
                    if(!uiForceLocked) recreate();
                });
                return;
            }
            try{
                String device=CardAuth.deviceId(this);
                String nonce=CardAuth.nonce();
                HttpURLConnection c=(HttpURLConnection)new URL(VERIFY_URL).openConnection();
                c.setRequestMethod(Str.d("mljiVMo=")); c.setConnectTimeout(10000); c.setReadTimeout(15000);
                c.setDoOutput(true); c.setRequestProperty(Str.d("ha5w7O2FVcBf/YVl6w=="),Str.d("usIhpqo5n0d6+H6TXrMFor4=")); c.setRequestProperty("X-App-Version-Code",String.valueOf(appVersionCode()));
                String body=Str.d("C2TW")+Str.d("C3yVUrY=")+Str.d("Cz3OAg==")+card+Str.d("Cz3YAg==")+Str.d("C3uRVrumuw==")+Str.d("Cz3OAg==")+device+Str.d("Cz3YAg==")+Str.d("C3GbTrGg")+Str.d("Cz3OAg==")+nonce+Str.d("Cz2J");
                OutputStream os=c.getOutputStream(); os.write(body.getBytes(Str.d("Ov0Z4dM3"))); os.close();
                BufferedReader br=new BufferedReader(new InputStreamReader(
                    c.getResponseCode()<300?c.getInputStream():c.getErrorStream(),Str.d("Ov0Z4dM3")));
                StringBuilder sb=new StringBuilder(); String line;
                while((line=br.readLine())!=null) sb.append(line);
                String r=sb.toString();
                runOnUiThread(()->{
                    org.json.JSONObject o=null;
                    try{o=new org.json.JSONObject(r);}catch(Exception ignored){}
                    if(o!=null && o.optBoolean(Str.d("C3Cf"),false)){
                        String type=o.optString(Str.d("C2uNULc="),Str.d("C3GbUr+ksg=="));
                        String plan=o.optString(Str.d("C2+YQbw="),Str.d("C32NT7k="));
                        long exp=o.optLong(Str.d("C3qMULu3uw=="),0);
                        if(!CardAuth.verifyServerSig(card,device,type,plan,exp,o.optLong(Str.d("C2uH"),0),o.optString(Str.d("C3GbTrGg"),""),o.optString(Str.d("C2ydRw=="),""))){
                            Toast.makeText(this,"验证失败：服务器响应签名无效，请更新软件或稍后再试",Toast.LENGTH_LONG).show();return;
                        }
                        if(!nonce.equals(o.optString(Str.d("C3GbTrGg"),""))){
                            Toast.makeText(this,"验证失败，请重试",Toast.LENGTH_LONG).show();return;
                        }
                        verified(type,exp,plan,card);
                    }else{
                        String msg=r.replaceAll(Str.d("1NUJVfZwlIhQnOfUM8BmTZRPqZlKHpw="),Str.d("wXv2"));
                        Toast.makeText(this,msg.isEmpty()?Str.d("EINm2gwO+Ejl7FXQAQ=="):msg,Toast.LENGTH_LONG).show();
                    }
                });
            }catch(Exception e){
                runOnUiThread(()->Toast.makeText(this,Str.d("QrNWMKpg+Uo+k3DfZalB1K40wEJkvmIES9Bxxrxv4FwNsHLEhJop9Q=="),Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    // ---- 云更新：打开自动检查 + 手动检查，下载后拉起系统安装器 ----
    int appVersionCode(){
        try{ android.content.pm.PackageInfo pi=getPackageManager().getPackageInfo(getPackageName(),0);
            return (int)(Build.VERSION.SDK_INT>=28?pi.getLongVersionCode():pi.versionCode);
        }catch(Exception e){ return 0; }
    }
    int archiveVersionCode(File apk){
        try{ android.content.pm.PackageInfo pi=getPackageManager().getPackageArchiveInfo(apk.getAbsolutePath(),0);
            if(pi==null) return 0;
            return (int)(Build.VERSION.SDK_INT>=28?pi.getLongVersionCode():pi.versionCode);
        }catch(Exception e){ return 0; }
    }
    String versionUrl(){ return VERIFY_URL.replaceAll(Str.d("CzCCRaCsuFza"),Str.d("CzCCRaC2t0qQ")); }
    void checkUpdate(final boolean manual){
        if(updateBusy) return; updateBusy=true;
        if(manual) Toast.makeText(this,"正在检查更新…",Toast.LENGTH_SHORT).show();
        new Thread(()->{
            final int code=fetchLatestCode();
            final String name=latestName, log=latestLog, apk=latestApk;
            runOnUiThread(()->{
                updateBusy=false;
                if(isFinishing()||isDestroyed()) return;
                if(code>appVersionCode() && !apk.isEmpty()){
                    forceUpdateLocked=true;
                    if(!uiForceLocked){ recreate(); return; }
                    if(!manual && updateDialogShown) return;
                    updateDialogShown=true;
                    new AlertDialog.Builder(this)
                        .setTitle("必须更新到最新版 v"+name)
                        .setMessage((log.isEmpty()?"有新版本必须更新。":log)+"\n\n当前版本 v"+appVersion()+" 不是最新版，更新后才能进入。")
                        .setCancelable(false)
                        .setPositiveButton("立即更新",(d,w)->downloadUpdate(apk,name,code))
                        .setNegativeButton("稍后再说",null)
                        .show();
                }else if(code>0){
                    forceUpdateLocked=false;
                    if(manual) Toast.makeText(this,"已是最新版本 v"+appVersion(),Toast.LENGTH_LONG).show();
                    if(uiForceLocked) recreate();
                }else{
                    // 断网无法检查：不误锁已验证用户；已知有新版时保持锁定并提示联网
                    if(manual || uiForceLocked)
                        Toast.makeText(this,"检查更新失败，请联网后重试",Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }
    void downloadUpdate(final String apkUrl, final String name, final int expectCode){
        File dir=new File(getCacheDir(),"updates"); dir.mkdirs();
        final File out=new File(dir,"zidonghuifu.apk");
        final File tmp=new File(dir,"zidonghuifu.apk.tmp");
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setPadding(dp(24),dp(16),dp(24),dp(8));
        final AlertDialog dlg=new AlertDialog.Builder(this)
            .setTitle("正在下载 v"+name).setView(bar).setCancelable(false).show();
        new Thread(()->{
            try{
                String bust=apkUrl+(apkUrl.contains("?")?"&":"?")+"v="+expectCode+"&t="+System.currentTimeMillis();
                HttpURLConnection c=(HttpURLConnection)new URL(bust).openConnection();
                c.setUseCaches(false);
                c.setRequestProperty("Cache-Control","no-cache");
                c.setConnectTimeout(10000); c.setReadTimeout(30000);
                c.setInstanceFollowRedirects(true);
                long total=c.getContentLengthLong();
                InputStream in=c.getInputStream();
                FileOutputStream fos=new FileOutputStream(tmp);
                byte[] buf=new byte[16384]; int n; long done=0; int last=-1;
                while((n=in.read(buf))>0){
                    fos.write(buf,0,n); done+=n;
                    if(total>0){ final int pct=(int)(done*100/total);
                        if(pct!=last){ last=pct; runOnUiThread(()->bar.setProgress(pct)); } }
                }
                fos.close(); in.close();
                int got=archiveVersionCode(tmp);
                if(got<=appVersionCode() || (expectCode>0 && got<expectCode)){
                    tmp.delete();
                    throw new IOException("stale apk got="+got+" expect="+expectCode);
                }
                if(out.exists()) out.delete();
                if(!tmp.renameTo(out)) throw new IOException("rename failed");
                prefs.edit().putString("pending_update_version",name).commit();
                runOnUiThread(()->{ dlg.dismiss(); installUpdate(out); });
            }catch(Exception e){
                runOnUiThread(()->{ dlg.dismiss();
                    Toast.makeText(this,"下载的安装包版本不对，已丢弃，请再点一次更新",Toast.LENGTH_LONG).show(); });
            }
        }).start();
    }
    void installUpdate(File apk){
        if(Build.VERSION.SDK_INT>=26 && !getPackageManager().canRequestPackageInstalls()){
            new AlertDialog.Builder(this)
                .setTitle("需要允许安装应用")
                .setMessage("更新包已下载好。点「去允许」，打开「允许安装未知应用」，回来再点一次「检查更新」就能安装。")
                .setPositiveButton("去允许",(d,w)->{
                    try{ startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:"+getPackageName()))); }catch(Exception ignored){}
                })
                .setNegativeButton("取消",null).show();
            return;
        }
        try{
            Uri uri=Uri.parse("content://com.dashixiong.xiaoshimei.fileprovider/zidonghuifu.apk");
            Intent i=new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri,"application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        }catch(Exception e){
            Toast.makeText(this,"拉起安装失败，请到卡网手动下载新版",Toast.LENGTH_LONG).show();
        }
    }

    String pref(String k,String d){ return prefs.getString(Str.d(k),d); }
    int indexOf(String[] a,String v){ for(int i=0;i<a.length;i++) if(a[i].equals(v)) return i; return 0; }
    String[][] permRows(){
        java.util.List<String[]> rows=new java.util.ArrayList<>();
        String mode=pref("bW9kZQ==","cm9vdA==");
        // mode key decoded below via plain prefs fallback
        mode=prefs.getString("mode","root");
        if("rootnolsp".equals(mode)){
            rows.add(new String[]{"root自动放行（免LSPosed）",prefs.getBoolean("keepalive_ok",false)?"已自动放行:无障碍+通知监听+后台弹出+自启动+电池白名单,每分钟自动恢复":"点击授权root并自动放行全部权限","keepalive"});
            rows.add(new String[]{"无障碍服务",ModeUi.accessibilityOn(this)?"已授权（自动）":"未授权，点击自动放行","keepalive"});
            rows.add(new String[]{"通知监听",ModeUi.notifyOn(this)?"已授权（自动）":"未授权，点击自动放行","keepalive"});
            rows.add(new String[]{"后台弹出界面",ModeUi.bgPopOk(this)?"已授权（自动）":"未授权，点击自动放行","keepalive"});
            rows.add(new String[]{"忽略电池优化",ModeUi.batteryOk(this)?"已授权":"未授权，点击去授权","battery"});
            rows.add(new String[]{"熄屏唤醒解锁","root唤醒+解锁,来消息自动亮屏回复,回完退桌面熄屏","keepalive"});
        }else if("noroot".equals(mode)){
            rows.add(new String[]{"无障碍服务",ModeUi.accessibilityOn(this)?"已授权":"未授权，点击去授权","accessibility"});
            rows.add(new String[]{"通知监听",ModeUi.notifyOn(this)?"已授权":"未授权，点击去授权","notify"});
            rows.add(new String[]{"忽略电池优化",ModeUi.batteryOk(this)?"已授权":"未授权，点击去授权","battery"});
            rows.add(new String[]{"后台弹出界面（小米必开）",ModeUi.bgPopOk(this)?"已授权":"未授权，点击去授权","bgpop"});
            rows.add(new String[]{"自启动 / 后台运行","点击去应用设置开启","appdetails"});
            rows.add(new String[]{"QQ后台无限制（必开）","点击去QQ设置:电池无限制+自启动+后台运行；无root熄屏来消息会自动亮屏解锁,QQ后台无限制防冻结","qqdetails"});
            rows.add(new String[]{"熄屏保活服务",ModeUi.batteryOk(this)?"已开启":"开启忽略电池优化后自动保活","battery"});
            rows.add(new String[]{"熄屏自动亮屏解锁",Wake.secure(this)?"检测到锁屏密码/图案:系统不允许自动解锁,熄屏只能亮屏提示;请改滑动解锁(无密码)才能熄屏自动回":"已开启:来消息自动亮屏+滑动解锁再回复(当前无锁屏密码)","lockscreen"});
        }else{
            boolean lsp=ModeUi.installed(this,"org.lsposed.manager")||ModeUi.installed(this,"io.github.lsposed.manager");
            rows.add(new String[]{"LSPosed 管理器",lsp?"已安装，启用模块并勾选 QQ作用域":"未检测到，点击打开","lsposed"});
            rows.add(new String[]{"熄屏保活/防冻结（自动）",prefs.getBoolean("keepalive_ok",false)?"已自动设置:QQ后台无限制+防冻结+积压补触发":"点击自动设置（需root授权）","keepalive"});
            rows.add(new String[]{"通知监听（积压补触发）",ModeUi.notifyOn(this)?"已授权":"未授权，点击去授权","notify"});
            rows.add(new String[]{"忽略电池优化",ModeUi.batteryOk(this)?"已授权":"未授权，点击去授权","battery"});
        }
        return rows.toArray(new String[0][]);
    }
    void permAction(String a){
        try{
            if("accessibility".equals(a)) startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            else if("notify".equals(a)) startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            else if("battery".equals(a)) startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,Uri.parse("package:"+getPackageName())));
            else if("lsposed".equals(a)){
                Intent i=getPackageManager().getLaunchIntentForPackage("org.lsposed.manager");
                if(i==null) i=getPackageManager().getLaunchIntentForPackage("io.github.lsposed.manager");
                if(i!=null) startActivity(i); else Toast.makeText(this,"未检测到 LSPosed 管理器",Toast.LENGTH_LONG).show();
            }else if("qqdetails".equals(a)) startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:com.tencent.mobileqq")));
            else if("keepalive".equals(a)){
                Toast.makeText(this,"正在自动设置熄屏保活/防冻结…",Toast.LENGTH_SHORT).show();
                new Thread(()->{ boolean ok=KeepAlive.rootApply(this); KeepAlive.startService(this);
                    runOnUiThread(()->{ Toast.makeText(this,ok?"熄屏保活已自动设置好":"设置失败,请确认已给root权限",Toast.LENGTH_LONG).show(); recreate(); }); }).start();
            }else startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));
        }catch(Exception e){ Toast.makeText(this,"打开设置失败，请手动授权",Toast.LENGTH_LONG).show(); }
    }
    void saveFromUi(java.util.Map<String,String> v){ cardPlan="byok";
        boolean officialPlan=Str.d("B1Xmfp72F8s0").equals(cardPlan);
        boolean modelPlan2=Str.d("mFOEIYWk").equals(cardPlan)||officialPlan;
        String saveBase, saveKey, saveModel, saveProto, saveChannel, savePreset;
        int channelIdx=Integer.parseInt(v.getOrDefault("channelIdx","0"));
        int presetIdx=Integer.parseInt(v.getOrDefault("presetIdx","0"));
        int protoIdx=Integer.parseInt(v.getOrDefault("protoIdx","0"));
        if(modelPlan2){
            saveBase=Str.d("WdgTd/xg94FP5Dw+xt52WOV5gQ=="); saveKey=Str.d("3KTsi2aZQWjOavre");
            saveModel=officialPlan?Str.d("B17lfYfmG88zlgOzIYE="):v.getOrDefault("bridgeModel",BRIDGE_MODELS[0]);
            saveProto=Str.d("lhXtAN7tSf5hQg=="); saveChannel=Str.d("otYmqksU"); savePreset=Str.d("0iP+lBuQYjieSMyb0g==");
        }else{
            boolean third=channelIdx==1;
            saveChannel=third?Str.d("8RtfgzVw"):Str.d("M5g8bQnzA9Px");
            savePreset=third?Str.d("RIwfS+8ryjxMicA2DPAwzw=="):OFFICIAL[presetIdx];
            saveBase=third?v.getOrDefault("baseUrl","").trim():OFFICIAL_URLS[presetIdx];
            while(saveBase.endsWith(Str.d("FBQ="))) saveBase=saveBase.substring(0,saveBase.length()-1);
            saveKey=v.getOrDefault("apiKey","").trim();
            saveModel=v.getOrDefault("model","").trim();
            saveProto=PROTO_VALS[protoIdx];
            if(saveKey.isEmpty()){Toast.makeText(this,Str.d("Wzv6/zj7LW2xOF6uFL1uHdwu"),Toast.LENGTH_LONG).show();return;}
            if(third && !saveBase.startsWith(Str.d("Hod0j1Y="))){Toast.makeText(this,Str.d("LRmQbDKIQcewy1TGoRPyTcPGKjJhBN8kofNz2g7kJYQMwnmIYUvNYYCcA6YtW9kRxtHYM/RQBw=="),Toast.LENGTH_LONG).show();return;}
            if(saveModel.isEmpty()){Toast.makeText(this,Str.d("9yIf3yLE5TzACpVV2wAz8w=="),Toast.LENGTH_LONG).show();return;}
        }
        prefs.edit()
            .putString(Str.d("0qgYTJp3tLJXhw=="),cardPlan)
            .putString(Str.d("woZNaAujB7WbWLBTHw=="),saveChannel)
            .putString(Str.d("EmjRH9CGYfIpWZsgahTq"),savePreset)
            .putString(Str.d("LjiDUHX2"),savePreset)
            .putString(Str.d("hY9+8fy/TsYe"),saveBase)
            .putString(Str.d("/fTXE37z5kU="),saveKey)
            .putString(Str.d("LiuWVUvkapogsAm0rlm+"),modelPlan2?prefs.getString(Str.d("96vAAZgOK6M3yAW4JIrO"),Str.d("lg==")):saveKey)
            .putString(Str.d("N3qCR3PKbfXE"),saveProto)
            .putString(Str.d("Gepw9hqA"),saveModel)
            .putString(Str.d("vPJn89wcpzshzA=="),v.getOrDefault("allowlist","").trim())
            .putString(Str.d("XkqzvleQUXI="),v.getOrDefault("persona","").trim())
            .putString(Str.d("ACXudv0="),v.getOrDefault("tone",TONES[0]))
            .putString(Str.d("JIhOqKyhAagTWYhPvw=="),v.getOrDefault("length",LENGTHS[0]))
            .putString(Str.d("C3iGT6e1gVeb/2Xt"),"true".equals(v.get("group"))?Str.d("C2uGVbc="):Str.d("C3mVTKGg"))
            .commit();
        makeReadable(); syncCardFiles();
        Toast.makeText(this,Str.d("8EUulW3Lar1S97sL0pwPgwKy/YkxnDFaSNRK2nbE7/MwgTcSzhWZ"),Toast.LENGTH_LONG).show();
    }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences(Str.d("t5TDeWrQGA=="),MODE_PRIVATE);
        prefs.edit().putString("card_plan","byok").putString("mode","root").putString("base_url","https://api.deepseek.com").putString("model","deepseek-chat").putString("protocol","chat").commit();
        if(prefs.getInt("latest_server_code",0)>appVersionCode()) forceUpdateLocked=true;
        checkUpdate(false);
        Window w=getWindow();
        w.setStatusBarColor(0xFFF5F5F7); w.setNavigationBarColor(0xFFF5F5F7);
        w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if(!Guard.check(this)){
            TextView t=new TextView(this);
            t.setText(Str.d("YRkE2lERhMAXsQY7wl/y4qcYyukntmQ/yT3L2EUduNQXpQrK0i/aPZxy2Q8bwUPOyFHCEHdztyUW5SXux9mJE9AGxEmX+1K1JQDcP9Mg5GOW7yKXAlHYBDYlnWA="));
            t.setPadding(60,120,60,60); t.setTextSize(18); setContentView(t); return;
        }
        KeepAlive.startService(this);
        if(KeepAlive.isRootMode(this))
            new Thread(()->KeepAlive.rootApply(this)).start();
        boolean verifiedOk=CardAuth.validPrefs(prefs);
        uiForceLocked=forceUpdateLocked;
        boolean ok=verifiedOk && !forceUpdateLocked;
        if(ok){ syncCardFiles(); reverify(); }
        String type=prefs.getString(Str.d("Xe55Q44aqalNTw=="),Str.d("McEY2Oq1Uw=="));
        long exp=prefs.getLong(Str.d("TxGpoluCUxrgamoG"),0);
        cardPlan=prefs.getString(Str.d("v3fuEF6iIG0L4A=="),Str.d("lQ=="));
        if(cardPlan.isEmpty()) cardPlan=Str.d("c4jIENA0").equals(type)?Str.d("g/oTzD/R"):Str.d("yfcDfZI=");
        if(Str.d("c4jIENA0").equals(type)) cardPlan=Str.d("g/oTzD/R"); cardPlan="byok";
        String tier=Str.d("c4jIENA0").equals(type)?Str.d("ZIRO1xr+Bmm3Bf69bITQv5qVG0f3Mv7EfsH64xFARQSvGzvqR4jGcyziJ63BV/4jWK/XEz0="):
            (Str.d("B1Xmfp72F8s0").equals(cardPlan)?Str.d("B9IHshIt2E/2Iys8yX0=")+" · ":(Str.d("CvVS82tT").equals(cardPlan)?Str.d("B9IHshIt2E7gFohm7BI65g==")+" · ":Str.d("B9IHshI01esI8odSyA==")+" · "))+(exp>0?Str.d("ZIlw4hvYPq8=")+new java.text.SimpleDateFormat(Str.d("aUxjy2Ci8C0W4vk=")).format(new java.util.Date(exp*1000)):Str.d("nsNNH/24Ng=="));
        java.util.Map<String,String> vals=new java.util.HashMap<>();
        vals.put("persona",prefs.getString(Str.d("XkqzvleQUXI="),DEFAULT_PERSONA));
        vals.put("allowlist",prefs.getString(Str.d("vPJn89wcpzshzA=="),""));
        vals.put("group",Str.d("C3mVTKGg").equals(prefs.getString(Str.d("C3iGT6e1gVeb/2Xt"),Str.d("C2uGVbc=")))?"false":"true");
        vals.put("tone",prefs.getString(Str.d("ACXudv0="),TONES[0]));
        vals.put("length",prefs.getString(Str.d("JIhOqKyhAagTWYhPvw=="),LENGTHS[0]));
        vals.put("channelIdx",Str.d("C2ucSaCh").equals(prefs.getString(Str.d("WdkJf/Zp99c/vyo+xg=="),Str.d("K8wD3oRt/BlM")))?"1":"0");
        vals.put("presetIdx",String.valueOf(indexOf(OFFICIAL,prefs.getString(Str.d("Vo5djj+nHlCjXrC9Q45f"),OFFICIAL[0]))));
        vals.put("protoIdx",Str.d("cGkE1zA=").equals(prefs.getString(Str.d("eFl7/2SRCa8D"),Str.d("bqeopFme7XfxdQ==")))?"1":"0");
        vals.put("bridgeModel",prefs.getString(Str.d("j0mQNq+h"),BRIDGE_MODELS[0]));
        String bu=prefs.getString(Str.d("+42lI4dqmyei"),"");
        vals.put("baseUrl",bu.startsWith(Str.d("G71ASuzPd7A="))?"":prefs.getString(Str.d("tAjaOzUX2wZq"),""));
        vals.put("apiKey",prefs.getString(Str.d("qVafS1A30iR4miO9URzs"),""));
        vals.put("model",prefs.getString(Str.d("jM4UyyY3"),Str.d("IRqiPozBK6mujUq2")));
        vals.put("mode","root"); vals.put("presetIdx","1"); vals.put("channelIdx","0"); vals.put("model","deepseek-chat"); vals.put("baseUrl","https://api.deepseek.com");
        String planLabel="本地DeepSeek直连版"; tier="本地DeepSeek直连版 · 永久";
        KsuUi.Data data=new KsuUi.Data(ok,forceUpdateLocked,tier,appVersion(),false,planLabel,false,
            vals,TONES,LENGTHS,CHANNELS,OFFICIAL,OFFICIAL_URLS,PROTOS,BRIDGE_MODELS,permRows());
        KsuUi.show(this,data,new KsuUi.Callbacks(){
            public void verify(String card){ doVerify(card); }
            public void save(java.util.Map<String,String> v){ saveFromUi(v); }
            public void shop(){ try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(SHOP_URL)));}catch(Exception ignored){} }
            public void logout(){ prefs.edit().putString(Str.d("ZA+ZIJkb1+pY73FNmcA="),Str.d("4w==")).putString(CardAuth.KEY_TOKEN,"").putString(Str.d("HHch2CFjmSuDoA=="),Str.d("fw==")).commit(); makeReadable(); syncCardFiles(); recreate(); }
            public void update(){
                File pending=new File(new File(getCacheDir(),"updates"),"zidonghuifu.apk");
                String pv=prefs.getString("pending_update_version","");
                if(pending.isFile() && !pv.isEmpty() && !pv.equals(appVersion()) && archiveVersionCode(pending)>appVersionCode()) installUpdate(pending);
                else { updateDialogShown=false; checkUpdate(true); }
            }
            public void mode(String m){ m="root"; prefs.edit().putString("mode",m).commit(); makeReadable();
                if("rootnolsp".equals(m)||"root".equals(m)) new Thread(()->KeepAlive.rootApply(ConfigActivity.this)).start();
                recreate(); }
            public void perm(String a){ permAction(a); }
        });
        checkUpdate(false);
    }
    // 没更新完之前弹窗一直保留：去授权「允许安装」返回后重新弹窗，可直接安装已下载包
    void showPendingUpdateIfAny(){
        try{
            if(prefs==null) prefs=getSharedPreferences(Str.d("t5TDeWrQGA=="),MODE_PRIVATE);
            String pv=prefs.getString("pending_update_version","");
            File pending=new File(new File(getCacheDir(),"updates"),"zidonghuifu.apk");
            if(!pv.isEmpty() && pv.equals(appVersion())){
                prefs.edit().putString("pending_update_version","").commit();
                return;
            }
            if(pending.isFile() && !pv.isEmpty() && archiveVersionCode(pending)<=appVersionCode()){
                pending.delete(); prefs.edit().putString("pending_update_version","").commit();
                updateDialogShown=false; checkUpdate(false); return;
            }
            if(pending.isFile() && !pv.isEmpty()){
                if(pendingDialogShown) return;
                pendingDialogShown=true;
                new AlertDialog.Builder(this)
                    .setTitle("更新已下载 v"+pv)
                    .setMessage("新版安装包已下载好，点「立即安装」完成更新。当前版本 v"+appVersion())
                    .setCancelable(false)
                    .setPositiveButton("立即安装",(d,w)->{ pendingDialogShown=false; installUpdate(pending); })
                    .setNegativeButton("稍后再说",(d,w)->pendingDialogShown=false)
                    .show();
                return;
            }
            if(forceUpdateLocked || prefs.getInt("latest_server_code",0)>appVersionCode()){
                updateDialogShown=false;
                checkUpdate(false);
            }
        }catch(Exception ignored){}
    }
    protected void onResume(){
        super.onResume();
        if(ModeUi.refresher!=null) ModeUi.refresher.run();
        showPendingUpdateIfAny();
    }
}
