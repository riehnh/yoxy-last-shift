package ru.yoxy.lastshift;
import android.app.Activity;import android.os.Bundle;import android.graphics.Color;import android.view.View;import android.webkit.*;import android.widget.*;
import java.io.*;

/** Offline game. The only JavaScript bridge provides bounded haptic feedback. */
public final class GameActivity extends Activity {
 static final String URL=GameAssetPolicy.URL;
 WebView game;
 public final class Feedback {
  long lastPulse;
  @JavascriptInterface public synchronized void pulse(int type){
   long now=android.os.SystemClock.elapsedRealtime();if(type<0||type>2||now-lastPulse<45)return;lastPulse=now;
   if(game!=null)game.post(()->{if(game==null||isFinishing())return;try{
    if(android.provider.Settings.System.getInt(getContentResolver(),android.provider.Settings.System.HAPTIC_FEEDBACK_ENABLED,1)==0)return;
    android.os.Vibrator vibrator=(android.os.Vibrator)getSystemService(VIBRATOR_SERVICE);if(vibrator==null||!vibrator.hasVibrator())return;
    if(type==2)vibrator.vibrate(android.os.VibrationEffect.createWaveform(new long[]{0,12,35,22},-1));
    else vibrator.vibrate(android.os.VibrationEffect.createOneShot(type==1?18:8,android.os.VibrationEffect.DEFAULT_AMPLITUDE));
   }catch(Exception ignored){}});
  }
 }
 android.graphics.drawable.GradientDrawable buttonBackground(){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(0xff3e4532);d.setCornerRadius(dp(6));return d;}
 Button toolbarButton(String title,Runnable action){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(14);b.setOnClickListener(v->action.run());return b;}
 int dp(int value){return (int)(value*getResources().getDisplayMetrics().density);}
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().getDecorView().setSystemUiVisibility(0);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff24231c);root.setPadding(dp(12),dp(12),dp(12),dp(12));root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(dp(12),dp(8)+i.getSystemWindowInsetTop(),dp(12),dp(8)+i.getSystemWindowInsetBottom());return i;});LinearLayout toolbar=new LinearLayout(this);Button home=toolbarButton("Закрыть",()->finish());toolbar.addView(home,new LinearLayout.LayoutParams(0,dp(48),1));Button menu=toolbarButton("Меню игры",()->{if(game!=null)game.evaluateJavascript("showCampaignMenu()",null);});menu.setText("Меню игры");LinearLayout.LayoutParams ml=new LinearLayout.LayoutParams(0,dp(48),1);ml.leftMargin=dp(8);toolbar.addView(menu,ml);for(Button b:new Button[]{home,menu}){b.setBackgroundTintList(null);b.setBackground(buttonBackground());b.setTextColor(0xffded5b6);}root.addView(toolbar);game=new WebView(this);game.setBackgroundColor(0xff24231c);game.setOverScrollMode(View.OVER_SCROLL_NEVER);game.setContentDescription("Игра «Открыватель банок»");WebSettings settings=game.getSettings();settings.setJavaScriptEnabled(true);game.addJavascriptInterface(new Feedback(),"GameFeedback");settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setSupportMultipleWindows(false);settings.setJavaScriptCanOpenWindowsAutomatically(false);settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);settings.setMediaPlaybackRequiresUserGesture(true);settings.setBlockNetworkLoads(true);game.setWebViewClient(new WebViewClient(){
  @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return !URL.equals(request.getUrl().toString());}
  @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){return response(request.getUrl().toString());}
 });root.addView(game,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);game.getSettings().setBlockNetworkLoads(false);game.loadUrl(URL);}
 WebResourceResponse response(String url){String path=GameAssetPolicy.path(url);try{if(path!=null){WebResourceResponse local=new WebResourceResponse("text/html","UTF-8",getAssets().open(path));java.util.Map<String,String> headers=new java.util.HashMap<>();headers.put("Cache-Control","no-store");headers.put("Content-Security-Policy","default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; connect-src 'none'; media-src blob: data:");local.setResponseHeaders(headers);return local;}}catch(IOException ignored){}WebResourceResponse denied=new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));denied.setStatusCodeAndReasonPhrase(403,"Offline game only");return denied;}
 @Override protected void onPause(){if(game!=null){game.evaluateJavascript("try { save(); if (typeof setGameActive === 'function') setGameActive(false); } catch(e) {}",null);game.onPause();}super.onPause();}
 @Override protected void onResume(){super.onResume();if(game!=null){game.onResume();game.evaluateJavascript("try { if (typeof setGameActive === 'function') setGameActive(true); } catch(e) {}",null);}}
 @Override protected void onDestroy(){if(game!=null){((android.view.ViewGroup)game.getParent()).removeView(game);game.destroy();game=null;}super.onDestroy();}
}
