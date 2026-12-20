package com.example.jarvis.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.content.ContextCompat

/**
 * FloatingBubbleService - System Alert Window service for floating overlay button.
 * Enables JARVIS to be summoned over any app via SYSTEM_ALERT_WINDOW permission.
 * Includes Mute/Pause and Stop buttons in the overlay.
 */
class FloatingBubbleService : Service() {

    private var windowManager: WindowManager? = null
    private var bubbleView: View? = null

    // UI references for Mute/Pause and Stop buttons
    private var btnMute: View? = null
    private var btnStop: View? = null

    override fun onCreate() {
        super.onCreate()
        setupFloatingBubble()
    }

    /** Set up the floating window */
    private fun setupFloatingBubble() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // Inflate the bubble layout
        val inflater = LayoutInflater.from(this)
        bubbleView = inflater.inflate(R.layout.bubble_layout, null)

        // Set up touch listener for dragging
        bubbleView?.setOnTouchListener { view, event ->
            // Handle bubble drag logic
            true
        }

        // Get references to action buttons
        btnMute = bubbleView?.findViewById(R.id.btn_mute)
        btnStop = bubbleView?.findViewById(R.id.btn_stop)

        // Set up Mute/Pause click
        btnMute?.setOnClickListener {
            // TODO: Mute/pause JARVIS
        }

        // Set up Stop click
        btnStop?.setOnClickListener {
            // Stop the service and remove the bubble
            stopSelf()
        }

        // Add the window type with SYSTEM_ALERT_WINDOW
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutType.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        // Set initial position (center screen)
        params.gravity = android.view.Gravity.TOP or android.view.Gravity.START
        params.x = 0f
        params.y = 0f

        windowManager?.addView(bubbleView, params)
    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        // Remove the floating view when service is destroyed
        windowManager?.removeView(bubbleView)
        bubbleView = null
    }
}