package com.example.jarvis.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object JarvisDataStore {
    private val wakeNameFlow = MutableStateFlow("JARVIS")
    private val replyLanguageFlow = MutableStateFlow("en")

    fun loadWakeName(): String = wakeNameFlow.value
    fun loadReplyLanguage(): String = replyLanguageFlow.value
    fun wakeName(): StateFlow<String> = wakeNameFlow
    fun replyLanguage(): StateFlow<String> = replyLanguageFlow
}