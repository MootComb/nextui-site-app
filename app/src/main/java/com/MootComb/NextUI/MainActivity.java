package com.MootComb.NextUI;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;
import android.content.RestrictionsManager;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private static final String KEY_START_URL = "start_url";
    private static final String KEY_LOCK_DOMAIN = "lock_domain";
    private static final String DEFAULT_START_URL = "https://github.com/";
    private static final boolean DEFAULT_LOCK_DOMAIN = true;

    private WebView webView;
    private String startUrl;
    private String targetHost;
    private boolean lockDomain;

    private final BroadcastReceiver restrictionsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            loadConfig();
            if (startUrl != null && webView != null && !startUrl.equals(webView.getUrl())) {
                webView.loadUrl(startUrl);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        loadConfig();

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !isAllowed(request.getUrl().getHost());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !isAllowed(Uri.parse(url).getHost());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                CookieManager.getInstance().flush();
            }
        });

        if (savedInstanceState == null) {
            webView.loadUrl(startUrl);
        } else {
            webView.restoreState(savedInstanceState);
        }

        registerReceiver(restrictionsReceiver,
                new IntentFilter(Intent.ACTION_APPLICATION_RESTRICTIONS_CHANGED));
    }

    private void loadConfig() {
        RestrictionsManager rm = (RestrictionsManager) getSystemService(Context.RESTRICTIONS_SERVICE);
        Bundle b = rm != null ? rm.getApplicationRestrictions() : null;

        String url = DEFAULT_START_URL;
        boolean lock = DEFAULT_LOCK_DOMAIN;

        if (b != null) {
            String v = b.getString(KEY_START_URL);
            if (v != null && !v.isEmpty()) {
                url = v;
            }
            if (b.containsKey(KEY_LOCK_DOMAIN)) {
                lock = b.getBoolean(KEY_LOCK_DOMAIN, DEFAULT_LOCK_DOMAIN);
            }
        }

        startUrl = url;
        lockDomain = lock;
        targetHost = Uri.parse(url).getHost();
    }

    private boolean isAllowed(String host) {
        if (!lockDomain) {
            return true;
        }
        return host != null && targetHost != null && host.equalsIgnoreCase(targetHost);
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(restrictionsReceiver);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }
}
