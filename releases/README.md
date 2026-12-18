# releases

Bu klasör, GitHub deposunda da bulunsun diye hazır (derlenmiş) paketleri tutar.
Her sürüm kendi alt klasöründedir: `releases/v1.0.0/`, `releases/v1.0.1/`, ...

## Paketler

| Dosya | Platform | Açıklama |
| --- | --- | --- |
| `Yankı.exe` (içinde `Yanki-PC-v1.0.0.zip`) | Windows 10/11 | Uygulama — tek dosya, kendi kendine yeterli |
| `Yanki-Android-v1.0.0.apk` | Android 7.0+ | İmzalı kurulum dosyası |
| `LICENSE` | — | MIT lisans metni |
| `README.md` | — | Kullanım ve derleme bilgileri |
| `portable.txt` | Windows | Taşınabilir mod işareti |

Windows ZIP'i dört dosyayı düz yerleşimle taşır: `Yankı.exe`, `LICENSE`, `README.md`, `portable.txt`.
Android sürümü tek dosyadır (APK); kaynağı `android/` klasöründedir.

`SHA256SUMS.txt` paketteki dosyaların SHA-256 özetlerini taşır.

## Yeni sürüm

1. Windows: `Properties/AssemblyInfo.cs`, Android: `android/app/build.gradle.kts` içindeki sürümü yükselt.
2. `CHANGELOG.md`'ye satır ekle.
3. `git tag v1.0.1 && git push origin v1.0.1` — `release.yml` Windows paketini üretip GitHub Release'e ekler
   (Android APK'sını yerelde derleyip aynı sürüme ekleyebilirsin).
4. ZIP/APK'yı `releases/v1.0.1/` altına koyup depoya ekle.
