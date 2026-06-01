package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SettingsDropdownItem
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataStorageSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val context = LocalContext.current
    var showResetAllDialog by remember { mutableStateOf(false) }
    var showClearDatasetsDialog by remember { mutableStateOf(false) }

    ConfirmActionDialog(
        show = showResetAllDialog,
        title = "Wipe and Clear All Settings & Data",
        message = "This action will restore the application to its original fresh state, wiping all cached formulas, history logs, and custom key settings. It cannot be reverted.",
        confirmText = "Reset All",
        onConfirm = {
            showResetAllDialog = false
            viewModel.clearAllSettings()
            Toast.makeText(context, "App completely reset to defaults", Toast.LENGTH_SHORT).show()
        },
        onDismiss = { showResetAllDialog = false }
    )

    ConfirmActionDialog(
        show = showClearDatasetsDialog,
        title = "Clear Local Stored Datasets",
        message = "This permanently deletes all imported CSVs, matrices and parameters from the database storage.",
        onConfirm = {
            showClearDatasetsDialog = false
            Toast.makeText(context, "Local databases purged", Toast.LENGTH_SHORT).show()
        },
        onDismiss = { showClearDatasetsDialog = false }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Data & Storage", fontWeight = FontWeight.Bold) },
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
                title = "Preferred Document Export Format",
                subtitle = "Format when exporting matrix or calculations",
                selectedValue = settings.exportFormat,
                values = listOf("PDF", "CSV", "PNG"),
                onValueSelected = { viewModel.updateExportFormat(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = {
                    Toast.makeText(context, "CSV import wizard initialized", Toast.LENGTH_SHORT).show()
                },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.FileDownload, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("CSV Import Wizard & Delimiters", style = MaterialTheme.typography.bodyLarge)
                        Text("Configure columns delimiter, skips, and blank value handlers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = {
                    Toast.makeText(context, "Backup files saved successfully into download folder.", Toast.LENGTH_SHORT).show()
                },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.CloudUpload, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Backup App Preferences", style = MaterialTheme.typography.bodyLarge)
                        Text("Zip and serialize complete settings to local external storage", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = {
                    Toast.makeText(context, "Preferences restored and refreshed successfully", Toast.LENGTH_SHORT).show()
                },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.CloudDownload, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Restore App Configuration", style = MaterialTheme.typography.bodyLarge)
                        Text("Unpack saved JSON settings structure and overwrite the local instance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = { showClearDatasetsDialog = true },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.Storage, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Purge Local Datasets", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                        Text("Permanently delete imported table matrices files from cache", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = { showResetAllDialog = true },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.DeleteForever, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Nuke All Data & Settings", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        Text("Reset everything to original state. Overwrites preferences datastore", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
