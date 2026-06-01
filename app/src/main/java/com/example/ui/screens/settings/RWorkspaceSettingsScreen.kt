package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SettingsDropdownItem
import com.example.ui.components.SettingsSwitchItem
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RWorkspaceSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val context = LocalContext.current
    var showClearScriptsDialog by remember { mutableStateOf(false) }
    var showClearOutputsDialog by remember { mutableStateOf(false) }

    ConfirmActionDialog(
        show = showClearScriptsDialog,
        title = "Clear Saved R Scripts",
        message = "Do you want to clear your collection of saved R code files?",
        onConfirm = {
            showClearScriptsDialog = false
            Toast.makeText(context, "Saved R Scripts Purged", Toast.LENGTH_SHORT).show()
        },
        onDismiss = { showClearScriptsDialog = false }
    )

    ConfirmActionDialog(
        show = showClearOutputsDialog,
        title = "Clear Console Print Output History",
        message = "This clears all console results, terminal messages and variables printed in the compiler.",
        onConfirm = {
            showClearOutputsDialog = false
            Toast.makeText(context, "Compiler Outputs Cleared", Toast.LENGTH_SHORT).show()
        },
        onDismiss = { showClearOutputsDialog = false }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("R Workspace Settings", fontWeight = FontWeight.Bold) },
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
            SettingsDropdownItem(
                title = "Default R Code Template",
                subtitle = "Starting template used in workspace initialization",
                selectedValue = settings.rDefaultTemplate,
                values = listOf("Blank", "Descriptive statistics", "Plot example", "Regression example"),
                onValueSelected = { viewModel.updateRDefaultTemplate(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Show Warnings",
                subtitle = "Display diagnostic messages of R execution blocks",
                checked = settings.rShowWarnings,
                onCheckedChange = { viewModel.updateRShowWarnings(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Auto Plots Popup",
                subtitle = "Present plot canvas graphs directly upon code finish",
                checked = settings.rShowPlotsAutomatically,
                onCheckedChange = { viewModel.updateRShowPlotsAutomatically(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Developer Error Logs",
                subtitle = "Show detailed VM trace details for R environment",
                checked = settings.rDeveloperErrorLogs,
                onCheckedChange = { viewModel.updateRDeveloperErrorLogs(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = { showClearScriptsDialog = true },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Clear Saved R Scripts", style = MaterialTheme.typography.bodyLarge)
                        Text("Delete all compiled custom R blocks from storage", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = { showClearOutputsDialog = true },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Clear Output History", style = MaterialTheme.typography.bodyLarge)
                        Text("Reset printed terminal history output", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
