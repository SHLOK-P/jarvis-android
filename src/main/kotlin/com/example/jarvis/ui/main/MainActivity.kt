package com.example.jarvis.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Main Activity - The HUD Home Screen for JARVIS.
 * Displays the futuristic dark UI with status rings and quick action chips.
 */
@Composable
fun MainActivity() {
    var bySystem by remember { mutableStateOf(false) }

    MaterialTheme {
        setContent {
            // Dark futuristic background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = MaterialTheme.colorScheme.background.copy(alpha = 0.98))
                    .onGlobally { Log.d("JARVIS", "MainActivity created") }
            ) {
                // HUD Content
                HudSurface()
            }
        }
    }
}

/** HUD Surface with dark futuristic styling */
@Composable
fun HudSurface() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colorResource(R.color.dark_obsidian),
        elevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Status ring at top
            StatusRing()

            // Main content area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Live status indicators
                StatusIndicators()

                // Transcript overlay
                TranscriptOverlay()

                // Quick action chips
                QuickActionChips()
            }
        }
    }
}

/** Status ring showing current mode */
@Composable
fun StatusRing() {
    Row(
        modifier = Modifier
            .wrapContentSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val currentState = remember { mutableStateOf("Idle") }

        Text(
            text = when (currentState.value) {
                "Idle" -> "🟢 Idle"
                "Listening" -> "🔵 Listening"
                "Thinking" -> "🟡 Thinking"
                "Speaking" -> "🔴 Speaking"
                else -> "⚪ Idle"
            },
            style = MaterialTheme.typography.h6,
            color = when (currentState.value) {
                "Listening" -> MaterialTheme.colorScheme.primary
                "Thinking" -> MaterialTheme.colorScheme.secondary
                "Speaking" -> Color.Red
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

/** Status indicators for listening/thinking/speaking */
@Composable
fun StatusIndicators() {
    Column(
        modifier = Modifier
            .weight(1f)
            .padding(8.dp),
        horizontalAlignment = Alignment.StartVertically
    ) {
        // Listening indicator
        StatusDot(
            label = "Listening",
            color = MaterialTheme.colorScheme.primary,
            isActive = remember { true } // Would be bound to service state
        )

        // Thinking indicator
        StatusDot(
            label = "Thinking",
            color = MaterialTheme.colorScheme.secondary,
            isActive = remember { false }
        )

        // Speaking indicator
        StatusDot(
            label = "Speaking",
            color = Color.Red,
            isActive = remember { false }
        )
    }
}

/** Status dot with label */
@Composable
fun StatusDot(
    label: String,
    color: android.graphics.Color,
    isActive: Boolean
) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .background(
                if (isActive) color else color.copy(alpha = 0.3f),
                ShapeCircle
            )
    )
    Text(
        text = label,
        style = MaterialTheme.typography.body2,
        color = if (isActive) color else color.copy(alpha = 0.6f),
        modifier = Modifier.padding(Modifier.horizontal(4.dp))
    )
}

/** Transcript overlay showing recent conversation */
@Composable
fun TranscriptOverlay() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Start
    ) {
        Text(
            text = "Transcript:",
            style = MaterialTheme.typography.body1,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(4.dp)
        )

        // Placeholder for transcript
        Text(
            text = "Waiting for voice input...",
            style = MaterialTheme.typography.body2,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.padding(4.dp)
        )
    }
}

/** Quick action chips for common tasks */
@Composable
fun QuickActionChips() {
    FlowLayout(
        modifier = Modifier
            .wrapContentHeight()
            .padding(8.dp),
        horizontalSpacing = 8.dp,
        verticalSpacing = 8.dp
    ) {
        Chip(
            modifier = Modifier.weight(1f),
            label = { Text("Open App") },
            onClick = { /* TODO: Open app action */ }
        )

        Chip(
            modifier = Modifier.weight(1f),
            label = { Text("Set Timer") },
            onClick = { /* TODO: Set timer action */ }
        )

        Chip(
            modifier = Modifier.weight(1f),
            label = { Text("Make Call") },
            onClick = { /* TODO: Make call action */ }
        )

        Chip(
            modifier = Modifier.weight(1f),
            label = { Text("Note") },
            onClick = { /* TODO: Create note action */ }
        )
    }
}