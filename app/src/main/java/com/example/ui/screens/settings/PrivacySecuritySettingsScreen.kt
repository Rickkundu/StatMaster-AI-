package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SettingsRadioGroupItem
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecuritySettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val context = LocalContext.current
    var showPrivacyNotice by remember { mutableStateOf(false) }

    if (showPrivacyNotice) {
        AlertDialog(
            onDismissRequest = { showPrivacyNotice = false },
            title = { Text("Privacy Notice", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "StatMaster AI is committed to serving as an entirely local, container-secured workspace tool. " +
                            "All loaded datasets, parsed R codes, matrix coefficients, and results are persisted exclusively in " +
                            "your sandboxed local mobile database (SQLite Room and DataStore). Your personal files are never sent to third-party endpoints without permission.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { showPrivacyNotice = false }) {
                    Text("Understood")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy & Security", fontWeight = FontWeight.Bold) },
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
                title = "Application Security Lock",
                selectedValue = settings.appLock,
                options = listOf("Off", "PIN", "Biometric"),
                onOptionSelected = { viewModel.updateAppLock(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = {
                    Toast.makeText(context, "Navigating to: Manage AI Conversations", Toast.LENGTH_SHORT).show()
                },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.Forum, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Manage Saved AI Chats", style = MaterialTheme.typography.bodyLarge)
                        Text("Edit or delete separate AI chat conversation threads", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = {
                    Toast.makeText(context, "Navigating to: Custom Scripts Registry", Toast.LENGTH_SHORT).show()
                },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.Code, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Manage Custom R Scripts", style = MaterialTheme.typography.bodyLarge)
                        Text("Rename, categorize or copy written R scripts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = { showPrivacyNotice = true },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("View Local Privacy Policy", style = MaterialTheme.typography.bodyLarge)
                        Text("Read details about local storage protocols and data sandboxing", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
