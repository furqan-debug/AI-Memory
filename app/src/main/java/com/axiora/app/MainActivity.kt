package com.axiora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.axiora.app.ui.AxioraApp
import com.axiora.app.ui.theme.AxioraTheme
import dagger.hilt.android.AndroidEntryPoint

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.axiora.app.domain.repository.SettingsRepository
import com.axiora.app.features.setup.SetupScreen
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var keepSplashScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashScreen }

        setContent {
            AxioraTheme {
                val isSetupComplete by settingsRepository.isSetupComplete.collectAsState(initial = null)
                
                if (isSetupComplete != null) {
                    keepSplashScreen = false
                    if (isSetupComplete == true) {
                        AxioraApp()
                    } else {
                        SetupScreen(
                            onSetupComplete = {
                                // Re-composition will happen automatically
                            }
                        )
                    }
                }
            }
        }
    }
}
