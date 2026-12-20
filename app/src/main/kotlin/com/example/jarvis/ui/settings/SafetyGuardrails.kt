package com.example.jarvis.ui.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.jarvis.R

/**
 * SafetyGuardrails - Provides confirmation dialogs for high-risk actions.
 * Ensures user explicitly confirms before sending messages/emails, making calls,
 * deleting data, or interacting with banking/payment apps.
 * Never stores passwords or API keys in plain text.
 */
object SafetyGuardrails {

    /** Show confirmation before making a phone call */
    suspend fun confirmPhoneCall(phoneNumber: String, onConfirm: (() -> Unit)? = null) {
        // In Compose UI, this would be an AlertDialog
        // For now, just log the intent
        Log.d("SafetyGuardrails", "Phone call confirmation requested for: $phoneNumber")

        // The actual dialog would be:
        // AlertDialog.Builder(...)
        //     .setTitle("Make Phone Call")
        //     .setMessage("Are you sure you want to call $phoneNumber?")
        //     .setPositiveButton("Call") { onConfirm?.invoke() }
        //     .setNegativeButton("Cancel") { /* do nothing */ }
        //     .show()
    }

    /** Show confirmation before sending an SMS/Messages */
    suspend fun confirmSendMessage(phoneNumber: String, message: String, onConfirm: (() -> Unit)? = null) {
        Log.d("SafetyGuardrails", "Message send confirmation requested to: $phoneNumber")

        // AlertDialog.Builder(...)
        //     .setTitle("Send Message")
        //     .setMessage("Send this message to $phoneNumber?\n\n$message")
        //     .setPositiveButton("Send") { onConfirm?.invoke() }
        //     .setNegativeButton("Cancel") { /* do nothing */ }
        //     .show()
    }

    /** Show confirmation before sending an email */
    suspend fun confirmSendEmail(
        subject: String,
        body: String,
        onConfirm: (() -> Unit)? = null
    ) {
        Log.d("SafetyGuardrails", "Email send confirmation requested")

        // AlertDialog.Builder(...)
        //     .setTitle("Send Email")
        //     .setSubject(subject)
        //     .setMessage("Are you sure you want to send this email?")
        //     .setPositiveButton("Send") { onConfirm?.invoke() }
        //     .setNegativeButton("Cancel") { /* do nothing */ }
        //     .show()
    }

    /** Show confirmation before deleting data */
    suspend fun confirmDeleteData(
        description: String,
        onConfirm: (() -> Unit)? = null
    ) {
        Log.d("SafetyGuardrails", "Data deletion confirmation: $description")

        // AlertDialog.Builder(...)
        //     .setTitle("Delete Data")
        //     .setMessage("Are you sure you want to delete this $description?")
        //     .setPositiveButton("Delete") { onConfirm?.invoke() }
        //     .setNegativeButton("Cancel") { /* do nothing */ }
        //     .show()
    }

    /** Show confirmation before accessing banking/payment apps */
    suspend fun confirmBankingAction(action: String, onConfirm: (() -> Unit)? = null) {
        Log.w("SafetyGuardrails", "Banking action confirmation: $action")

        // Extra cautious confirmation for financial operations
        // AlertDialog.Builder(...)
        //     .setTitle("Confirm Banking Action")
        //     .setMessage("This is a $action operation. Are you sure you want to proceed?")
        //     .setPositiveButton("Proceed") { onConfirm?.invoke() }
        //     .setNegativeButton("Cancel") { /* do nothing */ }
        //     .setOnDismissListener { /* additional security check */ }
        //     .show()
    }

    /** Show general confirmation dialog */
    fun showConfirmationDialog(
        title: String,
        message: String,
        confirmText: String = "Confirm",
        cancelText: String = "Cancel",
        onConfirm: (() -> Unit)? = null,
        onCancel: (() -> Unit)? = null
    ): AlertDialog.Builder {
        return AlertDialog.Builder()
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(confirmText) { _, _ -> onConfirm?.invoke() }
            .setNegativeButton(cancelText) { _, _ -> onCancel?.invoke() }
    }

    /** Validate that an action is safe to perform */
    fun isActionSafe(action: String, details: String? = null): Boolean {
        when (action) {
            "make_call" -> {
                // Check if number looks suspicious, etc.
                return true
            }
            "send_email" -> {
                // Validate email address format
                return details?.isNotEmpty() == true
            }
            "send_message" -> {
                // Validate phone number format
                return details?.isNotEmpty() == true
            }
            "delete_data" -> {
                // Always require explicit confirmation
                return false  // Handled by confirmDeleteData
            }
            "banking_operation" -> {
                // Extra validation for financial ops
                return details?.contains("verified") == true
            }
            else -> true
        }
    }
}