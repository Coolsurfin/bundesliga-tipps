package de.dartswm.tipps;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    static final String HOME = "https://coolsurfin.github.io/bundesliga-tipps/darts/";
    static final String SCOPE = "https://coolsurfin.github.io/bundesliga-tipps/darts";
    private WebView web;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0d0e0d"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " DartsWMApp/1.0");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (u.startsWith(SCOPE)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); } catch (Exception e) { }
                return true;
            }
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    // Ohne Netz: zuletzt gespeicherte Seite aus dem Cache zeigen, sonst Hinweis
                    if (v.getSettings().getCacheMode() != WebSettings.LOAD_CACHE_ELSE_NETWORK) {
                        v.getSettings().setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
                        v.loadUrl(HOME);
                    } else {
                        v.loadDataWithBaseURL(null, OFFLINE, "text/html", "utf-8", null);
                    }
                }
            }
            @Override
            public void onPageFinished(WebView v, String url) {
                if (url != null && url.startsWith(SCOPE)) v.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);
            }
        });
        setContentView(web);
        if (saved != null) web.restoreState(saved); else web.loadUrl(HOME);
    }

    static final String OFFLINE = "<html><body style='background:#0d0e0d;color:#f3e8cf;font-family:sans-serif;padding:32px;text-align:center'>"
        + "<h2>Keine Internetverbindung</h2><p>Beim ersten Start braucht die App einmal Internet. Danach funktioniert sie auch offline mit dem letzten Stand.</p>"
        + "<p><a style='color:#ffce00;font-weight:bold' href='" + HOME + "'>Erneut versuchen</a></p></body></html>";

    @Override
    protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
