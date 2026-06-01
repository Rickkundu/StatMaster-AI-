package com.example.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SettingsDropdownItem
import com.example.ui.components.SettingsRadioGroupItem
import com.example.ui.components.SettingsSwitchItem
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Appearance Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .verticalScroll(rememberScrollState())
        ) {
            SettingsRadioGroupItem(
                title = "Theme Mode",
                selectedValue = settings.themeMode,
                options = listOf("Follow System", "Light Mode", "Dark Mode", "Auto by Time"),
                onOptionSelected = { viewModel.updateThemeMode(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsDropdownItem(
                title = "Accent Color Theme",
                subtitle = "Choose highlight and brand visual signature",
                selectedValue = settings.accentColor,
                values = listOf("Blue", "Indigo", "Teal", "Green", "Purple", "Orange", "Pink"),
                onValueSelected = { viewModel.updateAccentColor(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsDropdownItem(
                title = "Card Frame Style",
                subtitle = "Adjust border and contrast layers of visual panels",
                selectedValue = settings.cardStyle,
                values = listOf("Flat", "Soft Elevated", "Premium"),
                onValueSelected = { viewModel.updateCardStyle(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsDropdownItem(
                title = "Text Display Scale",
                subtitle = "Modify font readability across elements",
                selectedValue = settings.fontSize,
                values = listOf("Small", "Default", "Large"),
                onValueSelected = { viewModel.updateFontSize(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsDropdownItem(
                title = "Equation Render Size",
                subtitle = "Adjust scale of formula formatting blocks",
                selectedValue = settings.equationSize,
                values = listOf("Compact", "Standard", "Large"),
                onValueSelected = { viewModel.updateEquationSize(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Reduce Animations",
                subtitle = "Minimize transitions and page loading scales",
                checked = settings.reduceAnimations,
                onCheckedChange = { viewModel.updateReduceAnimations(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Smooth Physics Scaling",
                subtitle = "Apply responsive spring dynamics to gesture controls",
                checked = settings.smoothAnimations,
                onCheckedChange = { viewModel.updateSmoothAnimations(it) }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
