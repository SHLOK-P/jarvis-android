package com.example.jarvis.ui.onboarding

import androidx.compose.foundation.Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonElevatedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.size.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.jarvis.R

/**
 * HyperOsOnboardingScreen - Guided onboarding checklist for HyperOS/Poco C65.
 * Walkthrough for enabling Autostart, Battery Saver exemptions, Overlay permission,
 * Accessibility, Notification Listener, and Android 14/15 "Restricted settings".
 */
@Composable
fun HyperOsOnboardingScreen(
    onBack: () -> Unit,
    onCheckboxChanged: (String -> Unit)? = null,
    onDone: () -> Unit
) {
    var autostartChecked by remember { false }
    var batteryChecked by remember { false }
    var overlayChecked by remember { false }
    var accessibilityChecked by remember { false }
    var notificationChecked by remember { false }
    var restrictedChecked by remember { false }

    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "JARVIS HyperOS Setup Assistant",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Onboarding checklist items
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Start,
                horizontalAlignment = Alignment.Start
            ) {
                // 1. Autostart
                setupCheckboxItem(
                    "1. Autostart",
                    "Allow JARVIS to auto-launch on startup",
                    autostartChecked,
                    onCheckboxChanged?.invoke("autostart"),
                    "Open App Settings → Autostart → Enable JARVIS"
                )

                // 2. Battery Saver
                setupCheckboxItem(
                    "2. Battery Saver → No restrictions",
                    "Prevent JARVIS from being optimised",
                    batteryChecked,
                    onCheckboxChanged?.invoke("battery"),
                    "Open Settings → Battery → JARVIS → No restrictions"
                )

                // 3. Overlay (SYSTEM_ALERT_WINDOW)
                setupCheckboxItem(
                    "3. Display pop-up windows",
                    "Floating bubble over other apps",
                    overlayChecked,
                    onCheckboxChanged?.invoke("overlay"),
                    "Open Settings → Apps → JARVIS → Turn on 'Allow display over other apps'"
                )

                // 4. Accessibility
                setupCheckboxItem(
                    "4. Accessibility",
                    "Screen reading and UI automation",
                    accessibilityChecked,
                    onCheckboxChanged?.invoke("accessibility"),
                    "Open Settings → Accessibility → JARVIS → Turn on"
                )

                // 5. Notification Listener
                setupCheckboxItem(
                    "5. Notification Listener",
                    "Read notifications aloud",
                    notificationChecked,
                    onCheckboxChanged?.invoke("notification"),
                    "Open Settings → Notifications → JARVIS → Turn on"
                )

                // 6. Restricted settings (Android 14/15)
                setupCheckboxItem(
                    "6. Android 14-15 Restricted settings",
                    "Bypass restricted permissions if sideloaded",
                    restrictedChecked,
                    onCheckboxChanged?.invoke("restricted"),
                    "Go to Settings → Apps → JARVIS → Permissions → Additional settings → Allow all"
                )
            }
        }

        // Done button
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onDone() },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text("Done - I'll configure these manually")
        }
    }
}

/** Reusable checkbox item composable */
@Composable
fun setupCheckboxItem(
    title: String,
    description: String,
    checked: Boolean,
    onChanged: () -> Unit,
    instruction: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        // Checkbox
        androidx.compose.material3.Checkbox(
            checked = checked,
            onCheckedChange = { onChanged() }
        )
    }

    // Instruction text below
    Text(
        text = instruction,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.4f),
        modifier = Modifier.padding(top = 4.dp)
    )
}