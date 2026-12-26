package com.jkim.breathmeditation;
import android.app.Activity;import android.content.Intent;import android.graphics.*;import android.net.Uri;import android.os.*;import android.view.*;import android.webkit.*;import android.widget.FrameLayout;import android.window.*;import java.io.*;import com.google.android.gms.ads.AdRequest;import com.google.android.gms.ads.AdSize;import com.google.android.gms.ads.AdView;import com.google.android.gms.ads.MobileAds;
public class MainActivity extends Activity {
  private WebView web;private AdView ad;private int adH;private FrameLayout root;private static final String HOST="app.breath.local";
  @Override protected void onCreate(Bundle b){super.onCreate(b);
    root=new FrameLayout(this);root.setBackgroundColor(Color.parseColor("#d5e3cf"));setContentView(root);setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
    if(Build.VERSION.SDK_INT>=30)root.setOnApplyWindowInsetsListener((v,w)->{
      Insets i=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(i.left,i.top,i.right,i.bottom);return WindowInsets.CONSUMED;});
    if(Build.VERSION.SDK_INT>=33)Back.add(this);
    make();ads();bar("#d5e3cf");}
  private void ads(){
    MobileAds.initialize(this,s->{});
    android.util.DisplayMetrics d=getResources().getDisplayMetrics();AdSize size=AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this,(int)(d.widthPixels/d.density));
    ad=new AdView(this);ad.setAdUnitId("ca-app-pub-8218455242926974/1691263560");ad.setAdSize(size);
    adH=size.getHeightInPixels(this);((FrameLayout.LayoutParams)web.getLayoutParams()).bottomMargin=adH;web.requestLayout();
    root.addView(ad,new FrameLayout.LayoutParams(-1,adH,Gravity.BOTTOM));ad.loadAd(new AdRequest.Builder().build());}
  private static class Back{static void add(final MainActivity a){a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,()->a.back());}}
  private void make(){
    web=new WebView(this);web.setBackgroundColor(Color.TRANSPARENT);web.setOverScrollMode(View.OVER_SCROLL_NEVER);web.setVerticalScrollBarEnabled(false);
    WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);s.setTextZoom(100);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setSupportZoom(false);
    web.setWebViewClient(new Client(this));web.addJavascriptInterface(new Bridge(this),"Native");
    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-1);lp.bottomMargin=adH;root.addView(web,0,lp);web.loadUrl("https://"+HOST+"/index.html");}
  private void keep(boolean on){if(on)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
  private void light(int v){WindowManager.LayoutParams p=getWindow().getAttributes();p.screenBrightness=v<0?WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE:Math.max(.005f,Math.min(1f,v*v/10000f));getWindow().setAttributes(p);}
  private int now(){try{return Math.max(3,Math.min(100,Math.round(100*(float)Math.sqrt(android.provider.Settings.System.getInt(getContentResolver(),android.provider.Settings.System.SCREEN_BRIGHTNESS)/255f))));}catch(Exception e){return 70;}}
  private void bar(String h){int c;try{c=Color.parseColor(h);}catch(Exception e){return;}root.setBackgroundColor(c);boolean day=Color.green(c)>128;Window w=getWindow();
    if(Build.VERSION.SDK_INT<35){w.setStatusBarColor(c);if(Build.VERSION.SDK_INT>=26)w.setNavigationBarColor(c);}
    if(Build.VERSION.SDK_INT>=30){WindowInsetsController k=w.getInsetsController();int m=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;if(k!=null)k.setSystemBarsAppearance(day?m:0,m);}
    else{int f=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|(Build.VERSION.SDK_INT>=26?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);w.getDecorView().setSystemUiVisibility(day?f:0);}}
  private void back(){web.evaluateJavascript("window.appBack?appBack():false",v->{if(!"true".equals(v))moveTaskToBack(true);});}
  @Override public void onBackPressed(){back();}
  @Override protected void onStop(){web.evaluateJavascript("window.appPause&&appPause()",null);super.onStop();}
  @Override protected void onDestroy(){if(ad!=null)ad.destroy();root.removeAllViews();web.destroy();super.onDestroy();}
  private static class Client extends WebViewClient{final MainActivity a;Client(MainActivity a){this.a=a;}
    @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(!HOST.equals(u.getHost()))return null;
      if("/index.html".equals(u.getPath()))try{return new WebResourceResponse("text/html","utf-8",a.getAssets().open("index.html"));}catch(IOException e){}
      return new WebResourceResponse("text/plain","utf-8",404,"Not Found",null,new ByteArrayInputStream(new byte[0]));}
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(HOST.equals(r.getUrl().getHost()))return false;
      if("https".equals(r.getUrl().getScheme()))try{a.startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;}
    @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){a.root.removeView(v);v.destroy();a.keep(false);a.light(-1);a.make();return true;}}
  private static class Bridge{final MainActivity a;Bridge(MainActivity a){this.a=a;}
    @JavascriptInterface public void keepOn(boolean on){a.runOnUiThread(()->a.keep(on));}
    @JavascriptInterface public void bright(int v){a.runOnUiThread(()->a.light(v));}
    @JavascriptInterface public int getBright(){return a.now();}
    @JavascriptInterface public void bar(String c){a.runOnUiThread(()->a.bar(c));}}
}
