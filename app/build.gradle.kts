import java.util.Properties
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val version = Properties().apply { rootProject.file("version.properties").inputStream().use { load(it) } }
val keyPath = System.getenv("SIGNING_KEYSTORE_PATH")
android {
    namespace = "com.alsistemas.uaiteclados"
    compileSdk = 36
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "com.alsistemas.uaiteclados"
        minSdk = 26
        targetSdk = 36
        versionCode = 41
        versionName = "0.1.0-alpha.41"
        require(versionCode == version.getProperty("versionCode").toInt() &&
                versionName == version.getProperty("versionName")) {
            "Versões divergentes entre app/build.gradle.kts e version.properties"
        }
    }
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true
        }
    }
    signingConfigs {
        if (!keyPath.isNullOrBlank()) create("permanent") {
            storeFile = file(keyPath)
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
    buildTypes { release { signingConfig = signingConfigs.findByName("permanent"); isMinifyEnabled = false } }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation("com.darkrockstudios:symspellkt:3.4.0")
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303") // real JSON parser for JVM tests only
}
