plugins {
    id("com.android.application")
    kotlin("android")
    // ❌ quitamos kotlin("kapt") porque está tirando el error
}

android {
    namespace = "com.uninorte.clienteapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.uninorte.clienteapp"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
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
    // Android básicos
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity-ktx:1.9.2")
    implementation("androidx.fragment:fragment-ktx:1.8.3")

    // Retrofit (esto sí podemos dejar)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Room (solo runtime, SIN compiler y SIN kapt todavía)
    implementation("androidx.room:room-runtime:2.6.1")
    // ❌ NO pongas: kapt("androidx.room:room-compiler:2.6.1")

    // WorkManager
    implementation("androidx.work:work-runtime:2.9.1")

    dependencies {
        implementation("androidx.core:core-ktx:1.13.1")
        implementation("androidx.appcompat:appcompat:1.7.0")
        implementation("com.google.android.material:material:1.12.0")

        // Retrofit
        implementation("com.squareup.retrofit2:retrofit:2.11.0")
        implementation("com.squareup.retrofit2:converter-gson:2.11.0")

        // OkHttp logging
        implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

        // WorkManager
        implementation("androidx.work:work-runtime-ktx:2.9.1")

    }

}
