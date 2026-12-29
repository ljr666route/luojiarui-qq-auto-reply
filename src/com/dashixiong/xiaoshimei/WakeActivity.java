package com.dashixiong.xiaoshimei;
import android.app.*;
import android.os.*;
import android.view.WindowManager;
// 透明唤醒页：点亮屏幕并请求解除滑动锁屏(有密码时系统只会弹输密码页，不绕过)。
// 作者：大师兄罗嘉瑞和可爱的小师妹
public class WakeActivity extends Activity {
    protected void onCreate(Bundle s){
        super.onCreate(s);
        try{
            if(Build.VERSION.SDK_INT>=27){ setShowWhenLocked(true); setTurnScreenOn(true); }
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                |WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                |WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                |WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
            KeyguardManager km=(KeyguardManager)getSystemService(KEYGUARD_SERVICE);
            if(km!=null && Build.VERSION.SDK_INT>=26 && !km.isDeviceSecure()){
                km.requestDismissKeyguard(this,new KeyguardManager.KeyguardDismissCallback(){
                    public void onDismissSucceeded(){ finish(); }
                    public void onDismissError(){}
                    public void onDismissCancelled(){}
                });
            }
        }catch(Throwable ignored){}
        new Handler(Looper.getMainLooper()).postDelayed(()->{ try{ finish(); }catch(Throwable ignored){} },2000);
    }
}
