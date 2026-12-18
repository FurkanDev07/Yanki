# Yankı 1.0.0

## Windows (masaüstü)

`Yanki-PC-v1.0.0.zip` içeriği: `Yankı.exe`, `LICENSE`, `README.md`, `portable.txt`.

Kurulum yok: ZIP'i bir klasöre çıkar, `Yankı.exe` dosyasına çift tıkla.
Taşınabilir mod için `portable.txt` dosyasını exe'nin yanında bırak (silersen veriler
`%LocalAppData%\Yankı\` altına yazılır).

## Android (mobil)

`Yanki-Android-v1.0.0.apk` — imzalı, kuruluma hazır tek dosya (8,3 MB).

- Uygulama kimliği `com.yanki.app`, görünen ad **Yankı**, sürüm 1.0.0 (versionCode 1).
- Android 7.0 (API 24) ve üzeri; hedef API 34. Bağımlılık yok.
- APK'yı telefona kopyala, dosyaya dokun, "bilinmeyen kaynaklara izin ver" dersen kurulur.
- İlk açılışta mikrofon iznini onayla; görüşme sırasında bildirimde "Görüşme sürüyor" görünür.
- Kaynak kod: [`android/`](../../android/) klasörü (Gradle projesi).

> APK bu sürümde **geliştirme/deneme anahtarıyla** imzalandı (sertifika: `CN=FurkanDev07`).
> Play Store'a yüklemek için kendi anahtarınla imzalaman gerekir — adımlar `android/README.md` içinde.

Ağ kimliği masaüstüyle aynıdır (`fksohbet-v1-`), bu yüzden **Android ↔ Windows görüşmesi çalışır**.

## Doğrulama

`SHA256SUMS.txt` içindeki özetlerle indirdiğin dosyaları karşılaştırabilirsin:

```powershell
Get-FileHash .\Yankı.exe -Algorithm SHA256
Get-FileHash .\Yanki-Android-v1.0.0.apk -Algorithm SHA256
```
