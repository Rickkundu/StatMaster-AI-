package com.example.ui.screens

import androidx.compose.runtime.Composable
import com.example.ui.viewmodel.StatsViewModel

@Composable
fun RStudioScreen(viewModel: StatsViewModel) {
    RWorkspaceScreen(
        statsViewModel = viewModel,
        onBack = { viewModel.navigateToSubScreen(null) }
    )
}
