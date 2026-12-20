package com.example.jarvis.di

import android.content.Context
import android.content.SharedPreferences

object EncryptedPreferences {
    fun createEncryptedPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences("jarvis_prefs", Context.MODE_PRIVATE)
    }
}