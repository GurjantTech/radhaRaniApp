plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

// ── AdMob ──────────────────────────────────────────────────────────────
// Google's official TEST ids. Debug builds always use these, so testing never
// creates invalid traffic on your AdMob account.
val admobTestAppId = "ca-app-pub-3940256099942544~3347511713"
val admobTestAppOpenId = "ca-app-pub-3940256099942544/9257395921"
val admobTestNativeId = "ca-app-pub-3940256099942544/2247696110"
val admobTestInterstitialId = "ca-app-pub-3940256099942544/1033173712"
val admobTestRewardedId = "ca-app-pub-3940256099942544/5224354917"
val admobTestBannerId = "ca-app-pub-3940256099942544/9214589741"

// LIVE ids. Used only by release builds.
val admobLiveAppId = "ca-app-pub-2294761279203706~2453730255"

val admobLiveBannerId = "ca-app-pub-2294761279203706/2706981315"
val admobLiveInterstitialId = "ca-app-pub-2294761279203706/1567345376"
val admobLiveNativeId = "ca-app-pub-2294761279203706/7576164617"
val admobLiveAppOpenId = "ca-app-pub-2294761279203706/2515409629"
val admobLiveRewardedId = "ca-app-pub-2294761279203706/6263082941"

android {
    namespace = "com.radharani.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.radharani.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "YOUTUBE_API_KEY",
            "\"${project.properties["YOU_TUBE_API_KEY"]}\""
        )
        buildConfigField(
            "String",
            "YOUTUBE_CHANNEL_ID",
            "\"${project.properties["YOU_TUBE_CHANNEL_ID"]}\""
        )
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = admobTestAppId
            buildConfigField("String", "ADMOB_APP_OPEN_ID", "\"$admobTestAppOpenId\"")
            buildConfigField("String", "ADMOB_NATIVE_ID", "\"$admobTestNativeId\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$admobTestInterstitialId\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobTestRewardedId\"")
            buildConfigField("String", "ADMOB_BANNER_ID", "\"$admobTestBannerId\"")
        }
        release {
            manifestPlaceholders["admobAppId"] = admobLiveAppId
            buildConfigField("String", "ADMOB_APP_OPEN_ID", "\"$admobLiveAppOpenId\"")
            buildConfigField("String", "ADMOB_NATIVE_ID", "\"$admobLiveNativeId\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$admobLiveInterstitialId\"")
            buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobLiveRewardedId\"")
            buildConfigField("String", "ADMOB_BANNER_ID", "\"$admobLiveBannerId\"")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        jvmToolchain(17)
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.navigation.compose)


    implementation(libs.hilt.android)
    implementation(libs.androidx.material3)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    implementation(libs.androidx.work.runtime.ktx)

    // Firebase: Analytics (screen + action events) and Crashlytics
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

    // Ads: Google Mobile Ads (AdMob), consent (UMP), app-foreground detection for app open ads
    implementation("com.google.android.gms:play-services-ads:24.4.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
    implementation("androidx.lifecycle:lifecycle-process:2.10.0")

    // Google Play In-App Updates
    implementation("com.google.android.play:app-update-ktx:2.1.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation("io.coil-kt:coil-compose:2.5.0")
    implementation(libs.core)
    implementation(libs.androidx.core.splashscreen) // Or the latest version


}
