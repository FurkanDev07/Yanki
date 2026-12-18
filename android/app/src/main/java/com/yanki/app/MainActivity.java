package com.yanki.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;

/**
 * Yankı — Android kabuğu.
 *
 * Arayüz (index.html + js/*) uygulamanın içindeki "web" varlıklarından servis edilir ve
 * https://yanki.local adresi altında açılır. Böylece sayfa gerçek bir origin'e (dolayısıyla
 * localStorage, getUserMedia ve WebRTC'ye) sahip olur; yerel bir sunucuya ihtiyaç yoktur.
 */
public class MainActivity extends Activity {

    /** Sayfanın açıldığı sanal origin. Ağa çıkmaz; istekler varlıklardan karşılanır. */
    public static final String ORIGIN = "https://yanki.local/";
    public static final String HOST = "yanki.local";
    public static final String START_URL = ORIGIN + "index.html";

    private static final String TAG = "YankiWeb";

    private static final int REQ_MIC = 1001;
    private static final int REQ_NOTIF = 1002;
    private static final int REQ_FILE = 1003;
    private static final int REQ_STORAGE = 1004;

    /** Arayüzün arka planı (#0f0f0f) — WebView yüklenirken beyaz parlama olmasın. */
    private static final int BG_COLOR = 0xFF0F0F0F;

    private FrameLayout root;
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private PermissionRequest pendingPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(BG_COLOR);
        window.setNavigationBarColor(BG_COLOR);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        root = new FrameLayout(this);
        root.setBackgroundColor(BG_COLOR);

        web = new WebView(this);
        web.setBackgroundColor(BG_COLOR);
        configure(web);
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        web.loadUrl(START_URL);
        askPermissions();
    }

    // ------------------------------------------------------------------ izinler

    private void askPermissions() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
        }
        if (Build.VERSION.SDK_INT < 29
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_STORAGE);
        }
    }

    private boolean hasMic() {
        return checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_MIC) return;

        boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        PermissionRequest pending = pendingPermission;
        pendingPermission = null;
        if (pending != null) {
            if (granted) {
                pending.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
            } else {
                pending.deny();
            }
        }
        if (!granted && !isFinishing()) {
            Toast.makeText(this, R.string.mic_denied, Toast.LENGTH_LONG).show();
        }
    }

    // ------------------------------------------------------------------ WebView

    private void configure(WebView view) {
        WebSettings s = view.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        // Görüşme sesi kullanıcı dokunuşu beklemeden çalınabilmeli.
        s.setMediaPlaybackRequiresUserGesture(false);
        // Dosya sistemi erişimi kapalı: sayfa yalnızca kendi varlıklarını görür.
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        // Varlıklar cihazda olduğu için önbelleğe gerek yok; güncelleme anında yansır.
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        view.setOverScrollMode(WebView.OVER_SCROLL_NEVER);

        // JS köprüsü: pencere.YankiNative
        view.addJavascriptInterface(new AndroidBridge(this), "YankiNative");
        view.setWebViewClient(new AssetClient());
        view.setWebChromeClient(new ChromeClient());
    }

    /** https://yanki.local isteklerini APK içindeki assets/web ağacından karşılar. */
    private final class AssetClient extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (url == null || !HOST.equals(url.getHost())) return null;
            String path = url.getPath() == null ? "/" : url.getPath();
            if (path.startsWith("/")) path = path.substring(1);
            if (path.isEmpty()) path = "index.html";
            return serveAsset(path);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (url == null) return false;
            if (HOST.equals(url.getHost())) return false;
            String scheme = url.getScheme() == null ? "" : url.getScheme();
            if (!"http".equals(scheme) && !"https".equals(scheme) && !"mailto".equals(scheme)) return true;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, url));
            } catch (Exception ignored) {
                // açacak uygulama yok: sessizce yoksay
            }
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            view.evaluateJavascript(
                    "(function(){try{return 'YN.app=' + !!(window.YN&&window.YN.app) + ' screen=' + "
                            + "(document.getElementById('app')||{dataset:{}}).dataset.screen;}catch(e){return 'hata: '+e}})()",
                    value -> Log.i(TAG, "yüklendi → " + value));
        }
    }

    /** Mikrofon isteği, dosya seçici ve konsol günlükleri. */
    private final class ChromeClient extends WebChromeClient {
        @Override
        public void onPermissionRequest(final PermissionRequest request) {
            runOnUiThread(() -> {
                boolean wantsAudio = false;
                for (String resource : request.getResources()) {
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) wantsAudio = true;
                }
                if (!wantsAudio) {
                    request.deny();                       // kamera vb. istenmez
                } else if (!hasMic()) {
                    pendingPermission = request;          // izin sorulunca yanıtlanacak
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
                } else {
                    request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
                }
            });
        }

        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                        FileChooserParams params) {
            if (fileCallback != null) fileCallback.onReceiveValue(null);
            fileCallback = callback;
            try {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                startActivityForResult(Intent.createChooser(intent, "Dosya seç"), REQ_FILE);
                return true;
            } catch (Exception e) {
                fileCallback = null;
                return false;
            }
        }

        @Override
        public boolean onConsoleMessage(ConsoleMessage message) {
            Log.i(TAG, message.message() + "  (" + message.sourceId() + ":" + message.lineNumber() + ")");
            return true;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQ_FILE) {
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }
        Uri[] result = null;
        if (resultCode == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                result = new Uri[count];
                for (int i = 0; i < count; i++) result[i] = data.getClipData().getItemAt(i).getUri();
            } else if (data.getData() != null) {
                result = new Uri[]{data.getData()};
            }
        }
        ValueCallback<Uri[]> callback = fileCallback;
        if (callback != null) {
            callback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    // ------------------------------------------------------------------ varlık servisi

    private WebResourceResponse serveAsset(String path) {
        if (path.contains("..")) return notFound();
        try {
            InputStream stream = getAssets().open("web/" + path);
            HashMap<String, String> headers = new HashMap<>();
            headers.put("Access-Control-Allow-Origin", "*");
            headers.put("Cache-Control", "no-cache");
            String mime = mimeOf(path);
            String encoding = mime.startsWith("text/") || mime.endsWith("javascript") || mime.endsWith("json")
                    ? "utf-8" : null;
            return new WebResourceResponse(mime, encoding, 200, "OK", headers, stream);
        } catch (IOException e) {
            return notFound();
        }
    }

    private static WebResourceResponse notFound() {
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found",
                new HashMap<String, String>(), null);
    }

    private static String mimeOf(String path) {
        String p = path.toLowerCase(Locale.ROOT);
        if (p.endsWith(".html") || p.endsWith(".htm")) return "text/html";
        if (p.endsWith(".js")) return "application/javascript";
        if (p.endsWith(".css")) return "text/css";
        if (p.endsWith(".json")) return "application/json";
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".jpg") || p.endsWith(".jpeg")) return "image/jpeg";
        if (p.endsWith(".svg")) return "image/svg+xml";
        if (p.endsWith(".woff2")) return "font/woff2";
        if (p.endsWith(".txt") || p.endsWith(".md")) return "text/plain";
        return "application/octet-stream";
    }

    // ------------------------------------------------------------------ geri tuşu / yaşam döngüsü

    @Override
    public void onBackPressed() {
        if (web == null) {
            super.onBackPressed();
            return;
        }
        // Arayüz açık paneli kapatır ('handled'), görüşme sırasında 'call' der;
        // yalnızca ana ekranda 'root' dönünce uygulama arka plana alınır.
        web.evaluateJavascript(
                "(function(){try{return (window.__yankiHandleBack&&window.__yankiHandleBack())||'root'}"
                        + "catch(e){return 'root'}})()",
                value -> {
                    String result = value == null ? "" : value.replace("\"", "").trim();
                    if ("root".equals(result)) moveTaskToBack(true);
                });
    }

    @Override
    protected void onDestroy() {
        try {
            stopService(new Intent(this, CallService.class));
        } catch (Exception ignored) {
        }
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
