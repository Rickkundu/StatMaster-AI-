package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Restore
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
fun CalculatorSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val context = LocalContext.current
    var showResetHistoryDialog by remember { mutableStateOf(false) }

    ConfirmActionDialog(
        show = showResetHistoryDialog,
        title = "Reset Calculator History",
        message = "Are you sure you want to delete all historical logs of statistical formula tests and matrix results?",
        onConfirm = {
            showResetHistoryDialog = false
            Toast.makeText(context, "Calculation logs purged", Toast.LENGTH_SHORT).show()
        },
        onDismiss = { showResetHistoryDialog = false }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tools & Calculators", fontWeight = FontWeight.Bold) },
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
                title = "Calculator Decimal Precision",
                subtitle = "Decimals of ANOVA, regression & descriptive math runs",
                selectedValue = settings.toolsDecimalPrecision.toString(),
                values = listOf("2", "3", "4", "5", "6"),
                onValueSelected = { viewModel.updateToolsDecimalPrecision(it.toIntOrNull() ?: 3) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Show Math Formula After Result",
                subtitle = "Present algebraic formulas under calculated results",
                checked = settings.toolsShowFormulaAfter,
                onCheckedChange = { viewModel.updateToolsShowFormulaAfter(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Provide Step-By-Step Solution",
                subtitle = "Display mathematical derivations of stat answers",
                checked = settings.toolsShowStepByStep,
                onCheckedChange = { viewModel.updateToolsShowStepByStep(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Show Result Interpretation",
                subtitle = "Render automated academic and significance definitions",
                checked = settings.toolsShowInterpretation,
                onCheckedChange = { viewModel.updateToolsShowInterpretation(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsSwitchItem(
                title = "Auto-save Calculation History",
                subtitle = "Log outcomes instantly into local dataset frames",
                checked = settings.toolsSaveHistory,
                onCheckedChange = { viewModel.updateToolsSaveHistory(it) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Surface(
                onClick = { showResetHistoryDialog = true },
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.Restore, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Clear Computation Logs", style = MaterialTheme.typography.bodyLarge)
                        Text("Clear the historical memory of past parameters and values", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
