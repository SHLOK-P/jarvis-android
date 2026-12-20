package com.example.jarvis.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * JarvisNotificationListenerService - Reads incoming notifications aloud and prepares quick replies.
 * Requires user permission and enabling in Settings > Notifications.
 */
class JarvisNotificationListenerService : NotificationListenerService() {

    // Tag for logging
    private val TAG = "JarvisNotificationListenerService"

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Called when a notification is posted
        val key = sbn.key
        val packageName = sbn.packageName
        val title = sbn.title
        val text = sbn.extras.getCharSequence(NotificationListenerServiceCompat EXTRA_TEXT)

        Log.d(TAG, "New notification from: $packageName")
        Log.d(TAG, "Title: $title, Text: $text")

        // Could announce notification to user
        // announceNotification("$packageName: $title - $text")
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // Called when a notification is removed
        Log.d(TAG, "Notification removed: ${sbn.key}")
    }

    /** Get the text content from a notification */
    fun getNotificationText(sbn: StatusBarNotification): String? {
        return sbn.extras.getCharSequence("android.text")?.toString()
    }

    /** Get the notification title */
    fun getNotificationTitle(sbn: StatusBarNotification): String? {
        return sbn.title
    }

    /** Get the notification package */
    fun getNotificationPackage(sbn: StatusBarNotification): String? {
        return sbn.packageName
    }

    /** Announce notification to user via speech */
    fun announceNotification(text: String?) {
        Log.i("JARVIS Notification", "New notification: $text")
        // Could integrate with TextToSpeech here
    }
}