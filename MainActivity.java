package com.rechargezone.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** সার্ভারের ওয়েব অ্যাপটাকে অ্যান্ড্রয়েড অ্যাপের ভেতরে দেখায় এবং ফোনের পুশ টোকেন ওয়েব অ্যাপকে দেয়। */
public class MainActivity extends Activity {
    private WebView web;

    /** ওয়েব পেজ থেকে window.Android.getToken() দিয়ে ডাকা হয় */
    public class Bridge {
        @JavascriptInterface
        public String getToken() { return Push.token(MainActivity.this); }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.parseColor("#0C5B43"));

        Push.createChannel(this);
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        Push.fetchToken(this);

        web = new WebView(this);
        web.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.addJavascriptInterface(new Bridge(), "Android");

        final String base = BuildConfig.BASE_URL;
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (u.toString().startsWith(base)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    v.loadData("<meta name='viewport' content='width=device-width'><body style='font-family:sans-serif;text-align:center;padding:40px'>"
                            + "<h3>ইন্টারনেট সংযোগ হয়নি</h3><p>সংযোগ দেখে আবার চেষ্টা করুন।</p>"
                            + "<button style='padding:12px 24px;font-size:16px' onclick=\"location.href='" + base + "'\">আবার চেষ্টা করুন</button></body>",
                            "text/html; charset=utf-8", "UTF-8");
                }
            }
        });
        web.loadUrl(base);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
