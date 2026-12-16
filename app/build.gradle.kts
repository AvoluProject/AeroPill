plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace="dev.duofold"
    compileSdk=35
    defaultConfig { applicationId="com.avolu.aeroshift"; minSdk=34; targetSdk=35; versionCode=100; versionName="1.0.0" }
    buildFeatures { aidl=true; buildConfig=true }
    compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget="17" }
}
dependencies {
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
