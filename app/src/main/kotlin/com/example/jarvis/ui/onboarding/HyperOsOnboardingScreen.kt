package com.example.jarvis.ui.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HyperOsOnboardingScreen(onComplete: () -> Unit = {}) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("JARVIS Setup")
        Button(onClick = onComplete) {
            Text("Continue")
        }
    }
}