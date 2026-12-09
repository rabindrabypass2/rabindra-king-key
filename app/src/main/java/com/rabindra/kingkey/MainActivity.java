package com.rabindra.kingkey;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.webkit.CookieManager;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import java.util.Collections;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TARGET_URL = "https://monteolympus.com/s/king_cheats-register_update";
    private static final String[] TELEGRAM_CHANNEL_URLS = new String[]{
            "https://t.me/RABINDRABYPASSX",
            "https://t.me/RABINDRABYPASS",
            "https://t.me/RABINDRABYPASSOFC"
    };
    private static final String CHROME_MOBILE_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36";

    private WebView webView;
    private ProgressBar progressBar;
    private LinearLayout lockOverlay;
    private Dialog gateDialog;
    private TextView tvDialogTitle;
    private Button[] joinButtons;
    private Button btnDialogUnlock;
    private Button btnDialogExit;

    private final boolean[] hasClickedJoin = new boolean[TELEGRAM_CHANNEL_URLS.length];
    private boolean isUnlocked = false;
    private boolean awaitingTelegramReturn = false;
    private boolean mainFrameError = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final String WEBDRIVER_SPOOF_JS =
            "(function(){try{Object.defineProperty(navigator,'webdriver',{get:function(){return false;},configurable:true});}catch(e){}})();";

    // Bookmarklet loader pointing to the Rabindra King Key worker
    private static final String BYPASS_SCRIPT =
            "(()=>{" +
            "  try {" +
            "    var t = (document.title || '').toLowerCase();" +
            "    var b = document.body ? (document.body.innerText || '') : '';" +
            "    if (t.indexOf('just a moment') !== -1 || b.indexOf('Performing security verification') !== -1 || document.querySelector('#challenge-form')) return;" +
            "    if (document.getElementById('my-name-banner')) return;" +
            "    if (document.querySelector('script[src*=\"rabindrakingkey.rabindra1v1.workers.dev\"]')) return;" +
            "    var s = document.createElement('script');" +
            "    s.src = 'https://rabindrakingkey.rabindra1v1.workers.dev/?host=' + encodeURIComponent(location.hostname);" +
            "    (document.head || document.documentElement).appendChild(s);" +
            "  } catch(err) {}" +
            "})();";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableFullscreen();
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        lockOverlay = findViewById(R.id.lockOverlay);

        resetGateState();
        setupWebView();
        showMandatoryTelegramDialog();
    }

    private void resetGateState() {
        isUnlocked = false;
        for (int i = 0; i < hasClickedJoin.length; i++) {
            hasClickedJoin[i] = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        awaitingTelegramReturn = false;
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (!awaitingTelegramReturn && isUnlocked) {
            resetGateState();
            if (webView != null) {
                webView.stopLoading();
                webView.loadUrl("about:blank");
            }
            showMandatoryTelegramDialog();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enableFullscreen();
        }
    }

    private void enableFullscreen() {
        Window window = getWindow();
        if (window == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        WindowCompat.setDecorFitsSystemWindows(window, false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            controller.hide(WindowInsetsCompat.Type.systemBars());
        }
    }

    private void showMandatoryTelegramDialog() {
        isUnlocked = false;
        if (webView != null) {
            webView.setVisibility(View.GONE);
        }
        if (lockOverlay != null) {
            lockOverlay.setVisibility(View.VISIBLE);
        }
        if (gateDialog != null && gateDialog.isShowing()) {
            return;
        }

        gateDialog = new Dialog(this);
        gateDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        gateDialog.setContentView(R.layout.dialog_telegram_gate);
        gateDialog.setCancelable(false);
        gateDialog.setCanceledOnTouchOutside(false);

        Window dialogWindow = gateDialog.getWindow();
        if (dialogWindow != null) {
            dialogWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.88);
            dialogWindow.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        tvDialogTitle = gateDialog.findViewById(R.id.tvDialogTitle);
        joinButtons = new Button[]{
                gateDialog.findViewById(R.id.btnDialogJoin1),
                gateDialog.findViewById(R.id.btnDialogJoin2),
                gateDialog.findViewById(R.id.btnDialogJoin3)
        };
        btnDialogUnlock = gateDialog.findViewById(R.id.btnDialogUnlock);
        btnDialogExit = gateDialog.findViewById(R.id.btnDialogExit);

        startTitleBlinkAnimation();
        updateUnlockButtonState();

        for (int i = 0; i < joinButtons.length; i++) {
            final int idx = i;
            if (joinButtons[idx] != null) {
                joinButtons[idx].setOnClickListener(v -> openTelegramChannel(idx));
            }
        }

        btnDialogUnlock.setOnClickListener(v -> {
            int missing = firstUnjoinedIndex();
            if (missing == -1) {
                unlockAndLoadApp();
            } else {
                Toast.makeText(MainActivity.this, "Please join Telegram Channel " + (missing + 1) + " first!", Toast.LENGTH_SHORT).show();
            }
        });

        btnDialogExit.setOnClickListener(v -> {
            dismissGateDialog();
            finishAffinity();
        });

        gateDialog.setOnKeyListener((DialogInterface dialog, int keyCode, KeyEvent event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                dismissGateDialog();
                finishAffinity();
                return true;
            }
            return false;
        });

        gateDialog.show();
    }

    private int firstUnjoinedIndex() {
        for (int i = 0; i < hasClickedJoin.length; i++) {
            if (!hasClickedJoin[i]) return i;
        }
        return -1;
    }

    private void startTitleBlinkAnimation() {
        if (tvDialogTitle == null) return;
        tvDialogTitle.clearAnimation();
        AlphaAnimation blink = new AlphaAnimation(1.0f, 0.15f);
        blink.setDuration(550);
        blink.setRepeatMode(Animation.REVERSE);
        blink.setRepeatCount(Animation.INFINITE);
        tvDialogTitle.startAnimation(blink);
    }

    private void dismissGateDialog() {
        if (tvDialogTitle != null) {
            tvDialogTitle.clearAnimation();
        }
        if (gateDialog != null && gateDialog.isShowing()) {
            try {
                gateDialog.dismiss();
            } catch (Exception ignored) {}
        }
    }

    private void updateUnlockButtonState() {
        if (btnDialogUnlock == null) return;
        boolean ready = firstUnjoinedIndex() == -1;
        btnDialogUnlock.setAlpha(ready ? 1.0f : 0.45f);
        btnDialogUnlock.setText(ready ? "Unlock App Now" : "I Have Joined All 3 (Unlock)");
    }

    private void openTelegramChannel(int idx) {
        if (idx < 0 || idx >= TELEGRAM_CHANNEL_URLS.length) return;
        try {
            awaitingTelegramReturn = true;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_CHANNEL_URLS[idx]));
            startActivity(intent);
            hasClickedJoin[idx] = true;
            if (joinButtons != null && joinButtons[idx] != null) {
                joinButtons[idx].setText("Channel " + (idx + 1) + " Opened");
            }
            updateUnlockButtonState();
        } catch (Exception e) {
            awaitingTelegramReturn = false;
            Toast.makeText(this, "Install Telegram or browser to join channel!", Toast.LENGTH_LONG).show();
        }
    }

    private void unlockAndLoadApp() {
        if (firstUnjoinedIndex() != -1) {
            return;
        }
        isUnlocked = true;
        dismissGateDialog();
        if (lockOverlay != null) {
            lockOverlay.setVisibility(View.GONE);
        }
        if (webView != null) {
            webView.setVisibility(View.VISIBLE);
            webView.loadUrl(TARGET_URL);
        }
        Toast.makeText(this, "Access Unlocked! Loading...", Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setUserAgentString(CHROME_MOBILE_UA);

        if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
            WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, Collections.emptySet());
        }

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (!isUnlocked) return;
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }

                if (newProgress >= 50) {
                    injectBypassScript();
                }
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                result.confirm();
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @SuppressLint("WebViewClientOnReceivedSslError")
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.proceed();
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (!isUnlocked) {
                    view.stopLoading();
                    return;
                }
                mainFrameError = false;
                if (url != null && !"about:blank".equals(url)) {
                    view.evaluateJavascript(WEBDRIVER_SPOOF_JS, null);
                    injectBypassScript();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                if (!isUnlocked || url == null || "about:blank".equals(url) || mainFrameError) {
                    return;
                }
                injectBypassScript();
                handler.postDelayed(() -> injectBypassScript(), 1500);
                handler.postDelayed(() -> injectBypassScript(), 3500);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request != null && request.getUrl() != null ? request.getUrl().toString() : "";
                return handleNavigation(view, url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleNavigation(view, url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    mainFrameError = true;
                }
            }
        });
    }

    private boolean handleNavigation(WebView view, String url) {
        if (!isUnlocked || url == null || url.isEmpty()) {
            return true;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.startsWith("https://t.me/") || lower.startsWith("http://t.me/") || lower.startsWith("tg://")) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return true;
            } catch (Exception ignored) {
                return true;
            }
        }
        if (lower.startsWith("intent://")) {
            try {
                Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                String fallbackUrl = intent.getStringExtra("browser_fallback_url");
                if (fallbackUrl != null && !fallbackUrl.isEmpty()) {
                    view.loadUrl(fallbackUrl);
                    return true;
                }
            } catch (Exception ignored) {}
            return true;
        }
        return !(lower.startsWith("http://") || lower.startsWith("https://"));
    }

    private void injectBypassScript() {
        if (!isUnlocked || webView == null) return;
        webView.evaluateJavascript(BYPASS_SCRIPT, null);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        dismissGateDialog();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (!isUnlocked) {
            finishAffinity();
            return;
        }
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
