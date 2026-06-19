package com.memoryos.app.features.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onGrantPermissions: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Welcome to MemoryOS")
        Text("This app records speech in chunks, extracts searchable memories, and keeps raw audio deletable.")
        Button(onClick = onGrantPermissions) {
            Text("Grant Permissions")
        }
        Button(onClick = onOpenBatterySettings) {
            Text("Battery Optimization")
        }
    }
}
