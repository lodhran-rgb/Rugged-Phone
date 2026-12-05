plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.rugged.label"
    compileSdk = 34
    defaultConfig { applicationId = "com.rugged.label"; minSdk = 26; targetSdk = 34; versionCode = 51; versionName = "5.1" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
