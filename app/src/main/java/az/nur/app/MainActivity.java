package az.nur.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
  private WebView web;
  private ValueCallback<Uri[]> pickCb;
  private static final int REQ_PICK = 1001;
  private static final int INK = Color.parseColor("#04140F");

  @SuppressLint({"SetJavaScriptEnabled","AddJavascriptInterface"})
  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    getWindow().setStatusBarColor(INK);
    getWindow().setNavigationBarColor(INK);
    FrameLayout root = new FrameLayout(this);
    root.setBackgroundColor(INK);
    web = new WebView(this);
    web.setBackgroundColor(INK);
    root.addView(web, new FrameLayout.LayoutParams(-1,-1));
    setContentView(root);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setAllowFileAccess(true);
    s.setAllowContentAccess(true);
    s.setAllowFileAccessFromFileURLs(true);
    s.setAllowUniversalAccessFromFileURLs(true);
    s.setUseWideViewPort(true);
    s.setLoadWithOverviewMode(true);
    s.setSupportZoom(false);
    s.setBuiltInZoomControls(false);
    s.setDisplayZoomControls(false);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setTextZoom(100);
    web.addJavascriptInterface(new Bridge(), "NurAndroid");

public class MainActivity extends Activity {
  private WebView web;
  private ValueCallback<Uri[]> pickCb;
  private static final int REQ_PICK = 1001;
  private static final int INK = Color.parseColor("#04140F");

  @SuppressLint({"SetJavaScriptEnabled","AddJavascriptInterface"})
  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    getWindow().setStatusBarColor(INK);
    getWindow().setNavigationBarColor(INK);
    FrameLayout root = new FrameLayout(this);
    root.setBackgroundColor(INK);
    web = new WebView(this);
    web.setBackgroundColor(INK);
    root.addView(web, new FrameLayout.LayoutParams(-1,-1));
    setContentView(root);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setAllowFileAccess(true);
    s.setAllowContentAccess(true);
    s.setAllowFileAccessFromFileURLs(true);
    s.setAllowUniversalAccessFromFileURLs(true);
    s.setUseWideViewPort(true);
    s.setLoadWithOverviewMode(true);
    s.setSupportZoom(false);
    s.setBuiltInZoomControls(false);
    s.setDisplayZoomControls(false);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setTextZoom(100);
    web.addJavascriptInterface(new Bridge(), "NurAndroid");
    web.setWebViewClient(new WebViewClient(){
      @Override public void onPageFinished(WebView v, String url){
        v.evaluateJavascript(asset("bridge.js"), null);
        v.animate().alpha(1f).setDuration(420).start();
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){
        Uri u = r.getUrl();
        String sc = u.getScheme() == null ? "" : u.getScheme();
        if (sc.equals("file") || sc.equals("about") || sc.equals("blob")) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) {}
        return true;
      }
    });
    web.setAlpha(0f);
    web.setWebChromeClient(new WebChromeClient(){
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p){
        if (pickCb != null) pickCb.onReceiveValue(null);
        pickCb = cb;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/pdf","application/json","text/plain"});
        try { startActivityForResult(Intent.createChooser(i, "Fayl seç"), REQ_PICK); }
        catch (ActivityNotFoundException e){ pickCb = null; toast("Fayl seçici tapılmadı"); return false; }
        return true;
      }
      @Override public boolean onJsAlert(WebView v,String u,String m,JsResult r){ alert(m,r); return true; }
      @Override public boolean onJsConfirm(WebView v,String u,String m,JsResult r){ confirm(m,r); return true; }
      @Override public boolean onJsPrompt(WebView v,String u,String m,String d,JsPromptResult r){ ask(m,d,r); return true; }
    });
    web.loadUrl("file:///android_asset/index.html");
  }

  private void alert(String m, final JsResult r){
    new AlertDialog.Builder(this).setMessage(m).setCancelable(false)
      .setPositiveButton("OK", new DialogInterface.OnClickListener(){
        public void onClick(DialogInterface d,int w){ r.confirm(); } }).show();
  }
  private void confirm(String m, final JsResult r){
    new AlertDialog.Builder(this).setMessage(m).setCancelable(false)
      .setPositiveButton("Bəli", new DialogInterface.OnClickListener(){
        public void onClick(DialogInterface d,int w){ r.confirm(); } })
      .setNegativeButton("Xeyr", new DialogInterface.OnClickListener(){
        public void onClick(DialogInterface d,int w){ r.cancel(); } }).show();
  }
  private void ask(String m, String def, final JsPromptResult r){
    final EditText e = new EditText(this);
    e.setText(def == null ? "" : def);
    new AlertDialog.Builder(this).setMessage(m).setView(e).setCancelable(false)
      .setPositiveButton("OK", new DialogInterface.OnClickListener(){
        public void onClick(DialogInterface d,int w){ r.confirm(e.getText().toString()); } })
      .setNegativeButton("Ləğv", new DialogInterface.OnClickListener(){
        public void onClick(DialogInterface d,int w){ r.cancel(); } }).show();
  }

  private String asset(String n){
    try {
      InputStream in = getAssets().open(n);
      ByteArrayOutputStream o = new ByteArrayOutputStream();
      byte[] buf = new byte[8192]; int k;
      while ((k = in.read(buf)) > 0) o.write(buf,0,k);
      in.close();
      return o.toString("UTF-8");
    } catch (Exception e){ return ""; }
  }
  private void toast(final String m){
    runOnUiThread(new Runnable(){ public void run(){
      Toast.makeText(MainActivity.this, m, Toast.LENGTH_SHORT).show(); } });
  }
  @Override public void onBackPressed(){
    web.evaluateJavascript("(function(){try{var i=document.getElementById('imp'),f=document.getElementById('focus'),m=document.getElementById('modal');if(i&&!i.hidden){document.getElementById('impX').click();return 'ok'}if(f&&!f.hidden){document.getElementById('fX').click();return 'ok'}if(m&&!m.hidden){document.getElementById('mX').click();return 'ok'}if(window.scrollY>12){window.scrollTo({top:0,behavior:'smooth'});return 'ok'}}catch(e){}return 'exit'})()",
      new ValueCallback<String>(){ public void onReceiveValue(String v){
        if (!"\"ok\"".equals(v)) finish(); } });
  }
  @Override protected void onActivityResult(int rq,int rs,Intent d){
    super.onActivityResult(rq,rs,d);
    if (rq != REQ_PICK || pickCb == null) return;
    Uri[] out = null;
    if (rs == RESULT_OK && d != null && d.getData() != null) out = new Uri[]{ d.getData() };
    pickCb.onReceiveValue(out);
    pickCb = null;
  }
  @Override protected void onPause(){ super.onPause(); if(web!=null) web.onPause(); }
  @Override protected void onResume(){ super.onResume(); if(web!=null) web.onResume(); }
  @Override protected void onDestroy(){ if(web!=null){ web.destroy(); web=null; } super.onDestroy(); }

  class Bridge {
    @JavascriptInterface public void keepScreenOn(final boolean on){
      runOnUiThread(new Runnable(){ public void run(){
        if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
      }});
    }
    @JavascriptInterface public void toast(String m){ MainActivity.this.toast(m); }
    @JavascriptInterface public void share(String t){
      Intent i = new Intent(Intent.ACTION_SEND);
      i.setType("text/plain");
      i.putExtra(Intent.EXTRA_TEXT, t);
      startActivity(Intent.createChooser(i, "Paylaş"));
    }
    @JavascriptInterface public String saveFile(String name, String mime, String b64){
      try {
        byte[] data = Base64.decode(b64, Base64.DEFAULT);
        if (Build.VERSION.SDK_INT >= 29){
          ContentValues cv = new ContentValues();
          cv.put("_display_name", name);
          cv.put("mime_type", mime);
          cv.put("is_pending", Integer.valueOf(1));
          Uri col = Uri.parse("content://media/external/downloads");
          Uri u = getContentResolver().insert(col, cv);
          if (u == null) return "error:media";
          OutputStream os = getContentResolver().openOutputStream(u);
          os.write(data); os.close();
          cv.clear(); cv.put("is_pending", Integer.valueOf(0));
          getContentResolver().update(u, cv, null, null);
          return "Download/" + name;
        }
        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!dir.exists()) dir.mkdirs();
        File f = new File(dir, name);
        FileOutputStream fo = new FileOutputStream(f);
        fo.write(data); fo.close();
        return f.getAbsolutePath();
      } catch (Exception e){ return "error:" + e.getMessage(); }
    }
  }
}
