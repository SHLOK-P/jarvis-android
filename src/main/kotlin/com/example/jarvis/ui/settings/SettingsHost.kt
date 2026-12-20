package com.example.jarvis.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Tab
import androidx.compose.material3.Tabs
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.jarvis.R
import com.example.jarvis.auth.GoogleAccountManager
import com.example.jarvis.auth.Scopes

/**
 * Settings Host - Main screen that hosts all settings sections.
 * Uses tabs to navigate between different configuration areas,
 * including Google Account integration.
 */
@Composable
fun SettingsHost(
    jarvisDataStore: JarvisDataStore,
    onBack: () -> Unit,
    context: androidx.compose.context.LocalContext
) {
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf(
        "Personalization & API Vault",
        "Voice & Sound",
        "Assistant Persona",
        "Google Account",
        "About"
    )

    // Google Account state
    val googleAccountManager = GoogleAccountManager()
    googleAccountManager.initialize(context.applicationContext)

    var isConnectingGoogle by remember { false }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        // App bar / header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "JARVIS Settings",
                    style = MaterialTheme.typography.titleMedium
                )

                // Back button
                Button(
                    onClick = { onBack() },
                    modifier = Modifier.wrapContentSize
                ) {
                    Text("Back")
                }
            }
        }

        // Tabs
        Tabs(
            selectedIndex = selectedTab,
            onSelectionChange = { selectedTab = it }
        ) {
            tabs.forEachIndexedIndexed { index, tab ->
                Tab(
                    modifier = Modifier.fillMaxWidth(0.8f),
                    text = { Text(tab) }
                )
            }
        }

        // Tab content
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> ApiVaultScreen(
                    onBack = onBack,
                    jarvisDataStore = jarvisDataStore,
                    onApiKeyUpdated = { /* handle */ },
                    onVoiceSettingsUpdated = { /* handle */ },
                    onPersonaUpdated = { /* handle */ }
                )
                1 -> VoiceSoundSettingsScreen(
                    onBack = onBack,
                    jarvisDataStore = jarvisDataStore
                )
                2 -> PersonaCustomizationScreen(
                    onBack = onBack,
                    jarvisDataStore = jarvisDataStore
                )
                3 -> GoogleAccountScreen(
                    onBack = { selectedTab = 0 },
                    isConnected = googleAccountManager.isSignedIn,
                    onConnectClicked = {
                        isConnectingGoogle = true
                        // TODO: Implement Google sign-in flow
                        // googleAccountManager.signIn(context) { account ->
                        //     selectedTab = 0
                        //     isConnectingGoogle = false
                        // }
                    },
                    onDisconnectClicked = {
                        googleAccountManager.signOut()
                        selectedTab = 0
                    }
                )
                else -> AboutScreen(onBack = onBack)
            }
        }
    }
}