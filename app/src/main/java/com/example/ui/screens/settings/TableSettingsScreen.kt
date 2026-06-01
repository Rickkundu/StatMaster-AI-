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
fun TableSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistical Tables Settings", fontWeight = FontWeight.Bold) },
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
                title = "Default Table View Mode",
                selectedValue = settings.tablesDefaultView,
                options = listOf("Lookup", "Full Table"),
                onOptionSelected = { viewModel.updateTablesDefaultView(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsDropdownItem(
                title = "Table Float Decimal Precision",
                subtitle = "Decimal places shown on z, t, f, chi lookups",
                selectedValue = settings.tablesDecimalPrecision.toString(),
                values = listOf("3", "4", "5", "6"),
                onValueSelected = { viewModel.updateTablesDecimalPrecision(it.toIntOrNull() ?: 4) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Highlight Searched Coordinate",
                subtitle = "Visually flash the exact coordinates/intersections",
                checked = settings.tablesHighlightSearched,
                onCheckedChange = { viewModel.updateTablesHighlightSearched(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Enable Tables Data Export",
                subtitle = "Allow table layout frames saving to system disk",
                checked = settings.tablesEnableExport,
                onCheckedChange = { viewModel.updateTablesEnableExport(it) }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
