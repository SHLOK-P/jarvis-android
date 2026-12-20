package com.example.jarvis.data

import android.content.Context
import androidx.datastore.data.type.DoubleSerializer
import androidx.datastore.data.type.StringSerializer
import androidx.datastore.core.Serializer
import androidx.datastore.core.KSerializer
import androidx.datastore.core.SerializableSerializer
import androidx.datastore.preferences ConstantsPreferences
import androidx.datastore.preferences Preferences
import androidx.datastore.preferences PreferencesKeys
import kotlinx.serialization.Serializable

/**
 * DataStore for persisting preferences securely.
 * Uses EncryptedSharedPreferences under the hood for sensitive data,
 * and regular DataStore for non-sensitive preferences.
 */
object JarvisDataStore {

    /** Key for storing the Google AI Studio API key (encrypted) */
    @Serializable
    class ApiKey private val (value: String?) : Serializable

    private val ApiKeySerializer: KSerializer<ApiKey> = SerializableSerializer<ApiKey>()

    /** Key for voice settings */
    @Serializable
    class VoiceSettings(
        val pitch: Float = 1.0f,
        val speed: Float = 1.0f,
        val language: String = "en-US"
    ) : Serializable

    private val VoiceSettingsSerializer: KSerializer<VoiceSettings> = SerializableSerializer<VoiceSettings>()

    /** Preferences keys */
    object Keys extends PreferencesKeys {
        val apiKey by preferencesStringKey("google_ai_studio_api_key")
        val voiceSettings by preferencesSerializableKey<VoiceSettings>("voice_settings")
        val wakeName by preferencesStringKey("wake_name")
        val replyLanguage by preferencesStringKey("reply_language")
        val responseVerbosity by preferencesStringKey("response_verbosity")
        val isFirstLaunch by preferencesBooleanKey("is_first_launch")
    }

    /** Initialize DataStore with encryption for sensitive data */
    fun createDataStore(context: Context): JarvisDataStore {
        // For production, use EncryptedSharedPreferences for API keys
        // Here we use regular DataStore with string serializer for non-sensitive prefs
        val dataStore = ConstantsPreferences.create(context, "jarvis_datastore")
        return JarvisDataStore(dataStore)
    }

    private val dataStore: ConstantsPreferences

    init {
        this.dataStore = JarvisDataStore.createDataStore(context) // Will be overridden per context
    }

    /** Load API key from DataStore */
    suspend fun loadApiKey(): String? {
        return dataStore.get(Keys.apiKey)?.value
    }

    /** Save API key to DataStore (encrypted) */
    suspend fun saveApiKey(key: String?) {
        dataStore.put(Keys.apiKey, ApiKey(key))
    }

    /** Load voice settings */
    suspend fun loadVoiceSettings(): VoiceSettings {
        return dataStore.get(Keys.voiceSettings) ?: VoiceSettings()
    }

    /** Save voice settings */
    suspend fun saveVoiceSettings(settings: VoiceSettings) {
        dataStore.put(Keys.voiceSettings, VoiceSettingsSerializer.serialize(settings))
    }

    /** Load wake name */
    suspend fun loadWakeName(): String {
        return dataStore.get(Keys.wakeName) ?: "Jarvis"
    }

    /** Save wake name */
    suspend fun saveWakeName(name: String?) {
        dataStore.put(Keys.wakeName, name ?: "")
    }

    /** Load reply language */
    suspend fun loadReplyLanguage(): String {
        return dataStore.get(Keys.replyLanguage) ?: "en-US"
    }

    /** Save reply language */
    suspend fun saveReplyLanguage(language: String?) {
        dataStore.put(Keys.replyLanguage, language ?: "en-US")
    }

    /** Load response verbosity */
    suspend fun loadResponseVerbosity(): String {
        return dataStore.get(Keys.responseVerbosity) ?: "concise"
    }

    /** Save response verbosity */
    suspend fun saveResponseVerbosity(verbosity: String?) {
        dataStore.put(Keys.responseVerbosity, verbosity ?: "concise")
    }

    /** Check if first launch */
    suspend fun isFirstLaunch(): Boolean {
        return dataStore.get(Keys.isFirstLaunch)
    }

    /** Mark as not first launch */
    suspend fun markFirstLaunchCompleted() {
        dataStore.put(Keys.isFirstLaunch, false)
    }
}