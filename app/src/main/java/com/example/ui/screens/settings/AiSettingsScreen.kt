package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SettingsDropdownItem
import com.example.ui.components.SettingsRadioGroupItem
import com.example.ui.components.SettingsSwitchItem
import com.example.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }

    ConfirmActionDialog(
        show = showClearDialog,
        title = "Clear AI Chat History",
        message = "Are you sure you want to permanently clear all local AI conversation histories? This cannot be undone.",
        onConfirm = {
            showClearDialog = false
            Toast.makeText(context, "AI Conversations Cleared", Toast.LENGTH_SHORT).show()
        },
        onDismiss = { showClearDialog = false }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Assistant Settings", fontWeight = FontWeight.Bold) },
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
                title = "AI Custom Response Style",
                selectedValue = settings.aiAnswerStyle,
                options = listOf("Simple", "Detailed", "Academic"),
                onOptionSelected = { viewModel.updateAiAnswerStyle(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Always Render Equations",
                subtitle = "Format response equations clearly as mathematical blocks",
                checked = settings.aiAlwaysShowEquations,
                onCheckedChange = { viewModel.updateAiAlwaysShowEquations(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Always Show Symbol Definitions",
                subtitle = "Append terms and formulas explanations to answers",
                checked = settings.aiAlwaysShowSymbols,
                onCheckedChange = { viewModel.updateAiAlwaysShowSymbols(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Show Reference Sources",
                subtitle = "Include academic and database citation references",
                checked = settings.aiShowReferences,
                onCheckedChange = { viewModel.updateAiShowReferences(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Keep Chat Histories",
                subtitle = "Store queries search outputs locally under chat tabs",
                checked = settings.aiSaveChatHistory,
                onCheckedChange = { viewModel.updateAiSaveChatHistory(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = { showClearDialog = true },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    Column {
                        Text(
                            text = "Clear AI chat history",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Delete local database cache files of AI assistant",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
