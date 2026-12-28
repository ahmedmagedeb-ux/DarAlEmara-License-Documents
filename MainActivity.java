package com.daralemara.license;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setDefaultTextEncodingName("UTF-8");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Route the existing page's print button to Android's native PDF print dialog.
                view.evaluateJavascript(
                    "window.print = function(){ if(window.DarAlEmaraApp){DarAlEmaraApp.printCurrentPage();} };",
                    null
                );
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new AppBridge(this), "DarAlEmaraApp");

        // All application screens and data are loaded from the APK itself.
        // The app therefore opens without an internet connection.
        webView.loadUrl("file:///android_asset/index.html");
    }

    private class AppBridge {
        private final Context context;
        AppBridge(Context context) { this.context = context; }

        @JavascriptInterface
        public void printCurrentPage() {
            runOnUiThread(() -> {
                if (webView == null) return;
                try {
                    PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                    String jobName = "دار العمارة - ملفات الترخيص";
                    android.print.PrintDocumentAdapter adapter =
                        webView.createPrintDocumentAdapter(jobName);
                    printManager.print(jobName, adapter,
                        new PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setResolution(new android.print.PrintAttributes.Resolution(
                                "pdf", "PDF", 300, 300))
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build());
                    Toast.makeText(context, "اختر حفظ كملف PDF من شاشة الطباعة", Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(context, "تعذرت الطباعة: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("DarAlEmaraApp");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
