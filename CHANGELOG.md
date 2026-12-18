# Değişiklik günlüğü

Bu proje [Anlamsal Sürümleme](https://semver.org/lang/tr/) kullanır: `MAJOR.MINOR.PATCH`.

## [1.0.0] — 2026-12-18

İlk herkese açık sürüm.

### Eklendi
- 5 haneli oda koduyla eşler arası (P2P) sesli sohbet; oda en fazla 6 kişi
- **Android sürümü** (`android/`, `com.yanki.app`): aynı arayüz WebView içinde; mikrofon izni,
  ön plan servisi (bildirim + wakelock, ekran kapalıyken ses sürer), sohbet eklerini İndirilenler'e
  kaydetme, donanım geri tuşu, masaüstüne özgü ayarların gizlenmesi; imzalı APK
  (`releases/v1.0.0/Yanki-Android-v1.0.0.apk`)
- Yankı/WebView2 masaüstü kabuğu: tepsi simgesi, tek örnek kilidi, otomatik başlatma
- Sohbet: metin, emoji/GIF (Giphy anahtarı isteğe bağlı), dosya gönderimi (tek dosya en fazla 1 GB),
  gelen dosyalar için önizleme penceresi
- Profil: ad, kullanıcı adı (yalnızca kendine görünür), profil fotoğrafı
- Oyun içi gösterge: hedef program seçimi, "kim konuşuyor" göstergesi (Overlay*)
- Uzaktan kontrol: arkadaşının ekranını görme ve izinle fare/klavye denetimi
- Ayarlar: mikrofon/hoparlör seçimi, ses düzeyleri, gürültü/yankı engelleme, kendi sesini dinleme,
  isteğe bağlı TURN sunucusu
- **Taşınabilir mod**: `portable.txt` exe'nin yanındaysa tüm veriler `data\` altında tutulur
- Yeni uygulama adı ve logosu (**Yankı**), uygulama simgesi (16–256 px)
- MIT lisansı, README, ekran görüntüleri, CI ve release iş akışları

### Değişti
- Proje **FK Sohbet**'ten **Yankı** adına taşındı (pencere, tepsi, bildirimler, ürün bilgisi, exe adı)
- Arayüzdeki JS ad alanı `window.FK` → `window.YN`
- Kaynak ağacı GitHub düzenine göre sadeleştirildi (`js/`, `assets/`, `Yanki/`, `native/`, `third_party/`)
- Gömülü logo, verilen yeni vektör logoyla değiştirildi; eski emoji-destekli logo kaldırıldı

### Korundu (bilinçli)
- Ağ kimliği: `APP_ID = 'fksohbet'`, `PEER_PREFIX = 'fksohbet-v1-'`, sanal kaynak `https://fksohbet.example`
  ve `fksohbet.settings.v1` anahtarı — **eski FK Sohbet kurulu bilgisayarlarla görüşme çalışmaya devam eder**
- Aynı ağ kimliği Android sürümünde de kullanılır: **telefon ↔ bilgisayar görüşmesi çalışır**

### Düzeltildi
- `CoreWebView2ProcessFailedKind` ve `CoreWebView2PermissionKind` karşılaştırmalarındaki enum/`int`
  karışıklığı (derleme hatası)
- WebView2 derleme başvuruları artık `HintPath` ile depodaki DLL'lere bakar
- WebView2 derlemeleri gömülü olduğu hâlde çıktı klasörüne kopyalanmıyordu; başvuru ayarı netleştirildi

[1.0.0]: https://github.com/FurkanDev07/Yanki/releases/tag/v1.0.0
