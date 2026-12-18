# Yankı — Android

Masaüstü sürümün arayüzünün aynısı, Android'de WebView içinde çalışır. Ayrı bir kod tabanı yoktur:
`app/src/main/assets/web/` altındaki arayüz, deponun kökündeki `index.html`, `js/`, `style.css` ve
`assets/Logo.*` dosyalarının kopyasıdır; tek fark Android'e özgü `js/android.js` dosyasıdır.

| | |
| --- | --- |
| **Uygulama kimliği** | `com.yanki.app` |
| **Görünen ad** | Yankı |
| **Sürüm** | 1.0.0 (versionCode 1) |
| **Android** | 7.0 (API 24) ve üzeri · hedef API 34 |
| **Bağımlılık** | Yok — yalnızca Android platform API'leri (AndroidX bileşeni kullanılmaz) |
| **İzinler** | İnternet, mikrofon, ses ayarları, Bluetooth, ön plan servisi, bildirim, (Android 9 ve altı) depolama |

## İndir ve kur

Hazır APK: [`releases/v1.0.0/Yanki-Android-v1.0.0.apk`](../releases/v1.0.0/) (imzalı).

1. APK'yı telefona kopyala (ya da doğrudan indir).
2. Dosyaya dokun → Android "bilinmeyen kaynaklardan yüklemeye izin ver" derse izin ver.
3. Kurulumdan sonra **Yankı** simgesine dokun, ilk açılışta mikrofon iznini onayla.
4. **Oda Oluştur** ile 5 haneli kodu üret ya da arkadaşının koduyla **Odaya Katıl**.
   Masaüstü (Yankı.exe) ile aynı ağ kimliğini kullandığı için telefon ↔ bilgisayar görüşmesi çalışır.

> Telefon ile bilgisayar arasında ses doğrudan (P2P) gider; eşleşme için PeerJS'in genel sunucusu
> yalnızca sinyalleşme amacıyla kullanılır. Sunucuya ses kaydedilmez.

## Nasıl çalışır

- `MainActivity` bir `WebView` açar ve `https://yanki.local/index.html` adresine gider. Bu alan adı ağa
  çıkmaz: `shouldInterceptRequest` istekleri APK içindeki `assets/web/` ağacından karşılar. Sayfa gerçek
  bir origin'e sahip olduğu için `localStorage`, `getUserMedia` ve WebRTC sorunsuz çalışır.
- `AndroidBridge` (`window.YankiNative`) sayfaya dört yetenek verir:
  `setCallActive()` (ön plan servisi), `version()`, `toast()`, `saveFile()` / `readUri()`
  (sohbet eklerini İndirilenler'e kaydetme, seçilen dosyayı okuma).
- `CallService` görüşme sırasında ön plan servisi olarak çalışır: sürekli bildirim, kısmi wakelock ve
  sesin iletişim moduna alınması (ekran kapansa da ses sürer).
- `assets/web/js/android.js` masaüstüne özgü ayarları gizler, indirmeleri köprüye yönlendirir,
  donanım geri tuşunu yönetir (`window.__yankiHandleBack`).

## Depo düzeni

```
android/
├─ settings.gradle.kts            Kök proje + :app modülü
├─ build.gradle.kts               Android Gradle Eklentisi 8.5.2 (apply false)
├─ gradle.properties              Bellek, AndroidX bayrakları
├─ gradlew / gradlew.bat          Gradle 8.7 sarmalayıcısı
└─ app/
   ├─ build.gradle.kts            namespace/applicationId com.yanki.app, minSdk 24, targetSdk 34
   ├─ proguard-rules.pro          JS köprüsü koruma kuralları
   └─ src/main/
      ├─ AndroidManifest.xml      Etkinlik, servis, izinler
      ├─ java/com/yanki/app/
      │  ├─ MainActivity.java     WebView kabuğu, varlık servisi, izinler, geri tuşu
      │  ├─ CallService.java      Görüşme sırasında ön plan servisi
      │  └─ AndroidBridge.java    window.YankiNative köprüsü
      ├─ res/
      │  ├─ values/               strings (Yankı, bildirim metinleri), colors, themes
      │  ├─ mipmap-*/ic_launcher.png   Uygulama simgesi (48–192 px, Yankı logosu)
      │  └─ drawable-*/ic_stat.png     Bildirim küçük simgesi (24–96 px)
      └─ assets/web/              Arayüz: index.html, css/style.css, js/*, js/vendor/*, assets/Logo.*
```

## Kaynaktan derleme

Gerekenler: **JDK 17** ve **Android SDK 34** (`platforms;android-34`, `build-tools;34.0.0`).
Android Studio'da `android/` klasörünü açmak da yeterlidir.

```bash
cd android
export ANDROID_HOME=$HOME/Android/Sdk          # Android SDK konumu
./gradlew :app:assembleDebug                   # → app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease                 # → app/build/outputs/apk/release/app-release-unsigned.apk
```

Hata ayıklama derlemesi (`applicationIdSuffix = ".debug"`, yani `com.yanki.app.debug`) telefona
doğrudan kurulabilir; `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

### Sürüm APK'sını imzalama

Depoda imzalama anahtarı **tutmuyoruz**. Kendi anahtarınla imzalamak için:

```bash
keytool -genkeypair -v -keystore yanki-release.jks -storetype PKCS12 \
  -alias yanki -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=FurkanDev07, OU=Yanki, O=Yanki, L=Konya, C=TR"

$ANDROID_HOME/build-tools/34.0.0/zipalign -p -f 4 \
  app/build/outputs/apk/release/app-release-unsigned.apk aligned.apk

$ANDROID_HOME/build-tools/34.0.0/apksigner sign \
  --ks yanki-release.jks --ks-key-alias yanki \
  --out Yanki-Android-v1.0.0.apk aligned.apk
```

Anahtarı ve parolasını kaybetme: sonraki sürümleri aynı anahtarla imzalaman gerekir, aksi hâlde
Android güncellemeyi reddeder (kaldırıp yeniden kurmak gerekir).

> `releases/v1.0.0/` klasöründeki APK, bu talimattaki yöntemle **geliştirme/deneme anahtarıyla**
> imzalanmıştır (sertifika: `CN=FurkanDev07`). Play Store'a yükleme için kendi anahtarınla imzala.

## Arayüzü güncelleme

Masaüstü arayüzü değiştiğinde kopyayı yenile:

```bash
cp ../index.html              app/src/main/assets/web/index.html
cp ../style.css               app/src/main/assets/web/css/style.css
cp ../js/*.js                 app/src/main/assets/web/js/
cp ../js/vendor/peerjs.min.js ../js/vendor/PEERJS-LICENSE.txt app/src/main/assets/web/js/vendor/
cp ../assets/Logo.svg ../assets/Logo.png app/src/main/assets/web/assets/
```

`index.html` içinde `js/app.js` satırından sonra `<script src="js/android.js"></script>` satırının
kaldığından emin ol (mobil uyarlamalar bu dosyada).

## Teknik notlar

- **Ağ kimliği masaüstüyle ortak:** `js/config.js` içindeki `APP_ID: 'fksohbet'` ve
  `PEER_PREFIX: 'fksohbet-v1-'` bilinçli olarak değiştirilmedi; böylece Android ↔ Windows görüşmesi
  çalışır. Ayar anahtarları da (`fksohbet.settings.v1`, `fksohbet.emojis.recent`) aynı bırakıldı —
  bunlar yalnızca cihazın kendi deposunda tutulur.
- **Android'e özgü adlar:** etkinlik/servis/köprü sınıfları `com.yanki.app`, JS köprüsü `YankiNative`,
  sanal origin `https://yanki.local`, bildirim kanalı `yanki_call`, wakelock etiketi `Yanki::Call`.
- **Dosya indirme:** WebView `blob:` indirmelerini desteklemediği için `android.js`
  `HTMLAnchorElement.click` çağrısını yakalar ve içeriği `YankiNative.saveFile()` ile
  İndirilenler klasörüne yazar (Android 10+ `MediaStore.Downloads`).
- **Gizlilik:** `usesCleartextTraffic="false"`; sayfa yalnızca APK içindeki varlıkları görür
  (`allowFileAccess=false`, `allowContentAccess=false`). Kamera istekleri reddedilir.
- **Ön plan servisi:** `foregroundServiceType="microphone|mediaPlayback"`; görüşme ekranı açıkken
  çalışır, görüşme bitince `startForegroundService`/`stopSelf` ile kapanır.
