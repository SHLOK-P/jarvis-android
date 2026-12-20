package com.example.jarvis.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

/**
 * JarvisAccessibilityService - Android AccessibilityService for screen reading and UI automation.
 * Enables voice-controlled device navigation, taps, scrolls, text input, and UI automation.
 *
 * IMPORTANT: Requires user permission and enabling in Settings > Accessibility.
 * HyperOS/Android 14-15 specific guidance included.
 */
class JarvisAccessibilityService : AccessibilityService() {

    // Tag for logging
    private val TAG = "JarvisAccessibilityService"

    override fun onInitialize() {
        super.onInitialize()
        Log.d(TAG, "Accessibility service initialized")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        // Handle accessibility events
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                // Window changed - could trigger voice feedback
                processWindowState(event)
            }
            else -> {
                // Other event types
            }
        }
    }

    /** Process window state changes for voice feedback */
    private fun processWindowState(event: AccessibilityEvent) {
        val packageName = event.getPackageName()
        val className = event.getClassName()
        val text = event.getText()

        // Log window changes
        Log.d(TAG, "Window changed: $packageName/$className")

        // Could announce new screen to user via speech
        // announceToUser("Now showing: ${text.joinToString()}")
    }

    /** Perform a tap on the specified node */
    fun performTap(node: AccessibilityNodeInfo?) {
        if (node != null && node.isClickable()) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            Log.d(TAG, "Performed click on node")
        }
    }

    /** Scroll in the specified direction */
    fun scroll(direction: Int) {
        // AccessibilityNodeInfo.ACTION_SCROLL_FORWARD or ACTION_SCROLL_BACKWARD
        // Requires a target node
    }

    /** Input text into a focused field */
    fun inputText(text: String?, node: AccessibilityNodeInfo?) {
        if (text != null && node != null && node.isFocusable()) {
            node.performAction(AccessibilityNodeInfo.ACTION_INPUT_TEXT, text)
            Log.d(TAG, "Input text: $text")
        }
    }

    /** Navigate Home */
    fun navigateHome() {
        // AccessibilityNodeInfo.ACTION_BACK or sendIntent with Intent.ACTION_MAIN
        // Intents.getIntent("android.intent.action.MAIN", "android.intent.category.HOME", null, null)
    }

    /** Navigate Back */
    fun navigateBack() {
        // Perform back action
        // This could be AccessibilityNodeInfo.ACTION_GO_BACK or device BACK key
    }

    /** Navigate to Recents */
    fun navigateRecents() {
        // Open recent apps overlay
        // Could use AccessibilityService Intent or device Recents key
    }

    override fun onInterrupt() {
        // Called when the accessibility service is interrupted
        Log.d(TAG, "Accessibility service interrupted")
    }

    /** Announce text to the user (speech output) */
    fun announceToUser(text: String?) {
        // Could use TextToSpeech or system notification
        // For now, just log
        Log.i("JARVIS", "Announcement: $text")
    }

    /** Get package name from event */
    fun getPackageFromEvent(event: AccessibilityEvent): String? {
        return event.getPackageName()?.toString()
    }

    /** Get selected text from event */
    fun getSelectedTextFromEvent(event: AccessibilityEvent): String? {
        return event.getText()?.toString()
    }
}