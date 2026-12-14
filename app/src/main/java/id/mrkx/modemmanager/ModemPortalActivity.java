package id.mrkx.modemmanager;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.WindowManager;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.*;
import java.io.ByteArrayInputStream;

public final class ModemPortalActivity extends Activity {
    private WebView web;
    private PortalOrigin origin;
    private TextView hint;
    private boolean closing;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        try { origin=new PortalOrigin(getIntent().getStringExtra("host"),getIntent().getBooleanExtra("https",true)); }
        catch(Exception e){finish();return;}
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setFitsSystemWindows(true);
        root.setBackgroundColor(0xff0c131e);
        LinearLayout controls=new LinearLayout(this);controls.setOrientation(LinearLayout.HORIZONTAL);
        Button back=new Button(this);back.setText("Kembali");back.setOnClickListener(v->{if(web.canGoBack())web.goBack();else finish();});controls.addView(back,new LinearLayout.LayoutParams(0,-2,1));
        Button home=new Button(this);home.setText("Beranda");home.setOnClickListener(v->web.loadUrl(origin.home()));controls.addView(home,new LinearLayout.LayoutParams(0,-2,1));
        Button close=new Button(this);close.setText("Tutup");close.setOnClickListener(v->finish());controls.addView(close,new LinearLayout.LayoutParams(0,-2,1));root.addView(controls);
        hint=new TextView(this);hint.setTextColor(Color.WHITE);hint.setPadding(16,12,16,12);hint.setText("Panel lokal: "+origin.home()+" • Login admin, pilih SMS/Inbox. Fitur sesuai firmware.");root.addView(hint);
        web=new WebView(this);root.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
        WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setCacheMode(WebSettings.LOAD_NO_CACHE);s.setSaveFormData(false);s.setGeolocationEnabled(false);
        if(android.os.Build.VERSION.SDK_INT>=26)web.setImportantForAutofill(android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        CookieManager cm=CookieManager.getInstance();cm.setAcceptCookie(true);cm.setAcceptThirdPartyCookies(web,false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return !origin.allows(request.getUrl().toString());}
            @Override public boolean shouldOverrideUrlLoading(WebView view,String url){return !origin.allows(url);}
            @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){
                if(!origin.allows(request.getUrl().toString()))return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
                return null;
            }
            @Override public void onPageStarted(WebView view,String url,android.graphics.Bitmap favicon){if(!origin.allows(url)){view.stopLoading();hint.setText("Navigasi luar panel modem diblokir.");}}
            @Override public void onReceivedSslError(WebView view,SslErrorHandler handler,android.net.http.SslError error){handler.cancel();hint.setText("Sertifikat HTTPS tidak valid. Tidak dilanjutkan.");}
            @Override public void onReceivedError(WebView view,WebResourceRequest req,WebResourceError error){if(req.isForMainFrame())hint.setText("Panel tidak tersedia. Pastikan IP dan WiFi benar; sebagian firmware tidak mendukung HTTPS.");}
        });
        web.setDownloadListener((url,agent,disposition,mime,length)->hint.setText("Unduhan dari panel dinonaktifkan."));
        WebStorage.getInstance().deleteAllData();
        cm.removeAllCookies(ok->{if(!closing&&!isFinishing()&&web!=null)web.loadUrl(origin.home());});
    }
    @Override protected void onDestroy(){
        closing=true;
        if(web!=null){web.stopLoading();web.clearHistory();web.clearCache(true);web.clearFormData();android.view.ViewParent parent=web.getParent();if(parent instanceof ViewGroup)((ViewGroup)parent).removeView(web);web.destroy();web=null;}
        CookieManager.getInstance().removeAllCookies(ok->CookieManager.getInstance().flush());
        WebStorage.getInstance().deleteAllData();
        super.onDestroy();
    }
}
