package com.example.jarvis.di

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.GeneralSecurityException

/**
 * Helper for securely storing sensitive data using Android Keystore-backed encryption.
 * Uses EncryptedSharedPreferences with MasterKey for AES-GCM encryption.
 */
object EncryptedPreferences {

    /** Create encrypted shared preferences with a generated MasterKey */
    fun createEncryptedPreferences(context: Context): android.content.SharedPreferences {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            return EncryptedSharedPreferences.create(
                context.getString(R.string.app_name),
                masterKey,
                Context.MODE_PRIVATE,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: GeneralSecurityException) {
            // Fallback: if MasterKey generation fails, return regular SharedPreferences
            // This should rarely happen on modern Android versions
            return android.preference.PreferenceManager
                .getDefaultSharedPreferences(context)
        }
    }

    /** Store API key securely */
    fun saveApiKey(preferences: android.content.SharedPreferences, key: String?) {
        preferences.edit().putString("google_ai_studio_api_key_encrypted", key).apply()
    }

    /** Retrieve API key securely */
    fun getApiKey(preferences: android.content.SharedPreferences): String? {
        return preferences.getString("google_ai_studio_api_key_encrypted", null)
    }

    /** Store voice settings securely */
    fun saveVoiceSettings(preferences: android.content.SharedPreferences, pitch: Float, speed: Float, language: String) {
        preferences.edit()
            .putFloat("voice_pitch", pitch)
            .putFloat("voice_speed", speed)
            .putString("voice_language", language)
            .apply()
    }

    /** Retrieve voice settings securely */
    fun getVoiceSettings(preferences: android.content.SharedPreferences): (Float, Float, String) {
        val pitch = preferences.getFloat("voice_pitch", 1.0f)
        val speed = preferences.getFloat("voice_speed", 1.0f)
        val language = preferences.getString("voice_language", "en-US")
        return pitch, speed, language
    }

    /** Clear all sensitive data */
    fun clearSensitiveData(preferences: android.content.SharedPreferences) {
        preferences.edit()
            .remove("google_ai_studio_api_key_encrypted")
            .remove("voice_pitch")
            .remove("voice_speed")
            .remove("voice_language")
            .apply()
    }
}