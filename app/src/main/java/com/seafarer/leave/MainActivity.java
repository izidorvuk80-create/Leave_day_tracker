package com.seafarer.leave;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.webkit.*;
import android.net.Uri;
import android.util.Base64;
import android.widget.Toast;
import java.io.OutputStream;
public class MainActivity extends Activity {
 WebView web; ValueCallback<Uri[]> chooser; byte[] pending;
 public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);setContentView(web);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.addJavascriptInterface(new Bridge(),"Native");web.setWebViewClient(new WebViewClient(){public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});web.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=c;try{startActivityForResult(p.createIntent(),2);}catch(Exception e){chooser=null;c.onReceiveValue(null);}return true;}});web.loadUrl("file:///android_asset/index.html");}
 public class Bridge {@JavascriptInterface public void saveBase64(String name,String data,String mime){runOnUiThread(()->{pending=Base64.decode(data,Base64.DEFAULT);Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(mime);i.putExtra(Intent.EXTRA_TITLE,name);startActivityForResult(i,1);});}}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==2&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));chooser=null;}if(r==1){if(c==RESULT_OK&&d!=null&&pending!=null){try(OutputStream o=getContentResolver().openOutputStream(d.getData())){o.write(pending);Toast.makeText(this,"File saved",0).show();}catch(Exception e){Toast.makeText(this,"Save failed",1).show();}}pending=null;}}
}
