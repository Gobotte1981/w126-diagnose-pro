package de.sobotec.w126diagnose;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.graphics.Color;
public class MainActivity extends Activity {
 private WebView web;
 private ValueCallback<Uri[]> chooser;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  web=new WebView(this); web.setBackgroundColor(Color.rgb(16,24,32)); setContentView(web);
  WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(true); s.setSupportZoom(true); s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false);
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest q){
    Uri u=q.getUrl(); if(!"https".equals(u.getScheme())||!"appassets.androidplatform.net".equals(u.getHost())) return null;
    String p=u.getPath(); if(p==null||!p.startsWith("/assets/"))return null;
    String name=p.substring(8); if(name.contains("/")||name.contains(".."))return null;
    try {String mime=name.endsWith(".html")?"text/html":name.endsWith(".json")?"application/json":name.endsWith(".svg")?"image/svg+xml":"application/javascript";return new WebResourceResponse(mime,"UTF-8",getAssets().open(name));}catch(Exception e){return null;}
   }
   @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest q){Uri u=q.getUrl();if("appassets.androidplatform.net".equals(u.getHost()))return false;if("https".equals(u.getScheme())||"http".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){} }return true;}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;try{startActivityForResult(p.createIntent(),91);return true;}catch(Exception e){chooser.onReceiveValue(null);chooser=null;return true;}}
  });
  web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==91&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));chooser=null;}}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
