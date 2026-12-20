package com.example.jarvis.auth

import android.accounts.Account
import android.accounts.AccountManager
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCoroutine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import java.util.concurrent.TimeOutException

/**
 * GoogleAccountManager - Handles Google Sign-In, OAuth 2.0, and Google Account linking.
 * Provides Connect/Disconnect flow with proper scope configuration.
 * Supports: Calendar, Gmail, Tasks, YouTube, Google Search.
 */
object GoogleAccountManager {

    // Request codes for sign-in
    const val RC_SIGN_IN = 1001
    const val RC_ADD_ACCOUNT = 1002

    // Google Account scope constants
    object Scopes {
        const val CALENDAR_READ = "https://www.googleapis.com/auth/calendar.readonly"
        const val CALENDAR_WRITE = "https://www.googleapis.com/auth/calendar"
        const val GMAIL_READ = "https://www.googleapis.com/auth/gmail.readonly"
        const val GMAIL_SEND = "https://www.googleapis.com/auth/gmail.send"
        const val TASKS_READWRITE = "https://www.googleapis.com/auth/tasks"
        const val YOUTUBE_READONLY = "https://www.googleapis.com/auth/youtube.readonly"
        const val PROFILE = "profile"
        const val EMAIL = "email"
    }

    // Firebase Auth instance
    private lateinit var firebaseAuth: FirebaseAuth

    // Google Sign-In client
    private var googleSignInClient: GoogleSignInClient? = null

    // Account state flows
    private val _isSignedIn = MutableStateFlow(false)
    val isSignedIn: StateFlow<bool> = _isSignedIn.asStateFlow()

    private val _connectedScopes = MutableStateFlow(setOf<String>())
    val connectedScopes: StateFlow<Set<String>> = _connectedScopes.asStateFlow()

    private val _accountName = MutableStateFlow<String?>(null)
    val accountName: StateFlow<String?> = _accountName.asStateFlow()

    /** Initialize the manager with a context */
    fun initialize(context: Context) {
        firebaseAuth = FirebaseAuth.getInstance()

        // Configure Google Sign-InOptions
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(context, gso)
    }

    /** Start Google Sign-In activity */
    fun signIn(context: Context, onResult: (account: GoogleSignInAccount?) -> Unit) {
        googleSignInClient?.signInIntent()
            .let { intent ->
                // In a real app, use activityResultLauncher
                // For now, just start the intent
                // context.startActivityForResult(intent, RC_SIGN_IN)
            }

        // Placeholder: in production, use ActivityResultContracts
        googleSignInClient?.signIn()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val account = task.result?.signInAccount
                    _accountName.value = account?.email
                    _isSignedIn.value = true
                    onResult(account)
                } else {
                    _isSignedIn.value = false
                    onResult(null)
                }
            }
    }

    /** Sign out / Disconnect Google Account */
    fun signOut() {
        googleSignInClient?.signOut()
            .addOnCompleteListener { task ->
                _isSignedIn.value = false
                _accountName.value = null
                _connectedScopes.value = emptySet()
                // Firebase sign-out
                firebaseAuth.signOut()
            }
    }

    /** Revoke access / Remove account */
    fun revokeAccess() {
        googleSignInClient?.revokeAccess()
            .addOnCompleteListener { task ->
                _isSignedIn.value = false
                _accountName.value = null
                _connectedScopes.value = emptySet()
            }
    }

    /** Get scopes for a specific feature */
    fun getScopeForFeature(feature: String): String {
        return when (feature) {
            "calendar_read" -> Scopes.CALENDAR_READ
            "calendar_write" -> Scopes.CALENDAR_WRITE
            "gmail_read" -> Scopes.GMAIL_READ
            "gmail_send" -> Scopes.GMAIL_SEND
            "tasks" -> Scopes.TASKS_READWRITE
            "youtube" -> Scopes.YOUTUBE_READONLY
            "profile" -> Scopes.PROFILE
            "email" -> Scopes.EMAIL
            else -> Scopes.PROFILE
        }
    }

    /** Get human-readable scope name */
    fun getScopeName(scope: String): String {
        return when (scope) {
            Scopes.CALENDAR_READ -> "Calendar (read only)"
            Scopes.CALENDAR_WRITE -> "Calendar (read & write)"
            Scopes.GMAIL_READ -> "Gmail (read only)"
            Scopes.GMAIL_SEND -> "Gmail (send emails)"
            Scopes.TASKS_READWRITE -> "Google Tasks"
            Scopes.YOUTUBE_READONLY -> "YouTube"
            Scopes.PROFILE -> "Profile info"
            Scopes.EMAIL -> "Email address"
            else -> "Unknown scope"
        }
    }

    /** Build intent for adding account with specific scopes */
    fun getAddAccountIntent(context: Context, scopes: List<String>): Intent {
        val intent = Intent(context, AddAccountActivity::class.java)
        intent.putExtra("required_scopes", scopes)
        return intent
    }

    /** Parse scopes from intent */
    fun getScopesFromIntent(intent: Intent): List<String> {
        return intent.getStringArrayListExtra("required_scopes") ?: emptyList()
    }

    /** Check if user is connected to Google Fit or other services */
    fun isFeatureEnabled(feature: String): Boolean {
        return when (feature) {
            "calendar" -> _connectedScopes.value.contains(Scopes.CALENDAR_READ) ||
                _connectedScopes.value.contains(Scopes.CALENDAR_WRITE)
            "gmail" -> _connectedScopes.value.contains(Scopes.GMAIL_READ)
            "tasks" -> _connectedScopes.value.contains(Scopes.TASKS_READWRITE)
            "youtube" -> _connectedScopes.value.contains(Scopes.YOUTUBE_READONLY)
            else -> false
        }
    }

    /** Update connected scopes after sign-in */
    fun updateConnectedScopes(scopes: Set<String>) {
        _connectedScopes.value = scopes
    }

    /** Check if Google Play services are available */
    fun isGooglePlayServicesAvailable(context: Context): Boolean {
        // In production, would check GoogleApiAvailability
        return true
    }

    /** Get the current Google Sign-In account */
    fun getCurrentAccount(): GoogleSignInAccount? {
        return googleSignInClient?.signedInAccount
    }
}