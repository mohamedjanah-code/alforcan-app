package com.alforcan.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/**
 * Application téléphone « القرآن الكريم » : affiche https://alforcan.com en plein écran.
 * - Les liens vers d'autres sites s'ouvrent dans le navigateur du téléphone.
 * - La touche Retour quitte d'abord le plein écran du Mushaf, puis revient en arrière, puis ferme l'application.
 * - La récitation continue quand on passe à une autre application (touche Accueil) :
 *   on ne met pas la WebView en pause.
 */
public class MainActivity extends Activity {

    static final String HOME = "https://alforcan.com/";
    static final String HOST = "alforcan.com";
    static final String OFFLINE = "file:///android_asset/offline.html";
    static final int NAVY = 0xFF132A4F;

    private FrameLayout root;
    private WebView web;
    private View fullView;                                   // vue plein écran (Mushaf en plein écran)
    private WebChromeClient.CustomViewCallback fullCallback;
    private WebChromeClient chrome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        root = new FrameLayout(this);
        root.setBackgroundColor(NAVY);
        web = new WebView(this);
        web.setBackgroundColor(NAVY);
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false);
        // Pas « AlforcanTV » ici : sinon le site passerait en mode télévision.
        s.setUserAgentString(s.getUserAgentString() + " AlforcanApp/1.0");

        chrome = new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullView != null) { callback.onCustomViewHidden(); return; }
                fullView = view;
                fullCallback = callback;
                fullView.setBackgroundColor(Color.BLACK);
                root.addView(fullView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                web.setVisibility(View.GONE);
                hideSystemBars(true);
            }

            @Override
            public void onHideCustomView() {
                if (fullView == null) return;
                root.removeView(fullView);
                fullView = null;
                web.setVisibility(View.VISIBLE);
                hideSystemBars(false);
                CustomViewCallback cb = fullCallback;
                fullCallback = null;
                if (cb != null) cb.onCustomViewHidden();
            }
        };
        web.setWebChromeClient(chrome);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                String scheme = u.getScheme();
                String h = u.getHost();
                boolean ours = ("https".equals(scheme) || "http".equals(scheme))
                        && h != null && (h.equals(HOST) || h.endsWith("." + HOST));
                if (ours) return false;                       // reste dans l'application
                if ("file".equals(scheme)) return false;      // page « pas de connexion »
                openOutside(u);                                // autres sites, WhatsApp, e-mail… : application du téléphone
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) view.loadUrl(OFFLINE);
            }
        });

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl(HOME);
    }

    private void openOutside(Uri u) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, u);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            // Aucune application pour ce lien : on ne fait rien.
        }
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars(boolean on) {
        View d = getWindow().getDecorView();
        if (on) {
            d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        } else {
            d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    /** Retour : quitter le plein écran, sinon page précédente, sinon fermer l'application. */
    @Override
    public void onBackPressed() {
        if (fullView != null) {
            chrome.onHideCustomView();
            return;
        }
        String url = web.getUrl();
        if (url != null && url.startsWith("file:")) { finish(); return; }
        if (web.canGoBack()) { web.goBack(); return; }
        // Le site ferme d'abord le Mushaf « plein écran » de secours s'il est ouvert (comme la touche Échap).
        web.evaluateJavascript(
                "(function(){var w=document.querySelector('.fs-fallback');"
                + "if(w){document.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape'}));return '1';}return '0';})()",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        if (value == null || !value.contains("1")) finish();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            root.removeView(web);
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
