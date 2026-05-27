package com.example.navigationapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    private TextView errorText;
    private FloatingActionButton backButton;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private boolean isRedirecting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Hide action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Fullscreen mode
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);

        // Initialize views
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        errorText = findViewById(R.id.errorText);
        backButton = findViewById(R.id.backButton);

        // Setup WebView
        setupWebView();

        // Setup Back Button
        setupBackButton();

        // Check location permission
        checkLocationPermission();

        // Load Google Maps
        loadMapsWebsite();
    }

    private void setupBackButton() {
        // Initially hide back button (no history to go back)
        backButton.hide();

        // Set click listener for back button
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBackInWebView();
            }
        });

        // Optional: Long press shows toast with info
        backButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (webView.canGoBack()) {
                    Toast.makeText(MainActivity.this, "Going back to previous page", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "No previous page", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });
    }

    private void goBackInWebView() {
        if (webView.canGoBack()) {
            webView.goBack();
            Toast.makeText(this, "Going back...", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No previous page", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBackButtonVisibility() {
        // Show/hide back button based on navigation history
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (webView.canGoBack()) {
                    backButton.show();
                } else {
                    backButton.hide();
                }
            }
        });
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();

        // Enable JavaScript (required for maps)
        webSettings.setJavaScriptEnabled(true);

        // Enable zoom controls
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportZoom(true);

        // Enable DOM storage
        webSettings.setDomStorageEnabled(true);

        // Enable database
        webSettings.setDatabaseEnabled(true);

        // Enable cache
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // CRITICAL: Use desktop user agent to get full web version
        String desktopUserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
        webSettings.setUserAgentString(desktopUserAgent);

        // Disable multiple windows
        webSettings.setSupportMultipleWindows(false);

        // Mixed content
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        // Hardware acceleration
        webView.setLayerType(WebView.LAYER_TYPE_HARDWARE, null);

        // Add JavaScript interface to detect and block intent calls
        webView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void log(String message) {
                android.util.Log.d("WebView", message);
            }
        }, "Android");

        // Set WebViewClient
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                return handleUrl(view, url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(view, url);
            }

            private boolean handleUrl(WebView view, String url) {
                android.util.Log.d("NavigationApp", "Intercepted URL: " + url);

                // Block intent:// URLs
                if (url.startsWith("intent://")) {
                    android.util.Log.d("NavigationApp", "Blocked intent:// URL");
                    view.loadUrl("https://www.google.com/maps");
                    return true;
                }

                // Block market:// URLs
                if (url.startsWith("market://")) {
                    android.util.Log.d("NavigationApp", "Blocked market:// URL");
                    return true;
                }

                // Block play.google.com
                if (url.contains("play.google.com")) {
                    android.util.Log.d("NavigationApp", "Blocked play.google.com URL");
                    return true;
                }

                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
                errorText.setVisibility(View.GONE);
                isRedirecting = false;
                android.util.Log.d("NavigationApp", "Page started: " + url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                android.util.Log.d("NavigationApp", "Page finished: " + url);

                // Update back button visibility after page loads
                updateBackButtonVisibility();

                // Inject JavaScript to override window.location and prevent intent redirects
                injectBlockerScript(view);
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                android.util.Log.d("NavigationApp", "Error: " + errorCode + " - " + description + " - URL: " + failingUrl);

                // If error is from intent:// URL, reload maps
                if (failingUrl != null && failingUrl.startsWith("intent://")) {
                    android.util.Log.d("NavigationApp", "Reloading due to intent error");
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        view.loadUrl("https://www.google.com/maps");
                    }, 500);
                    return;
                }

                progressBar.setVisibility(View.GONE);
                errorText.setText("Loading error. Retrying...");
                errorText.setVisibility(View.VISIBLE);

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    errorText.setVisibility(View.GONE);
                    view.reload();
                }, 3000);
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                super.doUpdateVisitedHistory(view, url, isReload);
                // Update back button when history changes
                updateBackButtonVisibility();
            }
        });

        // Set WebChromeClient
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                if (newProgress < 100) {
                    progressBar.setProgress(newProgress);
                    progressBar.setVisibility(View.VISIBLE);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, android.webkit.GeolocationPermissions.Callback callback) {
                callback.invoke(origin, true, false);
            }
        });
    }

    private void injectBlockerScript(WebView view) {
        // This JavaScript runs in the page and blocks any intent:// redirects
        String js =
                "javascript:(function() {" +
                        "  console.log('Injecting intent blocker');" +
                        "  " +
                        "  // Override window.location methods" +
                        "  var originalLocation = window.location;" +
                        "  Object.defineProperty(window, 'location', {" +
                        "    get: function() { return originalLocation; }," +
                        "    set: function(value) {" +
                        "      if (value && value.toString().indexOf('intent://') !== -1) {" +
                        "        console.log('Blocked location set to intent');" +
                        "        return;" +
                        "      }" +
                        "      originalLocation.href = value;" +
                        "    }" +
                        "  });" +
                        "  " +
                        "  // Override replace and assign" +
                        "  if (window.location.replace) {" +
                        "    var originalReplace = window.location.replace;" +
                        "    window.location.replace = function(url) {" +
                        "      if (url && url.indexOf('intent://') !== -1) {" +
                        "        console.log('Blocked location.replace to intent');" +
                        "        return;" +
                        "      }" +
                        "      return originalReplace.call(this, url);" +
                        "    };" +
                        "  }" +
                        "  " +
                        "  if (window.location.assign) {" +
                        "    var originalAssign = window.location.assign;" +
                        "    window.location.assign = function(url) {" +
                        "      if (url && url.indexOf('intent://') !== -1) {" +
                        "        console.log('Blocked location.assign to intent');" +
                        "        return;" +
                        "      }" +
                        "      return originalAssign.call(this, url);" +
                        "    };" +
                        "  }" +
                        "  " +
                        "  // Intercept all link clicks" +
                        "  document.addEventListener('click', function(e) {" +
                        "    var target = e.target;" +
                        "    while (target && target !== document) {" +
                        "      if (target.tagName === 'A') {" +
                        "        var href = target.getAttribute('href');" +
                        "        if (href && href.indexOf('intent://') !== -1) {" +
                        "          console.log('Blocked click on intent link');" +
                        "          e.preventDefault();" +
                        "          e.stopPropagation();" +
                        "          return false;" +
                        "        }" +
                        "      }" +
                        "      target = target.parentNode;" +
                        "    }" +
                        "  }, true);" +
                        "})()";

        view.loadUrl(js);
    }

    private void loadMapsWebsite() {
        String mapsUrl = "https://www.google.com/maps";
        android.util.Log.d("NavigationApp", "Loading URL: " + mapsUrl);
        webView.loadUrl(mapsUrl);
    }

    private void checkLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION},
                        LOCATION_PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                webView.reload();
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Handle hardware back button (if device has one)
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (webView.canGoBack()) {
                webView.goBack();
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.clearHistory();
            webView.clearCache(true);
            webView.loadUrl("about:blank");
            webView.destroy();
        }
        super.onDestroy();
    }
}