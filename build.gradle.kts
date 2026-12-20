plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
    id("com.google.gms.google-services")
    // Hilt Android Extensions (or keep manual DI if preferred)
}

android {
    namespace = "com.example.jarvis"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.jarvis"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.2"
    }

    kotlinOptions {
        jvmTarget = "1.8"
        freeCompilerOptions {
            // Inline all inlineable functions to avoid "can only be inline inside kotlinc" issues
            inlineValues = true
        }
    }

    sourceSets.main {
        java.srcDirs = ["src/main/java"]
        res.srcDirs = ["src/main/res"]
        assets.srcDirs = ["src/main/assets"]

        // Compose compiler
        val composeMainList = listOf("androidx.compose.ui:ui", "androidx.compose.material3:material3", "androidx.compose.runtime:runtime-stable", "androidx.compose.ui:ui-tooling-preview")
        kotlin.compileTask.extra["compose.main"] = composeMainList
    }

    // GemBox integration for Gemini Live (WebSocket)
    dependencies {
        // AndroidX
        implementation("androidx.core:core-ktx:1.16.0")
        implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.0")
        implementation("androidx.activity:activity-ktx:1.8.0")
        implementation("androidx.annotation:annotation:1.7.0")

        // Material 3 UI
        implementation("androidx.material:material:1.11.0")

        // Coroutines
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

        // Retrofit with OkHttp (for Gemini Live WebSocket)
        implementation("com.squareup.retrofit2:retrofit:2.11.0")
        implementation("com.squareup.okhttp3:okhttp:4.12.0")
        implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

        // Gemini / Google AI
        implementation("com.google.ai.generativeai:google-generativeai:0.8.0")

        // Room (local database)
        implementation("androidx.room:room-ktx:2.6.1")
        implementation("androidx.room:room-rxjava2:2.6.1")
        kapt("androidx.room:room-compiler:2.6.1")

        // DataStore (preferences)
        implementation("androidx.datastore:datastore-preferences:1.1.1")

        // EncryptedSharedPreferences (alternative)
        implementation("androidx.security:security-crypto:1.2.0")

        // Splash screen support
        implementation("androidx.core:core-splashscreen:1.0.1")

        // Glide / Coil for image loading (if needed)
        // implementation("com.github.bumptech.glide:glide:4.16.0")

        // Hilt DI (optional - commented out for lightweight manual DI)
        // implementation("com.google.dagger:hilt-android:2.48")
        // kapt("com.google.dagger:hilt-android-compiler:2.48")

        // Testing
        testImplementation("junit:junit:4.13.2")
        androidTestImplementation("androidx.test.ext:junit:1.1.5")
        androidTestImplementation("androidx.test.espresso:espresso-core:3.6.0")
    }
}