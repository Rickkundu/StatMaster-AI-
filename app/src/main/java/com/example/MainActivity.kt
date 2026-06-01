package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StatsViewModel
import com.example.ui.viewmodel.SettingsViewModel
import com.example.ui.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    private val statsViewModel: StatsViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.userSettings.collectAsState()
            
            AppTheme(
                themeMode = settings.themeMode,
                accentColor = settings.accentColor
            ) {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashScreen(onTimeout = { showSplash = false })
                } else {
                    AppNavigation(statsViewModel)
                }
            }
        }
    }
}
