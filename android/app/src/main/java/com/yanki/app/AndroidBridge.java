package com.yanki.app;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Yankı — JavaScript köprüsü. Sayfada <code>window.YankiNative</code> adıyla görünür
 * (bkz. assets/web/js/android.js).
 *
 * Sunulan yetenekler:
 *   setCallActive(boolean)          görüşme başladı/bitti → ön plan servisini aç/kapat
 *   version()                       uygulama sürümü ("1.0.0 (Android)")
 *   toast(text)                     kısa bildirim
 *   saveFile(name, data, mime)      sohbette gelen dosyayı İndirilenler'e yaz
 *   readUri(contentUri)             seçilen dosyayı Base64 olarak sayfaya ver
 *
 * Not: Yöntemler WebView'ın köprü iş parçacığından çağrılır; bu yüzden arayüz
 * işlemleri runOnUiThread ile, dosya/ağ işlemleri kendi iş parçacığında yapılır.
 */
public class AndroidBridge {

    /** Uygulama sürümü — app/build.gradle.kts içindeki versionName ile aynı tutulur. */
    public static final String VERSION = "1.0.0";

    private final MainActivity act;

    AndroidBridge(MainActivity activity) {
        this.act = activity;
    }

    // ------------------------------------------------------------------ görüşme servisi

    @JavascriptInterface
    public void setCallActive(final boolean active) {
        act.runOnUiThread(() -> {
            try {
                if (active) {
                    Intent intent = new Intent(act, CallService.class);
                    intent.setAction(CallService.ACTION_START);
                    if (Build.VERSION.SDK_INT >= 26) {
                        act.startForegroundService(intent);
                    } else {
                        act.startService(intent);
                    }
                } else {
                    Intent intent = new Intent(act, CallService.class);
                    intent.setAction(CallService.ACTION_STOP);
                    act.startService(intent);
                }
            } catch (Exception ignored) {
                // Servis başlatılamazsa görüşme yine de çalışır; yalnızca arka plan
                // davranışı (ekran kapanınca sesin sürmesi) devre dışı kalır.
            }
        });
    }

    // ------------------------------------------------------------------ bilgi

    @JavascriptInterface
    public String version() {
        return VERSION + " (Android)";
    }

    @JavascriptInterface
    public void toast(final String text) {
        act.runOnUiThread(() -> {
            try {
                Toast.makeText(act, text, Toast.LENGTH_SHORT).show();
            } catch (Exception ignored) {
            }
        });
    }

    // ------------------------------------------------------------------ dosya indirme

    /**
     * Sayfadan gelen dosyayı (data: URL veya saf Base64) İndirilenler klasörüne yazar.
     * WebView'ın kendi indirme mekanizması blob: adreslerini desteklemediği için
     * sohbet eki indirmeleri bu yoldan geçer.
     */
    @JavascriptInterface
    public void saveFile(String name, String data, String mime) {
        final String fileName = sanitize(name);
        final String payload = data == null ? "" : data;
        final String mimeType = (mime == null || mime.isEmpty()) ? "application/octet-stream" : mime;
        new Thread(() -> saveFileBlocking(fileName, payload, mimeType)).start();
    }

    private void saveFileBlocking(String fileName, String payload, String mimeType) {
        String message;
        try {
            byte[] bytes = decodePayload(payload);
            if (Build.VERSION.SDK_INT >= 29) {
                message = saveToDownloads(fileName, bytes, mimeType);
            } else {
                message = saveLegacy(fileName, bytes);
            }
        } catch (Throwable t) {
            message = "Dosya kaydedilemedi: " + t.getMessage();
        }
        showToast(message, Toast.LENGTH_LONG);
    }

    /** "data:...;base64,XXXX" ya da düz Base64 metnini baytlara çevirir. */
    private static byte[] decodePayload(String payload) {
        String raw = payload;
        int comma = raw.indexOf(',');
        if (raw.startsWith("data:") && comma > 0) raw = raw.substring(comma + 1);
        return Base64.decode(raw, Base64.DEFAULT);
    }

    /** Android 10+: MediaStore.Downloads üzerinden — ek depolama izni gerekmez. */
    private String saveToDownloads(String fileName, byte[] bytes, String mimeType) throws Exception {
        ContentResolver resolver = act.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);     // yalnızca API 29+ yolunda çağrılır

        Uri target = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (target == null) throw new Exception("hedef açılamadı");

        try (OutputStream out = resolver.openOutputStream(target)) {
            if (out == null) throw new Exception("akış yok");
            out.write(bytes);
        }

        values.clear();
        values.put(MediaStore.MediaColumns.IS_PENDING, 0);
        resolver.update(target, values, null, null);
        return "İndirilenler/" + fileName + " kaydedildi";
    }

    /** Android 9 ve altı: doğrudan İndirilenler klasörü; olmazsa uygulamanın kendi klasörü. */
    private String saveLegacy(String fileName, byte[] bytes) {
        try {
            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (dir != null && !dir.exists()) dir.mkdirs();
            if (dir != null) {
                writeFile(new File(dir, fileName), bytes);
                return "İndirilenler/" + fileName + " kaydedildi";
            }
        } catch (Throwable ignored) {
            // izin yok ya da klasör yazılamıyor → aşağıdaki yedek yol
        }
        try {
            File dir = act.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir == null) throw new Exception("klasör yok");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, fileName);
            writeFile(file, bytes);
            return "Kaydedildi: " + file.getAbsolutePath();
        } catch (Throwable t) {
            return "Dosya kaydedilemedi: " + t.getMessage();
        }
    }

    private static void writeFile(File file, byte[] bytes) throws Exception {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
        }
    }

    private static String sanitize(String name) {
        String base = (name == null || name.trim().isEmpty()) ? "dosya" : name.trim();
        String clean = base.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (clean.length() > 120) {
            int dot = clean.lastIndexOf('.');
            String ext = dot > 0 ? clean.substring(dot) : "";
            clean = clean.substring(0, 120 - ext.length()) + ext;
        }
        return clean;
    }

    private void showToast(final String text, final int duration) {
        act.runOnUiThread(() -> {
            try {
                Toast.makeText(act, text, duration).show();
            } catch (Exception ignored) {
            }
        });
    }

    // ------------------------------------------------------------------ dosya okuma

    /**
     * Kullanıcının dosya seçiciden seçtiği içeriği (content://...) Base64 olarak döndürür.
     * Sayfa, sohbette ek olarak göndermek için kullanır. Hata durumunda boş metin döner.
     */
    @JavascriptInterface
    public String readUri(String uri) {
        if (uri == null || uri.isEmpty()) return "";
        InputStream in = null;
        try {
            in = act.getContentResolver().openInputStream(Uri.parse(uri));
            if (in == null) return "";
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = in.read(chunk)) > 0) {
                buffer.write(chunk, 0, read);
            }
            return Base64.encodeToString(buffer.toByteArray(), Base64.NO_WRAP);
        } catch (Throwable t) {
            return "";
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
