package com.jkim.breathmeditation;
import android.app.Activity;import android.content.Intent;import android.graphics.*;import android.net.Uri;import android.os.*;import android.util.DisplayMetrics;import android.view.*;import android.webkit.*;import android.widget.FrameLayout;import android.window.*;import com.google.android.gms.ads.*;import com.google.android.gms.ads.AdRequest;import com.google.android.gms.ads.AdView;import com.google.android.gms.ads.AdSize;import java.io.*;
public class MainActivity extends Activity {
  private WebView web;private FrameLayout root;private static final String HOST="app.breath.local";
  @Override protected void onCreate(Bundle b){super.onCreate(b);
    root=new FrameLayout(this);root.setBackgroundColor(Color.parseColor("#d5e3cf"));setContentView(root);setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
    if(Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,w)->{
      Insets i=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(i.left,i.top,i.right,i.bottom);return WindowInsets.CONSUMED;});
    if(Build.VERSION.SDK_INT>=33)Back.add(this);
    make();bar("#d5e3cf");initAds();}
  private static class Back{static void add(final MainActivity a){a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,()->a.back());}}
  private void make(){
    web=new WebView(this);web.setBackgroundColor(Color.TRANSPARENT);web.setOverScrollMode(View.OVER_SCROLL_NEVER);web.setVerticalScrollBarEnabled(false);
    WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);s.setTextZoom(100);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setSupportZoom(false);
    web.setWebViewClient(new Client(this));web.addJavascriptInterface(new Bridge(this),"Native");
    root.addView(web,new FrameLayout.LayoutParams(-1,-1));web.loadUrl("https://"+HOST+"/index.html");}
  private void keep(boolean on){if(on)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
  private void light(int v){WindowManager.LayoutParams p=getWindow().getAttributes();p.screenBrightness=v<0?WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE:Math.max(.005f,Math.min(1f,v*v/10000f));getWindow().setAttributes(p);}
  private int now(){try{return Math.max(3,Math.min(100,Math.round(100*(float)Math.sqrt(android.provider.Settings.System.getInt(getContentResolver(),android.provider.Settings.System.SCREEN_BRIGHTNESS)/255f))));}catch(Exception e){return 70;}}
  private void bar(String h){int c;try{c=Color.parseColor(h);}catch(Exception e){return;}root.setBackgroundColor(c);boolean day=Color.green(c)>128;Window w=getWindow();
    if(Build.VERSION.SDK_INT<35){w.setStatusBarColor(c);if(Build.VERSION.SDK_INT>=26)w.setNavigationBarColor(c);}
    if(Build.VERSION.SDK_INT>=30){WindowInsetsController k=w.getInsetsController();int m=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;if(k!=null)k.setSystemBarsAppearance(day?m:0,m);}
    else{int f=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|(Build.VERSION.SDK_INT>=26?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);w.getDecorView().setSystemUiVisibility(day?f:0);}}
  private void back(){web.evaluateJavascript("window.appBack?appBack():false",v->{if(!"true".equals(v))moveTaskToBack(true);});}
  @Override public void onBackPressed(){back();}
  private AdView adView;
  private void initAds(){
    MobileAds.initialize(this,s->{});
    adView=new AdView(this);adView.setAdUnitId("ca-app-pub-8218455242926974/1691263560");
    DisplayMetrics dm=getResources().getDisplayMetrics();int w=(int)(dm.widthPixels/dm.density);
    adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this,w));
    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
    root.addView(adView,lp);adView.loadAd(new AdRequest.Builder().build());}
  @Override protected void onStop(){web.evaluateJavascript("window.appPause&&appPause()",null);super.onStop();}
  @Override protected void onDestroy(){if(adView!=null)adView.destroy();root.removeAllViews();web.destroy();super.onDestroy();}
  private static class Client extends WebViewClient{final MainActivity a;Client(MainActivity a){this.a=a;}
    @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(!HOST.equals(u.getHost()))return null;
      if("/index.html".equals(u.getPath()))try{return new WebResourceResponse("text/html","utf-8",a.getAssets().open("index.html"));}catch(IOException e){}
      return new WebResourceResponse("text/plain","utf-8",404,"Not Found",null,new ByteArrayInputStream(new byte[0]));}
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(HOST.equals(r.getUrl().getHost()))return false;
      if("https".equals(r.getUrl().getScheme()))try{a.startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;}
    @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){a.root.removeAllViews();v.destroy();a.keep(false);a.light(-1);a.make();return true;}}
  private static class Bridge{final MainActivity a;Bridge(MainActivity a){this.a=a;}
    @JavascriptInterface public void keepOn(boolean on){a.runOnUiThread(()->a.keep(on));}
    @JavascriptInterface public void bright(int v){a.runOnUiThread(()->a.light(v));}
    @JavascriptInterface public int getBright(){return a.now();}
    @JavascriptInterface public void bar(String c){a.runOnUiThread(()->a.bar(c));}}
}
