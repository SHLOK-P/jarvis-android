package com.example.jarvis.ui.main

import androidx.lifecycle.ViewModel
import com.example.jarvis.data.JarvisDataStore
import com.example.jarvis.data.JarvisRoomDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(
    private val jarvisDataStore: JarvisDataStore? = null,
    private val roomDatabase: JarvisRoomDatabase? = null
) : ViewModel() {
    private val _wakeName = MutableStateFlow(jarvisDataStore?.loadWakeName() ?: "JARVIS")
    val wakeName: StateFlow<String> = _wakeName

    private val _replyLanguage = MutableStateFlow(jarvisDataStore?.loadReplyLanguage() ?: "en")
    val replyLanguage: StateFlow<String> = _replyLanguage
}