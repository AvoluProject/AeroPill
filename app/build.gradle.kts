plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// A stable development key is supplied by GitHub Actions secrets.
// When it is absent, Gradle falls back to its normal debug signing key.
val persistentDebugKeystore = file("aerowind-debug.keystore")
val persistentDebugPassword = providers.environmentVariable("AEROWIND_STORE_PASSWORD").orNull

android {
    namespace = "com.avolu.aeropill"

    buildFeatures {
        buildConfig = true
    }
    compileSdk = 35

    defaultConfig {
        applicationId = "com.avolu.aeropill"
        minSdk = 24
        targetSdk = 34
        versionCode = 200
        versionName = "2.0.0"
        testInstrumentationRunner = "android.test.InstrumentationTestRunner"
    }

    signingConfigs {
        create("persistentDebug") {
            storeFile = persistentDebugKeystore
            storePassword = persistentDebugPassword
            keyAlias = "aerowind-upload"
            keyPassword = persistentDebugPassword
            storeType = "JKS"
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            if (persistentDebugKeystore.exists() && !persistentDebugPassword.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("persistentDebug")
            }
        }
        release {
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

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = false
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
