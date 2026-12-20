package com.example.jarvis.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipGroup
import androidx.compose.material3.ChipGroup.selectedValues
import androidx.compose.material3.ChipGroup.onSelectionChanged
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.requestFocus
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.GraphicsLayer
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key KeyEventType
import androidx.compose.ui.input.key.keyEvent
import androidx.compose.ui.layout.contentPinned
import androidx.compose.ui.layout.fillMaxWidth
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.systemsystemcopyable
import androidx.compose.ui.unit.dp
import com.example.jarvis.R
import com.example.jarvis.auth.GoogleAccountManager
import com.example.jarvis.auth.Scopes

/**
 * GoogleAccountScreen - Connect/Disconnect Google Account flow with OAuth 2.0.
 * Supports scopes for Calendar, Gmail, Tasks, YouTube, and Profile.
 * Requires SHA-1 fingerprint and google-services.json in Google Cloud Console.
 */
@Composable
fun GoogleAccountScreen(
    onBack: () -> Unit,
    isConnected: Boolean,
    onConnectClicked: () -> Unit,
    onDisconnectClicked: () -> Unit
) {
    var selectedScopes by remember { mutableStateOf(
        if (isConnected) setOf(Scopes.CALENDAR_READ) else setOf()
    ) }
    var showScopeDetails by remember { false }
    var connectionStatus by remember {
        if (isConnected) "Connected" else "Disconnected"
    }
    var errorMessage by remember { "" }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // --- Connection Status ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Google Account",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Connection status indicator
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                if (isConnected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                shape = androidx.compose.foundation.shapes.RoundedCornerShape(4.dp)
                            )
                    ) {
                        Text(
                            text = connectionStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    // Connect/Disconnect button
                    Button(
                        onClick = if (isConnected) {
                            onDisconnectClicked
                        } else {
                            onConnectClicked
                        },
                        modifier = Modifier.width(80.dp).height(28.dp)
                    ) {
                        Text(
                            if (isConnected) "Disconnect" else "Connect"
                        )
                    }
                }

                // Error message
                if (errorMessage.isNotEmpty()) {
                    OutlinedTextField(
                        value = errorMessage,
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
                }
            }
        }

        // --- Scope Selection ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Select Google API Scopes",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // Explain what each scope enables
                OutlinedTextField(
                    value = if (isConnected) {
                        "Connected scopes: " + selectedScopes.joinToString(", ")
                    } else {
                        "No scopes selected - connect to enable"
                    },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = {
                            if (isConnected) {
                                Icon(Icons.Default.Check, null)
                            } else {
                                Icon(Icons.Default.IndeterminateCheckBox, null)
                            }
                        }
                    )
                )

                // Scope chips with descriptions
                if (!isConnected) {
                    ChipGroup(
                        modifier = Modifier.fillMaxWidth(),
                        selectedValues = selectedScopes,
                        onSelectionChanged = { selectedValues ->
                            selectedScopes = selectedValues
                        }
                    ) {
                        // Calendar scope
                        Chip(
                            value = "calendar_read",
                            onSelected = {},
                            label = { Text("Calendar: Read events") },
                            clickable = false
                        )
                        Chip(
                            value = "calendar_write",
                            onSelected = {},
                            label = { Text("Calendar: Read & write") },
                            clickable = false
                        )

                        // Gmail scope
                        Chip(
                            value = "gmail_read",
                            onSelected = {},
                            label = { Text("Gmail: Read emails") },
                            clickable = false
                        )
                        Chip(
                            value = "gmail_send",
                            onSelected = {},
                            label = { Text("Gmail: Send emails") },
                            clickable = false
                        )

                        // Tasks scope
                        Chip(
                            value = "tasks",
                            onSelected = {},
                            label = { Text("Google Tasks") },
                            clickable = false
                        )

                        // YouTube scope
                        Chip(
                            value = "youtube",
                            onSelected = {},
                            label = { Text("YouTube: Read only") },
                            clickable = false
                        )

                        // Profile scope
                        Chip(
                            value = "profile",
                            onSelected = {},
                            label = { Text("Profile info") },
                            clickable = false
                        )

                        // Email scope
                        Chip(
                            value = "email",
                            onSelected = {},
                            label = { Text("Email address") },
                            clickable = false
                        )
                    }

                    // Continue button (only enabled when at least one scope is selected)
                    Button(
                        onClick = isConnected || selectedScopes.isNotEmpty() {
                            // Proceed with connection
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        if (isConnected) {
                            Text("Connected")
                        } else {
                            Text("Continue to Connect")
                        }
                    }.also {
                        // Disable if not connected and no scopes selected
                        it.isEnabled = isConnected || selectedScopes.isNotEmpty()
                    }
                } else {
                    // When connected, show current scopes
                    Text(
                        text = "Current scopes enabled:\n${selectedScopes.joinToString("\n")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    // Button to modify scopes (would disconnect and reconnect)
                    Button(
                        onClick = {
                            // TODO: Re-sign in with new scopes
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text("Change Scopes")
                    }
                }
            }
        }

        // --- Google Cloud Console Instructions ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Google Cloud Console Setup",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = "1. Go to console.cloud.google.com\n"
                        + "2. Add your app's SHA-1 fingerprint\n"
                        + "3. Create OAuth 2.0 Client ID (Android)\n"
                        + "4. Download google-services.json\n"
                        + "5. Enable required APIs (Calendar, Gmail, Tasks, YouTube)\n"
                        + "6. Configure OAuth consent screen",
                    readOnly = true,
                    modifier = Modifier.fillMaxHeight(120.dp).padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.Computers, null) },
                        label = { Text("Instructions") }
                    )
                )

                // Copy to clipboard button
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    Text("Copy Instructions")
                }
            }
        }

        // --- Connect / Cancel ---
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { onBack() },
                modifier = Modifier.width(80.dp)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    // Trigger connection with selected scopes
                    onConnectClicked()
                },
                modifier = Modifier.width(80.dp).padding(start = 8.dp)
            ) {
                if (isConnected) {
                    Text("Done")
                } else {
                    Text("Connect")
                }
            }
        }
    }
}