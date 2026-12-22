plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.wifilens.app"
    compileSdk = 35

    fun resolveAdConfig(key: String, testFallback: String): String {
        val fromProp = project.findProperty(key)?.toString()?.trim()
        if (!fromProp.isNullOrEmpty()) return fromProp
        val fromEnv = System.getenv(key)?.trim()
        if (!fromEnv.isNullOrEmpty()) return fromEnv
        return testFallback
    }

    val testAdMobAppId = "ca-app-pub-3940256099942544~3347511713"
    val testBannerUnitId = "ca-app-pub-3940256099942544/6300978111"
    val testRewardedUnitId = "ca-app-pub-3940256099942544/5224354917"
    val testRewardedInterstitialUnitId = "ca-app-pub-3940256099942544/5354046379"

    defaultConfig {
        applicationId = "com.wifilens.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Default to Google official test IDs; override via Gradle properties or env vars for release
        manifestPlaceholders["admobAppId"] = testAdMobAppId
        buildConfigField("String", "ADMOB_BANNER_UNIT_ID", "\"$testBannerUnitId\"")
        buildConfigField("String", "ADMOB_REWARDED_UNIT_ID", "\"$testRewardedUnitId\"")
        buildConfigField("String", "ADMOB_REWARDED_INTERSTITIAL_UNIT_ID", "\"$testRewardedInterstitialUnitId\"")
        buildConfigField("Boolean", "ADMOB_USE_TEST_ADS", "true")
    }

    val keystorePath = System.getenv("KEYSTORE_PATH")
    val keystorePassword = System.getenv("KEYSTORE_PASSWORD")
    val keyAlias = System.getenv("KEY_ALIAS")
    val keyPassword = System.getenv("KEY_PASSWORD")
    val hasReleaseSigning = !keystorePath.isNullOrBlank() &&
        !keystorePassword.isNullOrBlank() &&
        !keyAlias.isNullOrBlank() &&
        !keyPassword.isNullOrBlank() &&
        file(keystorePath).exists()

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = keystorePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
        }
        release {
            val prodAppId = resolveAdConfig("ADMOB_APP_ID", testAdMobAppId)
            val prodBanner = resolveAdConfig("ADMOB_BANNER_UNIT_ID", testBannerUnitId)
            val prodRewarded = resolveAdConfig("ADMOB_REWARDED_UNIT_ID", testRewardedUnitId)
            val prodRewardedInterstitial = resolveAdConfig("ADMOB_REWARDED_INTERSTITIAL_UNIT_ID", testRewardedInterstitialUnitId)
            val usingTestAds = prodAppId == testAdMobAppId
            manifestPlaceholders["admobAppId"] = prodAppId
            buildConfigField("String", "ADMOB_BANNER_UNIT_ID", "\"$prodBanner\"")
            buildConfigField("String", "ADMOB_REWARDED_UNIT_ID", "\"$prodRewarded\"")
            buildConfigField("String", "ADMOB_REWARDED_INTERSTITIAL_UNIT_ID", "\"$prodRewardedInterstitial\"")
            buildConfigField("Boolean", "ADMOB_USE_TEST_ADS", usingTestAds.toString())
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.google.play.services.ads)
    implementation(libs.google.ump)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
