package com.szabist.studentcard;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.webkit.WebViewAssetLoader;

/**
 * Dedicated Mini Browser using WebView and WebViewAssetLoader to securely host the local
 * Student ID Portal (index.html) and browse live web pages.
 */
public class WebViewActivity extends AppCompatActivity {

    public static final String LOCAL_PORTAL_URL =
            "https://appassets.androidplatform.net/assets/portal/index.html";
    public static final String SZABIST_URL = "https://www.szabist-isb.edu.pk/";
    public static final String GITHUB_URL = "https://github.com/taimurkhaneth/Student_portal";

    private WebView webView;
    private ProgressBar progressBar;
    private EditText etUrl;
    private LinearLayout errorLayout;
    private TextView tvErrorMsg;
    private String lastRequestedUrl = LOCAL_PORTAL_URL;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);

        Toolbar toolbar = findViewById(R.id.toolbarWebView);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.webProgressBar);
        etUrl = findViewById(R.id.etUrl);
        errorLayout = findViewById(R.id.webErrorLayout);
        tvErrorMsg = findViewById(R.id.tvWebErrorMsg);

        configureWebView();
        setupControls();
        setupBackNavigation();

        loadTargetUrl(LOCAL_PORTAL_URL);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        // Required for interactive card flip & theme switcher in portal/index.html
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        // Responsive mobile viewport
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        // Security hardening
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        final WebViewAssetLoader assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView.setWebViewClient(new WebViewClient() {
            @Nullable
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                errorLayout.setVisibility(View.GONE);
                etUrl.setText(url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    errorLayout.setVisibility(View.VISIBLE);
                    tvErrorMsg.setText("Error loading page: " + error.getDescription());
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }

    private void setupControls() {
        Button btnGo = findViewById(R.id.btnGoUrl);
        Button btnLocal = findViewById(R.id.btnLinkLocal);
        Button btnSzabist = findViewById(R.id.btnLinkSzabist);
        Button btnGithub = findViewById(R.id.btnLinkGithub);
        Button btnBack = findViewById(R.id.btnWebBack);
        Button btnForward = findViewById(R.id.btnWebForward);
        Button btnRefresh = findViewById(R.id.btnWebRefresh);
        Button btnRetry = findViewById(R.id.btnWebRetry);

        btnGo.setOnClickListener(v -> loadFromInput());
        etUrl.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadFromInput();
                return true;
            }
            return false;
        });

        btnLocal.setOnClickListener(v -> loadTargetUrl(LOCAL_PORTAL_URL));
        btnSzabist.setOnClickListener(v -> loadTargetUrl(SZABIST_URL));
        btnGithub.setOnClickListener(v -> loadTargetUrl(GITHUB_URL));

        btnBack.setOnClickListener(v -> {
            if (webView.canGoBack()) webView.goBack();
        });
        btnForward.setOnClickListener(v -> {
            if (webView.canGoForward()) webView.goForward();
        });
        btnRefresh.setOnClickListener(v -> loadTargetUrl(lastRequestedUrl));
        btnRetry.setOnClickListener(v -> loadTargetUrl(lastRequestedUrl));
    }

    private void loadFromInput() {
        String raw = etUrl.getText().toString().trim();
        if (raw.isEmpty()) return;
        if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
            raw = "https://" + raw;
        }
        loadTargetUrl(raw);
    }

    private void loadTargetUrl(String url) {
        lastRequestedUrl = url;
        etUrl.setText(url);
        boolean isLocalAsset = url.startsWith("https://appassets.androidplatform.net/");
        if (!isLocalAsset && !NetworkUtils.isOnline(this)) {
            errorLayout.setVisibility(View.VISIBLE);
            tvErrorMsg.setText("No internet connection. Switch to 'My Web Portal (Local)' or reconnect.");
            return;
        }
        errorLayout.setVisibility(View.GONE);
        webView.loadUrl(Uri.parse(url).toString());
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}
