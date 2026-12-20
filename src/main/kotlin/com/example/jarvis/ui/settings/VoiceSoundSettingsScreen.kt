package com.example.jarvis.ui.settings

import androidx.compose.foundation.isFocused
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.keyboardshow
import androidx.compose.foundation.text.keyboardhdie
import androidx.compose.material3.Chip
import androidx.compose.material3.ChipGroup
import androidx.compose.material3.ChipGroup.values
import androidx.compose.material3.ChipGroup.selectedValues
import androidx.compose.material3.ChipGroup.onSelectionChanged
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ImageIcon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.jarvis.R
import com.example.jarvis.data.JarvisDataStore
import com.example.jarvis.data.VoiceSettings
import com.example.jarvis.di.EncryptedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Voice & Sound Settings Screen.
 * Configures Gemini API mode, voice parameters, and language.
 */
@Composable
fun VoiceSoundSettingsScreen(
    onBack: () -> Unit,
    jarvisDataStore: JarvisDataStore,
    onSettingsUpdated: (mode: String, modelName: String, pitch: Float, speed: Float, language: String) -> Unit
) {
    var selectedMode by remember { mutableStateOf("rest") } // "live" or "rest"
    var modelName by remember { "gemini-1.5-flash-live" }
    var pitch by remember { jarvisDataStore.loadVoiceSettings().pitch }
    var speed by remember { 1.0f }
    var language by remember { jarvisDataStore.loadReplyLanguage() }
    var showApiKey by remember { false }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // --- API Mode Selection ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "API Mode",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = if (selectedMode == "live") "Gemini Live API (WebSocket)" else "Gemini REST API",
                    onValueChange = { /* handled by chip selection */ },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = {
                            if (selectedMode == "live") {
                                Icon(Icons.Default.VideoLabel, null)
                            } else {
                                Icon(Icons.Default.Audiotrack, null)
                            }
                        }
                    )
                )

                // Mode chips
                ChipGroup(
                    modifier = Modifier.fillMaxWidth(),
                    selectedValues = if (selectedMode == "live") setOf("live") else setOf("rest"),
                    onSelectionChanged = { selectedValues ->
                        selectedMode = selectedValues.firstOrNull() ?: "rest"
                        onSettingsUpdated(selectedMode, modelName, pitch, speed, language)
                    }
                ) {
                    Chip(
                        value = "live",
                        onSelected = { /* handled by group */ },
                        label = { Text("Gemini Live (WebSocket)") }
                    )
                    Chip(
                        value = "rest",
                        onSelected = { /* handled by group */ },
                        label = { Text("Gemini REST API") }
                    )
                }
            }
        }

        // --- Gemini Live Settings (when Live mode selected) ---
        if (selectedMode == "live") {
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "Gemini Live Configuration",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    OutlinedTextField(
                        value = modelName,
                        onValueChange = { modelName = it },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        decoration = TextFieldDefaults.outlinedTextField(
                            leadingIcon = { Icon(Icons.Default.DeviceHub, null) }
                        )
                    )

                    // Test button
                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text("Test Connection")
                    }

                    // Note about requirements
                    Text(
                        text = "Requires microphone permission and active WebSocket connection",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // --- REST API Settings ---
        if (selectedMode == "rest") {
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "Voice Parameters",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    // Voice Pitch
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Voice Pitch:", modifier = Modifier.width(64.dp))
                        Slider(
                            value = pitch,
                            onValueChange = { pitch = it },
                            step = 0.1f,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${pitch}%.0f", modifier = Modifier.width(40.dp))
                    }

                    // Voice Speed
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Voice Speed:", modifier = Modifier.width(64.dp))
                        Slider(
                            value = speed,
                            onValueChange = { speed = it },
                            step = 0.1f,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${speed}%.1f", modifier = Modifier.width(40.dp))
                    }

                    // Language selector
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Language:", modifier = Modifier.width(64.dp))
                        ChipGroup(
                            modifier = Modifier.weight(1f),
                            selectedValues = setOf(language),
                            onSelectionChanged = { selectedValues ->
                                language = selectedValues.firstOrNull() ?: "en-US"
                                onSettingsUpdated(selectedMode, modelName, pitch, speed, language)
                            }
                        ) {
                            Chip(
                                value = "en-US",
                                onSelected = {},
                                label = { Text("English") }
                            )
                            Chip(
                                value = "hi-IN",
                                onSelected = {},
                                label = { Text("Hindi") }
                            )
                            Chip(
                                value = "hinglish",
                                onSelected = {},
                                label = { Text("Hinglish") }
                            )
                        }
                    }
                }
            }
        }

        // --- Save / Cancel ---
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
                    onSettingsUpdated(selectedMode, modelName, pitch, speed, language)
                },
                modifier = Modifier.width(80.dp).padding(start = 8.dp)
            ) {
                Text("Save")
            }
        }
    }
}