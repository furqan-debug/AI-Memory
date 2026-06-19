package com.axiora.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.axiora.app.ui.screens.founder.FounderDiaryScreen
import com.axiora.app.ui.theme.AxioraTheme

@Composable
fun AxioraApp() {
    AxioraTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            FounderDiaryScreen()
        }
    }
}
