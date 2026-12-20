package com.example.jarvis.auth

import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.common.SignInButton
import kotlinx.coroutines.DefaultScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * AddAccountActivity - Handles Google Account OAuth 2.0 flow with scope selection.
 * Shows Connect/Disconnect flow and instructions for Google Cloud Console setup.
 */
class AddAccountActivity : AppCompatActivity() {

    private var requiredScopes: List<String> = emptyList()
    private var currentScopeIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set up the content view
        setContent {
            // Material theme for this activity
        }

        // Enable OnBackPressedCallback for proper back handling
        onboardBackHandler()

        // Get required scopes from intent
        requiredScopes = intent.getStringArrayListExtra("required_scopes") ?: emptyList()

        // Set up UI
        setupUI()

        // Try silent sign-in first
        trySilentSignIn()
    }

    private fun onboardBackHandler() {
        OnBackPressedCallback(
            enable = true,
            preventDefault = true
        ) {
            // Handle back button - show disconnection confirmation or go back
            // This would depend on current state
            // if (GoogleAccountManager.isConnected) {
            //     showDisconnectionConfirmation()
            // } else {
            //     // Allow default back behavior
            // }
        }.lifecycleScope {}
    }

    private fun setupUI() {
        // Set up the layout with:
        // - Connect/Disconnect card
        // - Scope selection checkboxes
        // - Google Cloud Console setup instructions
        // - SHA-1 fingerprint validation
    }

    private fun trySilentSignIn() {
        // Attempt silent sign-in
        // If successful, navigate to main app
        // If failed, show sign-in button
    }

    /** Sign in with Google Accounts */
    private fun signIn() {
        // Launch Google Sign-In intent
        // handleSignInResult()
    }

    /** Handle sign-in result */
    private fun handleSignInResult(task: Task<GoogleSignInAccount>) {
        try {
            val account = task.getResult(ApiException::class.java)
            // Sign-in successful
            // Update UI and notify main app
            Log.d("AddAccountActivity", "Sign in successful: ${account?.email}")
        } catch (e: ApiException) {
            // Sign-in failed
            Log.w("AddAccountActivity", "Sign in failed: ${e.message}")
        }
    }

    /** Show Google Cloud Console setup instructions */
    private fun showGoogleCloudConsoleInstructions() {
        // Display instructions for:
        // 1. Adding SHA-1 fingerprint to Google Cloud Console
        // 2. Adding OAuth client ID (desktop or Android)
        // 3. Adding google-services.json to project
        // 4. Enabling required APIs (People API, Calendar API, Gmail API, etc.)
    }

    /** Validate that required configuration is in place */
    private fun validateConfiguration(): Boolean {
        // Check for:
        // - google-services.json existence
        // - SHA-1 fingerprint in Cloud Console
        // - Required APIs enabled
        // - OAuth consent screen configured
        return true
    }

    /** Request specific OAuth scopes */
    private fun requestScopes(scopes: List<String>) {
        // Use Google Sign-In to request additional scopes
        // GoogleSignIn.getClient(this, GoogleSignInOptions.Builder()
        //     .requestScopes(scopes.toTypedArray(), GoogleSignInOptions.DEFAULT_GAMES_SIGN_IN)
        //     .build())
        //     .signInIntent()
    }
}