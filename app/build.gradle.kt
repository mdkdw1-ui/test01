plugins {
id("com.android.application")
id("org.jetbrains.kotlin.android")
}

android {
namespace = "com.example.test01"
compileSdk = 34

defaultConfig {
applicationId = "com.example.test01"
minSdk = 24
targetSdk = 34
versionCode = 5
versionName = "1.04"
}

signingConfigs {
create("release") {
val ks = System.getenv("KEYSTORE_FILE")
val ksPw = System.getenv("KEYSTORE_PASSWORD")
val alias = System.getenv("KEY_ALIAS")
val keyPw = System.getenv("KEY_PASSWORD")
if (!ks.isNullOrBlank() && !ksPw.isNullOrBlank() && !alias.isNullOrBlank() && !keyPw.isNullOrBlank()) {
storeFile = file(ks)
storePassword = ksPw
keyAlias = alias
keyPassword = keyPw
}
}
}

buildTypes {
release {
isMinifyEnabled = false
proguardFiles(
getDefaultProguardFile("proguard-android-optimize.txt"),
"proguard-rules.pro"
)
signingConfig = signingConfigs.getByName("release")
}
}

compileOptions {
sourceCompatibility = JavaVersion.VERSION_17
targetCompatibility = JavaVersion.VERSION_17
}
kotlinOptions {
jvmTarget = "17"
}
}

dependencies {
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.11.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}
