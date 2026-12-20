package com.example.jarvis.ui.main

import com.example.jarvis.data.ConversationMessage
import com.example.jarvis.data.JarvisRoomDatabase
import com.example.jarvis.data.JarvisDataStore
import com.example.jarvis.data.ConversationMessageDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Main ViewModel for the JARVIS HUD application.
 * Manages state for: API connection, voice settings, conversation history,
 * and background service state.
 */
class MainViewModel(
    private val jarvisDataStore: JarvisDataStore,
    private val roomDatabase: JarvisRoomDatabase
) : ObservableViewModel() {

    // DataStore preferences
    private val _wakeName = MutableStateFlow(jarvisDataStore.loadWakeName())
    val wakeName: StateFlow<String> = _wakeName.asStateFlow()

    private val _replyLanguage = MutableStateFlow(jarvisDataStore.loadReplyLanguage())
    val replyLanguage: StateFlow<String> = _replyLanguage.asStateFlow()

    private val _responseVerbosity = MutableStateFlow(jarvisDataStore.loadResponseVerbosity())
    val responseVerbosity: StateFlow<String> = _responseVerbosity.asStateFlow()

    // API key from DataStore
    private val _apiKey = jarvisDataStore.loadApiKey().takeIf { it.isNotEmpty() }
    val apiKey: StateFlow<String?> = _apiKey.asStateFlow()

    // Voice settings
    private val _voiceSettings = jarvisDataStore.loadVoiceSettings()
    val voiceSettings: StateFlow<VoiceSettings> = _voiceSettings.asStateFlow()

    // Conversation history from Room
    private val _conversationMessages = roomDatabase.conversationMessageDao().getAll()
    val conversationMessages: Flow<List<ConversationMessage>> = _conversationMessages

    // Service state
    private val _serviceState = MutableStateFlow("Idle")
    val serviceState: StateFlow<String> = _serviceState.asStateFlow()

    // UI state
    private val _hudVisibility = MutableStateFlow(true)
    val hudVisibility: StateFlow<Boolean> = _hudVisibility.asStateFlow()

    initScope.launch {
        // Monitor API key changes and update service if needed
        apiKey.collect { key ->
            updateServiceState(key != null)
        }
    }

    /** Update service state based on API key availability */
    private fun updateServiceState(hasKey: Boolean) {
        val newState = if (hasKey) "Listening" else "Idle"
        if (_serviceState.value != newState) {
            _serviceState.value = newState
        }
    }

    /** Update wake name */
    fun updateWakeName(newName: String) {
        _wakeName.value = newName
        jarvisDataStore.saveWakeName(newName)
    }

    /** Update reply language */
    fun updateReplyLanguage(newLanguage: String) {
        _replyLanguage.value = newLanguage
        jarvisDataStore.saveReplyLanguage(newLanguage)
    }

    /** Update response verbosity */
    fun updateResponseVerbosity(newVerbosity: String) {
        _responseVerbosity.value = newVerbosity
        jarvisDataStore.saveResponseVerbosity(newVerbosity)
    }

    /** Add a message to conversation history */
    suspend fun addMessage(role: String, content: String) {
        withContext(Dispatchers.IO) {
            val message = ConversationMessage(role = role, content = content)
            roomDatabase.conversationMessageDao().insert(message)
        }
    }

    /** Clear conversation history */
    suspend fun clearConversationHistory() {
        withContext(Dispatchers.IO) {
            roomDatabase.conversationMessageDao().clearAll()
        }
    }

    /** Get last message */
    suspend fun getLastMessage(): ConversationMessage? {
        return withContext(Dispatchers.IO) {
            roomDatabase.conversationMessageDao().getLast()
        }
    }

    /** Check if we can proceed without API key (offline mode) */
    fun canOperateWithoutKey(): Boolean = true

    /** Get current session summary */
    fun getSessionSummary(): String {
        return "JARVIS Session\n" +
            "Wake Name: ${wakeName.value}\n" +
            "Language: ${replyLanguage.value}\n" +
            "Verbosity: ${responseVerbosity.value}\n" +
            "API Connected: ${apiKey.value != null}"
    }
}

/**
 * Base ViewModel with observable capabilities.
 * Provides a clean pattern for UI to observe state changes.
 */
abstract class ObservableViewModel {
    // Base class for all ViewModels in the app
    // Can add lifecycle-aware observable patterns here
}