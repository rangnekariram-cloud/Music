plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.music"

    // YAHAN CHANGE KIYA HAI: compileSdk ko 36 kar diya
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.music"
        minSdk = 24

        // targetSdk ko bhi 36 kar sakte ho, ye safe hai
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // --- MEDIA & NOTIFICATION ---
    implementation("androidx.media:media:1.7.0")

    // --- GLIDE (Corrected Group ID) ---
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // --- UNIT TESTING ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}