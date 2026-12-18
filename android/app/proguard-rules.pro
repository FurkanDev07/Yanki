# Yankı — ProGuard/R8 kuralları (release derlemesinde küçültme kapalı olduğu için
# bu dosya yalnızca ileride açılırsa gerekli olan kuralları içerir).

# JavaScript köprüsü: @JavascriptInterface taşıyan yöntemler korunmalı.
-keepclassmembers class com.yanki.app.AndroidBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.yanki.app.AndroidBridge { *; }

# Etkinlik ve servis adları manifestten çağrılır.
-keep class com.yanki.app.MainActivity { *; }
-keep class com.yanki.app.CallService { *; }
