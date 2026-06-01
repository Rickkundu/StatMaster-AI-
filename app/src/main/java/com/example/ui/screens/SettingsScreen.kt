package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.SettingsCategoryItem
import com.example.ui.screens.settings.*
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onSubpageActive: (Boolean) -> Unit = {}
) {
    val settingsViewModel: SettingsViewModel = viewModel()
    var activeSubScreen by remember { mutableStateOf<String?>(null) }

    // Notify main swipe layout whether horizontal pager should be locked/disabled
    LaunchedEffect(activeSubScreen) {
        onSubpageActive(activeSubScreen != null)
    }

    // Handle back button presses gracefully
    BackHandler {
        if (activeSubScreen != null) {
            activeSubScreen = null
        } else {
            onBack()
        }
    }

    AnimatedContent(
        targetState = activeSubScreen,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "SettingsNavigation"
    ) { subscreen ->
        when (subscreen) {
            "appearance" -> AppearanceSettingsScreen(viewModel = settingsViewModel, onBack = { activeSubScreen = null })
            "ai" -> AiSettingsScreen(viewModel = settingsViewModel, onBack = { activeSubScreen = null })
            "r_workspace" -> RWorkspaceSettingsScreen(viewModel = settingsViewModel, onBack = { activeSubScreen = null })
            "tables" -> TableSettingsScreen(viewModel = settingsViewModel, onBack = { activeSubScreen = null })
            "calculators" -> CalculatorSettingsScreen(viewModel = settingsViewModel, onBack = { activeSubScreen = null })
            "data" -> DataStorageSettingsScreen(viewModel = settingsViewModel, onBack = { activeSubScreen = null })
            "privacy" -> PrivacySecuritySettingsScreen(viewModel = settingsViewModel, onBack = { activeSubScreen = null })
            "about" -> AboutScreen(onBack = { activeSubScreen = null })
            else -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text("Settings", fontWeight = FontWeight.Bold)
                                    Text("Customize your app experience", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = onBack) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        SettingsCategoryItem(
                            title = "Appearance",
                            subtitle = "Theme, highlight accents, display sizes, frames",
                            icon = Icons.Default.Palette,
                            onClick = { activeSubScreen = "appearance" }
                        )

                        SettingsCategoryItem(
                            title = "AI Assistant",
                            subtitle = "Style settings, format rules, citations and history",
                            icon = Icons.Default.Psychology,
                            onClick = { activeSubScreen = "ai" }
                        )

                        SettingsCategoryItem(
                            title = "R Workspace",
                            subtitle = "Default templates, debugger warnings and plot popup configs",
                            icon = Icons.Default.Code,
                            onClick = { activeSubScreen = "r_workspace" }
                        )

                        SettingsCategoryItem(
                            title = "Tables Lookups",
                            subtitle = "Interval mode, lookup floating precision and highlight styles",
                            icon = Icons.Default.GridOn,
                            onClick = { activeSubScreen = "tables" }
                        )

                        SettingsCategoryItem(
                            title = "Tools & Calculators",
                            subtitle = "Anova decimal precision, solutions and steps overlays",
                            icon = Icons.Default.Calculate,
                            onClick = { activeSubScreen = "calculators" }
                        )

                        SettingsCategoryItem(
                            title = "Data and Storage",
                            subtitle = "Format selectors, backups, local caches and wipes",
                            icon = Icons.Default.Save,
                            onClick = { activeSubScreen = "data" }
                        )

                        SettingsCategoryItem(
                            title = "Privacy & Security",
                            subtitle = "Screen pin protection lock, R storage sandbox rule",
                            icon = Icons.Default.Security,
                            onClick = { activeSubScreen = "privacy" }
                        )

                        SettingsCategoryItem(
                            title = "About App",
                            subtitle = "Enterprise build version, terms support details",
                            icon = Icons.Default.Info,
                            onClick = { activeSubScreen = "about" }
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}
