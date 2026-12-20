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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Assistant Persona Customization Screen.
 * Configures wake name, system prompt, nickname, reply language, and verbosity.
 */
@Composable
fun PersonaCustomizationScreen(
    onBack: () -> Unit,
    jarvisDataStore: JarvisDataStore,
    onSettingsUpdated: (wakeName: String, systemPrompt: String, nickname: String, replyLanguage: String, verbosity: String) -> Unit
) {
    var wakeName by remember { mutableStateOf(jarsDataStore.loadWakeName()) }
    var systemPrompt by remember { "" }
    var nickname by remember { "" }
    var replyLanguage by remember { jarvisDataStore.loadReplyLanguage() }
    var verbosity by remember { jarvisDataStore.loadResponseVerbosity() }
    var showWolframAlpha by remember { false }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // --- Wake Name ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Wake Name",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = wakeName,
                    onValueChange = { wakeName = it },
                    readOnly = false,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.VolumeUp, null) },
                        label = { Text("Wake Word") }
                    )
                )

                // Default suggestion
                Text(
                    text = "Default: 'Jarvis'",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        // --- System Prompt ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "System Prompt",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = systemPrompt.takeIf { it.length < 200 } ?: systemPrompt.substring(0, 20) + "...",
                    onValueChange = { systemPrompt = it },
                    readOnly = false,
                    modifier = Modifier.fillMaxWidth().height(80.dp).padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.BugReport, null) },
                        label = { Text("Assistant Instructions") },
                        multiline = true,
                        maxLines = 3
                    )
                )

                // Example text
                Text(
                    text = "Example: 'Be concise. Use Hinglish when appropriate.'",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }

        // --- User Nickname ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Your Nickname",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    readOnly = false,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    decoration = TextFieldDefaults.outlinedTextField(
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        label = { Text("How to address you") }
                    )
                )
            }
        }

        // --- Reply Language ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Reply Language",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Language:", modifier = Modifier.width(64.dp))
                    ChipGroup(
                        modifier = Modifier.weight(1f),
                        selectedValues = setOf(replyLanguage),
                        onSelectionChanged = { selectedValues ->
                            replyLanguage = selectedValues.firstOrNull() ?: "en-US"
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

        // --- Response Verbosity ---
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Response Verbosity",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Style:", modifier = Modifier.width(64.dp))
                    ChipGroup(
                        modifier = Modifier.weight(1f),
                        selectedValues = setOf(verbosity),
                        onSelectionChanged = { selectedValues ->
                            verbosity = selectedValues.firstOrNull() ?: "concise"
                        }
                    ) {
                        Chip(
                            value = "concise",
                            onSelected = {},
                            label = { Text("Concise") }
                        )
                        Chip(
                            value = "balanced",
                            onSelected = {},
                            label = { Text("Balanced") }
                        )
                        Chip(
                            value = "verbose",
                            onSelected = {},
                            label = { Text("Verbose") }
                        )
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
                    onSettingsUpdated(wakeName, systemPrompt, nickname, replyLanguage, verbosity)
                },
                modifier = Modifier.width(80.dp).padding(start = 8.dp)
            ) {
                Text("Save")
            }
        }
    }
}