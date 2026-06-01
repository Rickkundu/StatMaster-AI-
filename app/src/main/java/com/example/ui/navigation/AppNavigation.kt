package com.example.ui.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.components.ExitConfirmDialog
import com.example.ui.viewmodel.SettingsViewModel
import com.example.ui.viewmodel.NavigationViewModel
import com.example.ui.viewmodel.StatsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppNavigation(
    statsViewModel: StatsViewModel,
    navigationViewModel: NavigationViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    settingsViewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 5 })

    val currentTab by navigationViewModel.currentTab.collectAsState()
    val showExitDialog by navigationViewModel.showExitDialog.collectAsState()
    val isSwipeEnabled by navigationViewModel.isSwipeEnabled.collectAsState()
    val settings by settingsViewModel.userSettings.collectAsState()
    val context = LocalContext.current

    var isProgrammaticScroll by remember { mutableStateOf(false) }

    // Sync from pager state shifts -> NavigationViewModel tab index ONLY when scrolling is in progress
    LaunchedEffect(pagerState) {
        androidx.compose.runtime.snapshotFlow { pagerState.currentPage }.collect { page ->
            if (pagerState.isScrollInProgress && !isProgrammaticScroll) {
                navigationViewModel.selectTab(page)
            }
        }
    }

    // Sync from NavigationViewModel shifts -> Pager scroll transitions ONLY when pager is NOT scroll in progress
    LaunchedEffect(currentTab) {
        if (currentTab != pagerState.currentPage && !pagerState.isScrollInProgress) {
            isProgrammaticScroll = true
            try {
                pagerState.animateScrollToPage(currentTab)
            } finally {
                isProgrammaticScroll = false
            }
        }
    }

    // Global back gestures. Notice that if a local BackHandler is active, it handles back first.
    BackHandler(enabled = true) {
        if (pagerState.currentPage > 0) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(0)
            }
        } else {
            if (settings.showExitConfirmation) {
                navigationViewModel.setShowExitDialog(true)
            } else {
                (context as? Activity)?.finish()
            }
        }
    }

    ExitConfirmDialog(
        show = showExitDialog,
        onConfirm = {
            navigationViewModel.setShowExitDialog(false)
            (context as? Activity)?.finish()
        },
        onDismiss = {
            navigationViewModel.setShowExitDialog(false)
        }
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            BottomNavBar(
                selectedIndex = currentTab,
                onTabSelected = { index ->
                    navigationViewModel.selectTab(index)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            MainPagerScreen(
                pagerState = pagerState,
                viewModel = statsViewModel,
                isSwipeEnabled = isSwipeEnabled,
                onSubpageActive = { isActive ->
                    navigationViewModel.setSwipeEnabled(!isActive)
                },
                onNavigateToTab = { index ->
                    navigationViewModel.selectTab(index)
                }
            )
        }
    }
}
