plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "de.topfsecret.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "de.topfsecret.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 26
        versionName = "1.0.26"
    }

    flavorDimensions += "edition"
    productFlavors {
        create("customer") {
            dimension = "edition"
            applicationId = "de.topfsecret.app"
            manifestPlaceholders["appLabel"] = "Topf Secret"
            buildConfigField("boolean", "ADMIN_ONLY", "false")
        }
        create("admin") {
            dimension = "edition"
            applicationId = "de.topfsecret.admin"
            manifestPlaceholders["appLabel"] = "Topf Secret ADMIN"
            buildConfigField("boolean", "ADMIN_ONLY", "true")
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("ANDROID_KEYSTORE_PATH") ?: "release-key.jks")
            storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("ANDROID_KEY_ALIAS")
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.activity:activity-compose:1.12.0")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    implementation("com.google.android.gms:play-services-nearby:19.5.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    kapt("androidx.room:room-compiler:$roomVersion")
    kapt("org.jetbrains.kotlin:kotlin-metadata-jvm:2.4.0")

    testImplementation("junit:junit:4.13.2")
}
