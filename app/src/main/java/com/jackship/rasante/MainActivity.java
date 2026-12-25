package com.jackship.rasante;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public final class MainActivity extends Activity {
    private static final String ROOT = "https://appassets.androidplatform.net/assets/";
    private static final Map<String, String> MIME = Map.of(
        ROOT + "index.html", "text/html",
        ROOT + "game.css", "text/css",
        ROOT + "game.js", "application/javascript",
        ROOT + "three.min.js", "application/javascript"
    );
    private WebView web;
    private boolean waiting;
    private static final String CSP = "default-src 'none'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'none'; frame-src 'none'; object-src 'none'; base-uri 'none'; form-action 'none'";

    private static WebResourceResponse refuse() {
        return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden",
            Map.of("Cache-Control", "no-store"), new ByteArrayInputStream(new byte[0]));
    }

    @SuppressLint({"SetJavaScriptEnabled", "ObsoleteSdkInt"})
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setDecorFitsSystemWindows(false);
        FrameLayout box = new FrameLayout(this);
        box.setBackgroundColor(Color.rgb(7, 15, 30));
        setContentView(box);
        box.setOnApplyWindowInsetsListener((v, wi) -> {
            Insets cut = wi.getInsets(WindowInsets.Type.displayCutout() | WindowInsets.Type.mandatorySystemGestures());
            v.setPadding(cut.left, cut.top, cut.right, cut.bottom);
            return wi;
        });
        box.requestApplyInsets();
        if (WebView.getCurrentWebViewPackage() == null) {
            new AlertDialog.Builder(this).setMessage("Ative ou atualize o Android System WebView para jogar.")
                .setPositiveButton("Fechar", (d, b) -> finish()).setCancelable(false).show();
            return;
        }
        WebView.setWebContentsDebuggingEnabled(false);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(7,15,30));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        web.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        WebSettings settings = web.getSettings();
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccess(false);
        settings.setBlockNetworkLoads(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setGeolocationEnabled(false);
        settings.setSupportZoom(false);
        settings.setDomStorageEnabled(true);
        settings.setJavaScriptEnabled(true);
        CookieManager.getInstance().setAcceptCookie(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
        web.setDownloadListener((url, agent, disposition, mime, size) -> {});
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(PermissionRequest request) { request.deny(); }
            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                callback.invoke(origin, false, false);
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                if (view == web) {
                    web = null;
                    waiting = false;
                }
                if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
                view.destroy();
                if (!isFinishing() && !isDestroyed()) {
                    new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Corrida interrompida")
                        .setMessage("O Android encerrou o vídeo do jogo. Reabra o menu e, se acontecer de novo, reduza a qualidade em Configurações.")
                        .setPositiveButton("Reabrir", (dialog, which) -> recreate())
                        .setNegativeButton("Fechar", (dialog, which) -> finish())
                        .setCancelable(false).show();
                }
                return true;
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) { return true; }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req) {
                String target = req.getUrl().toString();
                String type = MIME.get(target);
                if (type == null || !"GET".equals(req.getMethod()) ||
                    (req.isForMainFrame() && !target.equals(ROOT+"index.html"))) return refuse();
                try {
                    InputStream data = getAssets().open(target.substring(ROOT.length()));
                    return new WebResourceResponse(type, "UTF-8", 200, "OK", Map.of(
                        "Content-Security-Policy", CSP,
                        "X-Content-Type-Options", "nosniff",
                        "Cache-Control", "no-store"), data);
                } catch (IOException failure) { return refuse(); }
            }
        });
        box.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.requestFocus();
        web.loadUrl(ROOT + "index.html");
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }
    }

    private void handleBack() {
        if (web == null) { finish(); return; }
        if (waiting) return;
        waiting = true;
        web.evaluateJavascript("typeof window.jackBack === 'function' && window.jackBack()", value -> {
            waiting = false;
            if (web == null) return;
            if (!"true".equals(value) && !isFinishing() && !isDestroyed()) finish();
        });
    }
    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() { handleBack(); }
    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) {
            WindowInsetsController ctl = getWindow().getInsetsController();
            if (ctl != null) {
                ctl.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                ctl.hide(WindowInsets.Type.systemBars());
            }
        }
    }
    @Override protected void onPause() {
        if (web != null) {
            web.evaluateJavascript("window.jackPause && window.jackPause()", null);
            web.onPause();
        }
        super.onPause();
    }
    @Override protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }
    @Override protected void onDestroy() {
        if (web != null) {
            ((ViewGroup) web.getParent()).removeView(web);
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}