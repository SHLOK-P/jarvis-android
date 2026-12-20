package com.example.jarvis.ui.settings

import androidx.compose.foundation.isFocused
import androidx.foundation.semantics.clearAndSetSemantics
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardShortcut
import androidx.compose.foundation.text.client.HasFocusModifier
import androidx.compose.foundation.text.field
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberSlider
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.text.keyboardshow
import androidx.compose.foundation.text.keyboardhdie
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Box
import androidx.compose.material3.Chip
import androidx.compose.material3.ConfirmDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ImageIcon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PasswordVisualTransformation
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.Opacity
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.systemsystemcopyable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.dp
import com.google.android.material.textfield.TextInputLayout
import com.example.jarvis.R
import com.example.jarvis.data.JarvisDataStore
import com.example.jarvis.data.VoiceSettings
import com.example.jarvis.di.EncryptedPreferences
import com.example.jarvis.network.GeminiLiveClient
import com.example.jarvis.network.GeminiRestClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * API Vault Screen - Personalization & API Vault configuration screen.
 * Allows user to configure Google AI Studio API key, voice settings,
 * assistant persona, and test the API connection.
 */
@Composable
fun ApiVaultScreen(
    onBack: () -> Unit,
    jarvisDataStore: JarvisDataStore,
    onApiKeyUpdated: (apiKey: String?) -> Unit,
    onVoiceSettingsUpdated: (pitch: Float, speed: Float, language: String) -> Unit,
    onPersonaUpdated: (wakeName: String, systemPrompt: String, nickname: String, replyLanguage: String, verbosity: String) -> Unit
) {
    var apiKeyInput by remember { mutableStateOf("") }
    var masterKey by remember { mutableStateOf("") }
    var showApiKey by remember { false }
    var isTesting by remember { false }
    var testError by remember { "" }
    var testSuccess by remember { "" }

    // Voice settings state
    var pitch by remember { jarvisDataStore.loadVoiceSettings().pitch }
    var speed by remember { 1.0f }
    var language by remember { jarvisDataStore.loadReplyLanguage() }
    var wakeName by remember { jarvisDataStore.loadWakeName() }
    var systemPrompt by remember { "" }
    var nickname by remember { "" }
    var replyLanguage by remember { jarvisDataStore.loadReplyLanguage() }
    var verbosity by remember { jarvisDataStore.loadResponseVerbosity() }
    var selectedModel by remember { "gemini-1.5-flash-live" }

    // UI state
    var showVoiceVisualization by remember { false }
    var micLevel by remember { 0f }
    var audioLevel by remember { 0f }

    val context = LocalContext.current

    // Form validation
    val isFormValid = apiKeyInput.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // --- API Key Section ---
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Google AI Studio API Key",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // API key input with show/hide toggle
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = if (showApiKey) apiKeyInput else "*" * apiKeyInput.length,
                        onValueChange = { apiKeyInput = it },
                        isPassword = !showApiKey,
                        inputType = android.view.InputType.TYPE_CLASS_TEXT | android.view.InputType.TYPE_TEXT_VARIATION_URL,
                        modifier = Modifier.weight(1f),
                        decoration = TextFieldDefaults outlinedTextField(
                            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                Button(
                                    onClick = { showApiKey = !showApiKey },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null
                                    )
                                }
                            }
                        ),
                        keyboardActions = KeyboardActions(onDone = { /* hide keyboard */ })
                    )

                    // Show/Hide button
                    Button(
                        onClick = { showApiKey = !showApiKey },
                        modifier = Modifier.width(48.dp), heightInIntrinsicSize = 24.dp
                    ) {
                        Icon(
                            imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                }

                // Test API & Voice button
                if (isFormValid) {
                    Button(
                        onClick = {
                            testApiKey(selectedModel, apiKeyInput)
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        if (isTesting) {
                            Text("Testing...")
                        } else {
                            Text("Test API & Voice")
                        }
                    }
                }

                // Test results
                if (isTesting) {
                    OutlinedTextField(
                        value = testSuccess.isNotEmpty() ? testSuccess : testError,
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }

                // Model selector
                OutlinedTextField(
                    value = selectedModel,
                    onValueChange = { selectedModel = it },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.DeviceHub, null) },
                        endIcon = {
                            Icon(Icons.Default.KeyboardArrowDown, null)
                        }
                    )
                )
            }
        }

        // --- Voice & Sound API Selection Section ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Voice & Sound API",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // API mode toggle: Gemini Live vs REST
                OutlinedTextField(
                    value = if (selectedModel.contains("live")) "Gemini Live API (WebSocket)" else "Gemini REST API",
                    onValueChange = { /* model selection handled above */ },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = {
                            if (selectedModel.contains("live")) {
                                Icon(Icons.Default.VideoLabel, null)
                            } else {
                                Icon(Icons.Default.Audiotrack, null)
                            }
                        }
                    )
                )

                // Live API specific settings
                if (selectedModel.contains("live")) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Model:", modifier = Modifier.width(48.dp))
                        OutlinedTextField(
                            value = selectedModel,
                            onValueChange = { selectedModel = it },
                            readOnly = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Test connection status
                    if (isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                        )
                    }
                }

                // REST API settings
                if (!selectedModel.contains("live")) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Voice Pitch:", modifier = Modifier.width(48.dp))
                        Slider(
                            value = pitch,
                            onValueChange = { pitch = it },
                            step = 0.1f,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Speed:", modifier = Modifier.width(48.dp))
                        Slider(
                            value = speed,
                            onValueChange = { speed = it },
                            step = 0.1f,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Language:", modifier = Modifier.width(48.dp))
                        Chips(
                            modifier = Modifier.weight(1f),
                            values = setOf("en-US", "hi-IN", "hinglish"),
                            selectedValues = setOf(language),
                            onSelectionChanged = { selectedValues ->
                                language = selectedValues.firstOrNull() ?: "en-US"
                            },
                            filter = { it -> listOf("English", "Hindi", "Hinglish").contains(it) },
                            colors = ChipsColors(
                                defaultColor = MaterialTheme.colorScheme.secondary,
                                selectedColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Box(
                                modifier = Modifier.size(16.dp),
                                content = {
                                    Text(
                                        it == "en-US" ? "English" :
                                            it == "hi-IN" ? "Hindi" : "Hinglish",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // --- Assistant Persona Customization Section ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Assistant Persona",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // Wake name
                OutlinedTextField(
                    value = wakeName,
                    onValueChange = { wakeName = it },
                    readOnly = false,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        label = { Text("Wake Name") }
                    )
                )

                // System prompt
                OutlinedTextField(
                    value = systemPrompt.takeIf { it.length < 500 } ?: systemPrompt.substring(0, 50) + "...",
                    onValueChange = { systemPrompt = it },
                    readOnly = false,
                    modifier = Modifier.fillMaxWidth().height(80.dp).padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.Comment, null) },
                        label = { Text("System Prompt") },
                        multiline = true,
                        maxLines = 3
                    )
                )

                // User nickname
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    readOnly = false,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        label = { Text("Your Nickname") }
                    )
                )

                // Reply language
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reply Language:", modifier = Modifier.width(64.dp))
                    Chips(
                        modifier = Modifier.weight(1f),
                        values = setOf("en-US", "hi-IN", "hinglish"),
                        selectedValues = setOf(replyLanguage),
                        onSelectionChanged = { selectedValues ->
                                    replyLanguage = selectedValues.firstOrNull() ?: "en-US"
                        },
                        filter = { it -> listOf("English", "Hindi", "Hinglish").contains(it) },
                        colors = ChipsColors(
                            defaultColor = MaterialTheme.colorScheme.secondary,
                            selectedColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Box(
                            modifier = Modifier.size(16.dp),
                            content = {
                                Text(
                                    it == "en-US" ? "English" :
                                        it == "hi-IN" ? "Hindi" : "Hinglish",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        )
                    }
                }

                // Response verbosity
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Verbosity:", modifier = Modifier.width(64.dp))
                    Chips(
                        modifier = Modifier.weight(1f),
                        values = setOf("concise", "balanced", "verbose"),
                        selectedValues = setOf(verbosity),
                        onSelectionChanged = { selectedValues ->
                            verbosity = selectedValues.firstOrNull() ?: "concise"
                        },
                        colors = ChipsColors(
                            defaultColor = MaterialTheme.colorScheme.secondary,
                            selectedColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Box(
                            modifier = Modifier.size(16.dp),
                            content = {
                                Text(
                                    when (it) {
                                        "concise" -> "Concise"
                                        "balanced" -> "Balanced"
                                        else -> "Verbose"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        )
                    }
                }
            }
        }

        // --- Voice Visualization Section ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Voice Visualization",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Switch(
                    checked = showVoiceVisualization,
                    onCheckedChange = { showVoiceVisualization = it },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                ) {
                    Text("Glowing Iron-Man arc-reactor / audio waveform orb")
                }

                if (showVoiceVisualization) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Visualization Style:", modifier = Modifier.width(80.dp))
                        Chips(
                            modifier = Modifier.weight(1f),
                            values = setOf("reactor", "waveform"),
                            selectedValues = if (showVoiceVisualization) setOf("reactor") else setOf(),
                            onSelectionChanged = { selectedValues ->
                                // Handle style selection
                            },
                            colors = ChipsColors(
                                defaultColor = MaterialTheme.colorScheme.secondary,
                                selectedColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Box(modifier = Modifier.size(16.dp)) {
                                Text(
                                    when (it) {
                                        "reactor" -> "Arc-Reactors"
                                        else -> "Audio Waveform"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Save / Cancel Buttons ---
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
                    // Save all settings
                    EncryptedPreferences.saveApiKey(
                        /* preferences */ android.preference.PreferenceManager
                            .getDefaultSharedPreferences(context)
                            .edit(),
                        apiKeyInput
                    )
                    onApiKeyUpdated(apiKeyInput)

                    onVoiceSettingsUpdated(pitch, speed, language)
                    onPersonaUpdated(wakeName, systemPrompt, nickname, replyLanguage, verbosity)

                    // Show success
                    // onBack() // Navigate back
                },
                modifier = Modifier.width(80.dp).padding(start = 8.dp)
            ) {
                Text("Save")
            }
        }
    }
}