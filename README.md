<div align="center">

<img src="assets/banner.png" alt="Yankı — 5 haneli oda koduyla eşler arası sesli sohbet" width="820">

**5 haneli oda koduyla, eşler arası (P2P) çalışan sesli sohbet.**

Ses, mesajlar ve dosyalar doğrudan karşı tarafa gider; kaydedilmez, sunucuda saklanmaz.

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)
[![Sürüm](https://img.shields.io/badge/sürüm-1.0.0-6EBB30)](CHANGELOG.md)
[![Lisans: MIT](https://img.shields.io/badge/lisans-MIT-6EBB30)](LICENSE)
[![Platform](https://img.shields.io/badge/Windows%2010%20%2F%2011-x64%20%C2%B7%20x86%20%C2%B7%20ARM64-1f1f1f)](#windows-masaüstü)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20%C2%B7%20APK-3DDC84?logo=android&logoColor=white)](#android-mobil)

[Windows](#windows-masaüstü) · [Android](#android-mobil) · [Ekran görüntüleri](#ekran-görüntüleri) · [Kaynaktan derle](#kaynaktan-derleme) · [Değişiklikler](CHANGELOG.md)

</div>

---

## İndir ve çalıştır

Aynı uygulamanın iki sürümü var; ikisi birbiriyle görüşebilir (ortak ağ kimliği).

### Windows (masaüstü)

1. En son sürümün ZIP'ini indir: [`releases/v1.0.0/Yanki-PC-v1.0.0.zip`](releases/v1.0.0/) (ya da GitHub Releases).
2. Bir klasöre çıkar (ör. `C:\Yankı\`) ve `Yankı.exe` dosyasına çift tıkla.
3. **Oda Oluştur** ile 5 haneli bir kod üret, arkadaşına kodu ver; o da **Odaya Katıl** ile aynı kodu girsin.

### Android (mobil)

1. [`releases/v1.0.0/Yanki-Android-v1.0.0.apk`](releases/v1.0.0/) dosyasını telefona indir.
2. Dosyaya dokun; Android "bilinmeyen kaynaklardan yüklemeye izin ver" derse izin ver ve kur.
3. İlk açılışta **mikrofon iznini** onayla. Görüşme sırasında bildirimde "Görüşme sürüyor" görünür
   (ekran kapansa da ses sürer), sohbette gelen dosyalar **İndirilenler** klasörüne kaydedilir.

Kaynak kod: [`android/`](android/) — Gradle projesi, `com.yanki.app`, Android 7.0+ (API 24), hedef API 34,
bağımlılık yok. Derleme adımları: [`android/README.md`](android/README.md).

> `Yankı.exe` tek başına yeterlidir: arayüz, logo ve WebView2 bileşenleri exe'nin içine gömülüdür.
> WebView2 Runtime eksikse uygulama bunu söyler ve Microsoft'un resmi kurulum bağlantısını açar
> (Windows 11 ve güncel Windows 10'da genellikle zaten kuruludur).
> Exe imzasız olduğu için ilk çalıştırmada SmartScreen uyarısı çıkabilir: **Ek bilgi → Yine de çalıştır**.

| | |
| --- | --- |
| **Sürüm** | 1.0.0 ([değişiklikler](CHANGELOG.md)) |
| **Platform** | Windows 10 / 11 (x64, x86, ARM64) · Android 7.0+ |
| **Çalışma zamanı** | Windows: .NET Framework 4.8 + WebView2 Runtime · Android: sistem WebView |
| **Paketler** | [`Yanki-PC-v1.0.0.zip`](releases/v1.0.0/) · [`Yanki-Android-v1.0.0.apk`](releases/v1.0.0/) |
| **Lisans** | MIT — telif: FurkanDev07 ([`LICENSE`](LICENSE)); gömülü PeerJS bileşeni de MIT ([`js/vendor/PEERJS-LICENSE.txt`](js/vendor/PEERJS-LICENSE.txt)) |

## Ekran görüntüleri

<div align="center">
<img src="assets/tour.png" alt="Yankı: ana ekran, görüşme, sohbet ve ayarlar" width="900">
</div>

| | |
| --- | --- |
| ![Ana ekran](assets/screenshots/window/01-ana-ekran.png) **Ana ekran** — tek tıkla oda kur ya da koda katıl | ![Görüşme](assets/screenshots/window/04-gorusme.png) **Görüşme** — kişi kartları, canlı mikrofon ölçeri, gecikme/P2P durumu |
| ![Sohbet](assets/screenshots/window/05-sohbet.png) **Sohbet** — metin, emoji/GIF, dosya gönderimi ve önizleme | ![Ayarlar](assets/screenshots/window/06-ayarlar.png) **Ayarlar** — profil, mikrofon/hoparlör, gürültü ve yankı engelleme |

Daha fazlası `assets/screenshots/` klasöründe (pencere çerçeveli görüntüler `window/` altında,
ham ekran görüntüleri doğrudan klasörde): oda oluşturma, odaya katılma, emoji seçici, TURN/GIF ayarları
ve bağlantı koptu ekranı.

### Android

<div align="center">
<img src="assets/screenshots/mobile/01-ana-ekran.png" alt="Android — ana ekran" width="200">
<img src="assets/screenshots/mobile/04-gorusme.png" alt="Android — görüşme" width="200">
<img src="assets/screenshots/mobile/05-sohbet.png" alt="Android — sohbet" width="200">
<img src="assets/screenshots/mobile/02-ayarlar.png" alt="Android — ayarlar" width="200">
</div>

Android'de arayüz aynıdır; yalnızca masaüstüne özgü ayarlar (açılışta başlatma, tepsi, kısayol, oyun içi
gösterge, uzaktan kontrol) görünmez. `assets/screenshots/mobile/` altında ana ekran, ayarlar, odaya katılma,
görüşme ve sohbet kareleri var.

> Ekran görüntüleri uygulamanın gerçek arayüzünden alındı; demo veriler (isimler, mesajlar, cihaz adları)
> ve sahte bir masaüstü kabuğu/oturum katmanı kullanıldı — gerçek bir görüşme yapılmadı. Android kareleri
> de aynı arayüzün 390×844 mobil görünümüdür (Android köprüsü `YankiNative` taklit edilerek).

## Özellikler

- **Sesli sohbet:** 5 haneli oda kodu, en fazla 6 kişi, Opus 48 kbps + FEC, susunca veri gönderilmez (`usedtx`)
- **Sohbet:** metin balonları, emoji ve GIF seçici (Giphy anahtarı isteğe bağlı), dosya gönderimi
  (tek dosya en fazla 1 GB, 9 KB'lık dilimlerle), gelen dosyalar için önizleme penceresi
- **Profil:** ad, kullanıcı adı (yalnızca kendine görünür), profil fotoğrafı
- **Ses denetimi:** mikrofon/hoparlör seçimi, ses düzeyleri, gürültü engelleme, yankı engelleme,
  otomatik kazanç, kendini dinleme, canlı giriş ölçeri
- **Oyun içi gösterge:** hedef programı seç, oyunun üstünde "kim konuşuyor" göstergesini gör
- **Uzaktan kontrol:** arkadaşının ekranını görme ve onayıyla fare/klavye denetimi
- **Masaüstü entegrasyonu:** tepsi simgesi, bildirimler, `Ctrl+Shift+M` mikrofon kısayolu, tek örnek kilidi,
  Windows açılışında başlatma
- **Taşınabilir mod:** `portable.txt` exe'nin yanındaysa tüm veriler `data\` klasöründe kalır

## Taşınabilir mod

`portable.txt` dosyası `Yankı.exe` ile aynı klasörde durduğu sürece uygulama **taşınabilir modda** çalışır:

- Ayarlar, profil, sohbet verileri ve WebView2 profili `%LocalAppData%\Yankı\` yerine
  **exe'nin yanındaki `data\` klasöründe** tutulur (`data\WebView2`, `data\settings.ini`, `data\runtime`).
- Windows açılışında otomatik başlatma kayıt defterine yazılmaz; bu seçenek taşınabilir modda devre dışıdır.
- Klasörü (exe + `data\`) başka bir bilgisayara kopyalayınca ayarlar da birlikte gider.

`portable.txt` dosyasını silersen uygulama normal moda döner ve verileri `%LocalAppData%\Yankı\` altında tutar.
Exe'nin bulunduğu klasöre yazma izni yoksa (ör. `Program Files`) uygulama sessizce normal moda düşer.

## Depo düzeni

```
Yanki.csproj               Tek proje dosyası (net48, WinForms, WinExe) — gömme eşlemesi burada
Properties/AssemblyInfo.cs Derleme bilgileri (ürün/ad: Yankı, 1.0.0.0)
app.ico                    Uygulama simgesi (16-256 px)
app.manifest               DPI farkındalığı, uzun yol desteği, asInvoker
index.html                 Arayüz iskeleti
style.css                  Koyu tema
js/                        Arayüz mantığı (app, audio, config, devices, host, overlay,
                           peer, profile, programs, room, settings)
js/vendor/                 PeerJS (MIT) ve lisans metni
assets/                    Logo.svg, Logo.png, banner.png, tour.png
assets/screenshots/        Ekran görüntüleri (window/ = pencere çerçeveli)
Yanki/                     C# kaynakları (WinForms + WebView2 kabuğu)
  Program.cs               Giriş noktası, tek örnek kilidi, --version / --autostart
  AppPaths.cs              Veri klasörleri + taşınabilir mod algılama
  MainForm.cs              Ana pencere, tepsi simgesi, WebView2 köprüsü
  HostSettings.cs          settings.ini + otomatik başlatma kaydı
  LegacyMigration.cs       MC Sohbet -> Yankı veri/ayar taşıma
  WebAssets.cs             Gömülü arayüzü https://fksohbet.example/ altından sunar
  EmbeddedAssemblies.cs    Gömülü WebView2 derlemelerini ve native yükleyiciyi çıkarır
  WebViewRuntime.cs        WebView2 Runtime denetimi
  Overlay*.cs              Oyun içi "kim konuşuyor" göstergesi
  RemoteDesktop.cs, RemoteControlForm.cs, ProgramList.cs, TargetFinder.cs, GameDetector.cs
                           Uzaktan kontrol ve hedef program seçimi
  Native.cs, WindowPlacement.cs, ProgramInfo.cs
native/{x64,x86,arm64}/WebView2Loader.dll         Gömülen native yükleyiciler
third_party/webview2/Microsoft.Web.WebView2.*.dll Gömülen WebView2 yönetilen derlemeleri
android/                   Android sürümü (Gradle projesi, com.yanki.app)
  app/src/main/java/com/yanki/app/   MainActivity, CallService, AndroidBridge
  app/src/main/assets/web/ Arayüzün kopyası (index.html, css/, js/, assets/)
  app/src/main/res/        Simgeler, strings.xml (Yankı), themes/colors
releases/v1.0.0/           Hazır paketler (Yanki-PC-v1.0.0.zip, Yanki-Android-v1.0.0.apk)
.github/workflows/         ci.yml (derleme) · release.yml (etiket -> GitHub Release)
.github/ISSUE_TEMPLATE/    Hata bildirimi ve özellik isteği formları
CHANGELOG.md               Sürüm notları
portable.txt               Taşınabilir mod işareti
```

Gömme eşlemesi `Yanki.csproj` içindedir: kök dosyalar `LogicalName` ile `web/...` altına,
`assets/Logo.*` → `web/assets/Logo.*`, `native/<mimari>/WebView2Loader.dll` →
`native.<mimari>.WebView2Loader.dll`, `third_party/webview2/*.dll` → `dep.*.dll` adıyla exe'ye girer.

## Kaynaktan derleme

```bash
git clone https://github.com/FurkanDev07/Yanki.git
cd Yanki
dotnet build Yanki.csproj -c Release
# çıktı: bin/Release/net48/Yankı.exe
```

- Gerekli: .NET SDK 8 veya üzeri (net48 hedefi için `Microsoft.NETFramework.ReferenceAssemblies`
  paketi NuGet'ten otomatik indirilir). Windows'ta Visual Studio 2022 ile de açılabilir.
- Derleme çıktısındaki `Microsoft.Web.WebView2.*.dll` dosyaları yalnızca derleme kolaylığı içindir;
  aynı DLL'ler exe'ye gömülü olduğu için **çalışma anında yanlarında bulunmaları gerekmez.**
- Sürüm numarası `Properties/AssemblyInfo.cs` içindedir (`Yankı.exe --version` çıktısını da bu belirler).

### Android

```bash
cd android
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease    # imzalanmamış sürüm APK'sı
```

JDK 17 + Android SDK 34 gerekir (platform ve build-tools). Ayrıntılar, imzalama adımları ve arayüz
kopyasını yenileme: [`android/README.md`](android/README.md).

## Yeni sürüm yayınlama

```bash
# 1) Properties/AssemblyInfo.cs içindeki sürümü yükselt, CHANGELOG.md'ye satır ekle
# 2) Etiketle ve gönder
git tag v1.0.1
git push origin v1.0.1
```

`release.yml` etiketi görünce Windows'ta derler, `Yanki-PC-v1.0.1.zip` paketini üretir
(`Yankı.exe` + `LICENSE` + `README.md` + `portable.txt`) ve GitHub Release'e ekler.
Elle yayınlamak istersen derledikten sonra aynı 4 dosyayı `releases/vX.Y.Z/` altına koyup depoya ekle.

## Teknik notlar

- **Ağ kimliği:** Oda kodları PeerJS genel sunucusunda `fksohbet-v1-<kod>` kimliğiyle yayınlanır
  (`js/config.js` → `APP_ID: 'fksohbet'`, `PEER_PREFIX: 'fksohbet-v1-'`). Bu bilinçli olarak değiştirilmedi:
  Yankı, FK Sohbet ile aynı ağ kimliğini kullandığı için **eski FK Sohbet kurulu bilgisayarlarla karşılıklı
  görüşme çalışmaya devam eder.** Aynı sebeple gömülü arayüzün sanal kaynağı `https://fksohbet.example`
  ve yerel ayar anahtarı `fksohbet.settings.v1` olarak kalmıştır; bu adres yalnızca uygulama içinde gömülü
  dosyaları sunmak için kullanılır, internete çıkmaz.
- **Uygulama adı:** Görünen ve iç ad her yerde "Yankı": pencere başlığı, tepsi ipucu, bildirimler, hakkında
  satırı, derleme bilgileri/ürün adı ve exe dosya adı (`Yankı.exe`). Kaynak dosya/klasör adları ASCII güvenli
  kalır (`Yanki.csproj`, `Yanki/` klasörü); C# ad alanı `Yankı`.
- **Simge ve logo:** `app.ico` ve `assets/Logo.svg`/`assets/Logo.png` aynı tasarımdan üretildi. Pencere/tepsi
  simgesi çalışma anında `Icon.ExtractAssociatedIcon(exe)` ile okunur; simgeyi değiştirmek için yeniden
  derlemek yeterlidir.
- **Veri klasörleri:** Normal mod `%LocalAppData%\Yankı\`, taşınabilir mod `<exe klasörü>\data\`.
  Alt klasörler: `WebView2\` (tarayıcı profili), `settings.ini`, `window.dat`, `runtime\`.
- **Tek örnek:** `Local\Yanki.SingleInstance.v1` mutex'i; ikinci kez açılırsa mevcut pencere öne gelir.
- **Komut satırı:** `--autostart` (sessiz başlar), `--version` (sürüm yazar),
  `--overlay-selftest <çıktı-dizini>` ve `--overlay-test-game [windowed] [başlık]` (oyun içi gösterge testleri).
- **Geliştirici modu:** `YANKI_DEVTOOLS=1` ortam değişkeni WebView2 geliştirici araçlarını açar.
- **Android kabuğu:** Arayüz APK'nın içindeki `assets/web/` ağacından `https://yanki.local` sanal
  adresiyle sunulur (`MainActivity`), JS köprüsü `window.YankiNative`'tir (`AndroidBridge`), görüşme
  sırasında `CallService` ön plan servisi çalışır (bildirim + wakelock + iletişim ses modu). Masaüstüne
  özgü ayarlar `assets/web/js/android.js` tarafından gizlenir; geri tuşu `window.__yankiHandleBack` ile
  çalışır. Android'de uzaktan kontrol, oyun içi gösterge, kısayol, tepsi ve otomatik başlatma yoktur.
- **Gizlilik:** Ses, mesaj ve dosyalar WebRTC ile doğrudan karşı tarafa gider. Eşleşme için PeerJS'in genel
  sunucusu (yalnızca sinyalleşme), NAT geçişi için STUN kullanılır; isteğe bağlı TURN sunucusunu sen eklersin.
  Giphy'ye yalnızca GIF aradığında bağlanılır.

## Katkı

Hata bildirimi ve öneriler için [issue formları](.github/ISSUE_TEMPLATE/) hazır. Kod katkısı için:
depoyu çatalla, `main` dışında bir dal aç, `dotnet build Yanki.csproj -c Release`, `node --check js/*.js`
ve (Android'e dokunduysan) `cd android && ./gradlew :app:assembleDebug` kontrollerini çalıştır,
PR açarken şablonu doldur.

## Lisans

MIT — ayrıntılar için [`LICENSE`](LICENSE). Gömülü PeerJS bileşeni: MIT,
[`js/vendor/PEERJS-LICENSE.txt`](js/vendor/PEERJS-LICENSE.txt).
