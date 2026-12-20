package com.example.jarvis

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelChildren

@HiltAndroidApp
class JarvisApplication : Application() {

    // Application-level coroutine scope for initialization
    private val initScope = CoroutineScope(Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        // Initialize any application-wide components here
        // e.g., dependency injection setup, database creation, etc.
    }

    // Clean up scope on application termination
    override fun onTermination() {
        super.onTermination()
        cancelChildren()
    }
}