plugins {
    id("com.android.application")
}

android {
    namespace = "com.yanki.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.yanki.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        // Arayüz Türkçe; başka dil kaynağı yok.
        resourceConfigurations += listOf("tr")
    }

    buildTypes {
        release {
            isMinifyEnabled = false          // kaynak küçük; ProGuard'a gerek yok
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        // Lint ayrı bir iş olarak çalıştırılır (./gradlew :app:lint); sürüm APK'sının
        // derlenmesini engellemesin.
        checkReleaseBuilds = false
        abortOnError = false
    }

    // Arayüz dosyaları (index.html, js/, css/, assets/) APK'nın içine olduğu gibi girer.
    androidResources {
        noCompress += listOf("html", "js", "css", "svg", "txt", "md")
    }
}

dependencies {
    // Bağımlılık yok: uygulama yalnızca Android platform API'leri ve WebView kullanır.
}
