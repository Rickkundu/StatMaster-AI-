package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CodeEditor
import com.example.ui.components.SimpleOutputPanel
import com.example.ui.viewmodel.RWorkspaceViewModel
import com.example.ui.viewmodel.StatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RWorkspaceScreen(
    statsViewModel: StatsViewModel,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    rViewModel: RWorkspaceViewModel = viewModel()
) {
    val codeText by rViewModel.editorCode.collectAsStateWithLifecycle()
    val compilerState by rViewModel.compilerState.collectAsStateWithLifecycle()
    val isEvaluating by rViewModel.isEvaluating.collectAsStateWithLifecycle()
    val savedScripts by rViewModel.savedScripts.collectAsStateWithLifecycle()
    val sharedNumbers by statsViewModel.sharedNumbers.collectAsStateWithLifecycle()
    val presetCode by statsViewModel.rEditorPresetCode.collectAsStateWithLifecycle()

    LaunchedEffect(presetCode) {
        presetCode?.let { code ->
            rViewModel.updateCode(code)
            statsViewModel.setREditorPresetCode(null)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "R Workspace",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Write R code and view result",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Return back"
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            rViewModel.updateCode(
                                "x <- c(10, 12, 15, 18, 20)\nmean(x)\nsd(x)\nsummary(x)"
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = "Reset sample code",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Section 1: Code editor block
            item {
                CodeEditor(
                    codeText = codeText,
                    onCodeChange = { rViewModel.updateCode(it) },
                    onRun = { rViewModel.runRCode(sharedNumbers) },
                    onClear = { rViewModel.clearWorkspace() },
                    onSaveScript = { title -> rViewModel.saveScript(title) }
                )
            }

            // Processing indicator (loading bar)
            if (isEvaluating) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            // Section 2: Output panel display
            item {
                SimpleOutputPanel(
                    success = compilerState.success,
                    consoleOutput = compilerState.finalOutput,
                    errorOutput = compilerState.finalError,
                    errorLine = compilerState.errorLine,
                    hint = compilerState.hint,
                    warnings = compilerState.warnings,
                    plots = compilerState.plots
                )
            }

            // Section 3: Saved Scripts Catalog
            if (savedScripts.isNotEmpty()) {
                item {
                    Text(
                        text = "SAVED SCRIPTS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        letterSpacing = 1.sp
                    )
                }

                items(savedScripts) { script ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { rViewModel.updateCode(script.codeContent) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.Code,
                                    contentDescription = "Saved script item",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = script.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${script.codeContent.trim().lines().size} lines of code",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            IconButton(onClick = { rViewModel.deleteScript(script.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete prescription",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
