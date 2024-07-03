plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
//    id("dagger.hilt.android.plugin")
}

android {
    namespace = "xyz.philei.ddnsupdater"
    compileSdk = 34

    defaultConfig {
        applicationId = "xyz.philei.ddnsupdater"
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Networking
    implementation(libs.retrofit) // Retrofit for network requests
    implementation(libs.okhttp) // OkHttp for HTTP client
    implementation(libs.logging.interceptor) // Logging interceptor for debugging network calls
    implementation(libs.converter.scalars) // Scalar converter for Retrofit (if needed)
    implementation(libs.converter.gson) // Gson converter for Retrofit (if using JSON)
    implementation(libs.minidns.hla) // MiniDNS library (assuming for DNS resolution)

    // AndroidX Core
    implementation(libs.androidx.core.ktx)
    // Kotlin extensions for AndroidX
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // Lifecycle runtime Kotlin extensions
    implementation(libs.androidx.activity.compose) // Activity integration with Compose

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom)) // Compose Bill of Materials
    implementation(libs.androidx.ui) // Core Compose UI
    implementation(libs.androidx.ui.graphics) // Compose graphics
    implementation(libs.androidx.ui.tooling.preview) // Compose preview tooling
    implementation(libs.androidx.material3) // Material Design 3 for Compose
    implementation(libs.androidx.navigation.compose) // Jetpack Compose Navigation
    implementation(libs.androidx.lifecycle.viewmodel.compose) // ViewModel integration with Compose
    implementation(libs.androidx.ui.text.google.fonts) // Google Fonts for Compose

    // Persistence (Room)
    implementation(libs.androidx.room.ktx) // Kotlin extensions for Room
    implementation(libs.androidx.room.runtime) // Room persistence library
    kapt(libs.androidx.room.compiler) // Room annotation processor

    // DataStore
    implementation(libs.androidx.datastore.preferences) // Preferences DataStore library

    // Dependency Injection (Hilt)
    implementation("com.google.dagger:hilt-android:2.51.1") // Hilt for Android dependency injection
    kapt("com.google.dagger:hilt-android-compiler:2.51.1") // Hilt annotation processor
    kapt("androidx.hilt:hilt-compiler:1.2.0") // Hilt compiler for AndroidX

    // Testing
    testImplementation(libs.junit) // JUnit for unit testing
    androidTestImplementation(libs.androidx.junit) // AndroidX JUnit for instrumented testing
    androidTestImplementation(libs.androidx.espresso.core) // Espresso for UI testing
    androidTestImplementation(platform(libs.androidx.compose.bom)) // Compose BOM for instrumented testing
    androidTestImplementation(libs.androidx.ui.test.junit4) // Compose UI testing with JUnit4
    debugImplementation(libs.androidx.ui.tooling) // Compose UI tooling for debugging
    debugImplementation(libs.androidx.ui.test.manifest) // Compose UI test manifest

    /*
    // Dependency Injection (Hilt)
    implementation(libs.hilt.android) // Hilt for Android dependency injection
    kapt(libs.hilt.android.compiler) // Hilt annotation processor
    kapt(libs.androidx.hilt.compiler) // Hilt compiler for AndroidX
    implementation(libs.androidx.hilt.navigation.compose) // Hilt integration with Jetpack Compose Navigation

    // Persistence (Room)
    implementation(libs.androidx.room.ktx) // Kotlin extensions for Room
    implementation(libs.androidx.room.runtime) // Room persistence library
    kapt(libs.androidx.room.compiler) // Room annotation processor

    // DataStore
    implementation(libs.androidx.datastore.preferences) // Preferences DataStore library

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom)) // Compose Bill of Materials
    implementation(libs.androidx.ui) // Core Compose UI
    implementation(libs.androidx.ui.graphics) // Compose graphics
    implementation(libs.androidx.ui.tooling.preview) // Compose preview tooling
    implementation(libs.androidx.material3) // Material Design 3 for Compose
    implementation(libs.androidx.navigation.compose) // Jetpack Compose Navigation
    implementation(libs.androidx.lifecycle.viewmodel.compose) // ViewModel integration with Compose
    implementation(libs.androidx.ui.text.google.fonts) // Google Fonts for Compose

    // AndroidX Core
    implementation(libs.androidx.core.ktx) // Kotlin extensions for AndroidX
    implementation(libs.androidx.lifecycle.runtime.ktx) // Lifecycle runtime Kotlin extensions
    implementation(libs.androidx.activity.compose) // Activity integration with Compose
    implementation(libs.androidx.material) // Material Design components (if needed)

    // Testing
    testImplementation(libs.junit) // JUnit for unit testing
    androidTestImplementation(libs.androidx.junit) // AndroidX JUnit for instrumented testing
    androidTestImplementation(libs.androidx.espresso.core) // Espresso for UI testing
    androidTestImplementation(platform(libs.androidx.compose.bom)) // Compose BOM for instrumented testing
    androidTestImplementation(libs.androidx.ui.test.junit4) // Compose UI testing with JUnit4
    debugImplementation(libs.androidx.ui.tooling) // Compose UI tooling for debugging
    debugImplementation(libs.androidx.ui.test.manifest) // Compose UI test manifest
     */
}

kapt {
    correctErrorTypes = true
}

// hilt {
//    enableAggregatingTask = true
// }
