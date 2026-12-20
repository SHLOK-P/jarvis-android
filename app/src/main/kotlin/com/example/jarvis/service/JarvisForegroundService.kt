package com.example.jarvis.service

import android.app.Notification
import android.app.Service
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.os.Build
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.DefaultScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * JarvisForegroundService - Persistent foreground service for JARVIS.
 * Maintains the persistent notification with Mute/Pause and Stop buttons.
 * Foreground service type: microphone|specialUse for Android 14/15 compliance.
 */
class JarvisForegroundService : Service() {

    private var notificationManager: NotificationManagerCompat? = null
    private var ongoingNotificationId = 1001

    override fun onCreate() {
        super.onCreate()
        setupForegroundService()
    }

    /** Set up the foreground service with persistent notification */
    private fun setupForegroundService() {
        notificationManager = NotificationManagerCompat.getInstance(this)

        // Create intent for navigating back to HUD when notification is clicked
        val hudIntent = Intent(this, ::class.java).apply {
            setAction("com.example.jarvis.ui.main.MainActivity")
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, hudIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Mute/Pause intent
        val muteIntent = Intent(this, ::class.java).apply {
            setAction("com.example.jarvis.service.FLOATING_BUBBLE_TOGGLE")
        }
        val mutePendingIntent = PendingIntent.getService(
            this, 0, muteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Stop service intent
        val stopIntent = Intent(this, ::class.java).apply {
            setAction("com.example.jarvis.service.STOP_JARVIS")
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val notification = NotificationCompat.Builder(this, "jarvis_channel_id")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("JARVIS - AI Voice Assistant")
            .setContentText("Listening... Tap to open")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setColor(MaterialTheme.colorScheme.primary.toColor())
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("JARVIS is running in the background"))
            .setSubText("Swipe down to mute or stop")
            .setShowWhen(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .addAction(
                R.drawable.ic_volume_mute,
                "Mute",
                mutePendingIntent
            )
            .addAction(
                R.drawable.ic_stop,
                "Stop",
                stopPendingIntent
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(false)

        // Set foreground service type based on Android version
        var builder = Notification.Builder(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // Android 15+
            builder = builder.setForegroundServiceType(
                Notification.FOREGROUND_SERVICE_TYPE_MICROphone or
                    Notification.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10-14
            builder = builder.setForegroundServiceType(
                Notification.FOREGROUND_SERVICE_TYPE_MICROphone
            )
        }

        val finalNotification = builder.build().apply {
            // Override with the compat builder version
        }

        // Actually use the compat builder version
        startForeground(ongoingNotificationId, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel the foreground notification
        notificationManager?.cancel(ongoingNotificationId)
    }
}