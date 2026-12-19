import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    androidTarget {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    // Bilgisayarda pencere olarak açmak için (emülatörden çok daha az RAM kullanır; kamera analizi yok):
    //   ./gradlew :composeApp:run
    jvm("desktop")

    // iOS uygulaması bu framework'ü kullanır (iosApp/ klasörü). Kamera ve MediaPipe
    // iOS tarafında Swift ile yazıldı (iosApp/iosApp/PoseCamera.swift).
    listOf(iosArm64(), iosSimulatorArm64()).forEach { hedef ->
        hedef.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.navigation.compose)
            // Sistem "geri" hareketini yakalamak için (antrenmandan yanlışlıkla çıkmayı önler)
            implementation(libs.compose.ui.backhandler)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.camerax.camera2)
            implementation(libs.camerax.lifecycle)
            implementation(libs.camerax.view)
            implementation(libs.mediapipe.tasks.vision)
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
            }
        }
        val desktopTest by getting {
            dependencies { implementation(kotlin("test")) }
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// Play Store imzası (yükleme anahtarı). Şifreler depoya GİRMEZ:
//  - Bilgisayarda: proje kökünde keystore.properties dosyası (örnek: keystore.properties.example)
//  - GitHub Actions'ta: FORMFIT_KEYSTORE_* gizli değişkenleri
// İkisi de yoksa release derlemesi imzasız çıkar (yine de derlenir).
val imza = Properties().apply {
    val dosya = rootProject.file("keystore.properties")
    if (dosya.exists()) dosya.inputStream().use { load(it) }
    System.getenv("FORMFIT_KEYSTORE_FILE")?.let { setProperty("storeFile", it) }
    System.getenv("FORMFIT_KEYSTORE_PASSWORD")?.let { setProperty("storePassword", it) }
    System.getenv("FORMFIT_KEY_ALIAS")?.let { setProperty("keyAlias", it) }
    System.getenv("FORMFIT_KEY_PASSWORD")?.let { setProperty("keyPassword", it) }
}
val imzaVar = listOf("storeFile", "storePassword", "keyAlias", "keyPassword").all { !imza.getProperty(it).isNullOrBlank() }

android {
    namespace = "com.ranaaclskn.formfit"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ranaaclskn.formfit"
        minSdk = 26
        targetSdk = 36
        // Play'e her yüklemede versionCode bir artmalı. CI'da -PversionCode=... ile verilebilir.
        versionCode = (findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = "1.0.0"
    }
    signingConfigs {
        if (imzaVar) {
            create("upload") {
                storeFile = rootProject.file(imza.getProperty("storeFile"))
                storePassword = imza.getProperty("storePassword")
                keyAlias = imza.getProperty("keyAlias")
                keyPassword = imza.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        getByName("release") {
            // Küçültme (R8) kapalı: MediaPipe yerel kütüphaneleri yansımayla çalışıyor,
            // gerçek telefonda test edilmeden açmak çökme riski taşır.
            isMinifyEnabled = false
            if (imzaVar) signingConfig = signingConfigs.getByName("upload")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // MediaPipe modeli sıkıştırılmadan paketlenmeli
    androidResources {
        noCompress += "task"
    }
}

compose.desktop {
    application {
        mainClass = "com.ranaaclskn.formfit.MainKt"
        nativeDistributions {
            packageName = "FormFit"
            packageVersion = "1.0.0"
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.ranaaclskn.formfit.resources"
}
