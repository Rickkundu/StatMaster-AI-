package com.example.ui.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.screens.AiSearchScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.TablesScreen
import com.example.ui.viewmodel.StatsViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainPagerScreen(
    pagerState: PagerState,
    viewModel: StatsViewModel,
    isSwipeEnabled: Boolean,
    onSubpageActive: (Boolean) -> Unit,
    onNavigateToTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        pageSpacing = 0.dp,
        userScrollEnabled = isSwipeEnabled,
        beyondViewportPageCount = 1,
        flingBehavior = PagerDefaults.flingBehavior(
            state = pagerState,
            snapPositionalThreshold = 0.35f
        )
    ) { pageIndex ->
        when (pageIndex) {
            0 -> HomeScreen(
                viewModel = viewModel,
                onNavigateToTab = { route ->
                    // Find matching page index from route
                    val index = AppRoutes.mainPages.indexOfFirst { it.route == route }
                    if (index >= 0) {
                        onNavigateToTab(index)
                    }
                }
            )
            1 -> TablesScreen(onSubpageActive = onSubpageActive)
            2 -> CalculatorsScreen(viewModel = viewModel, onSubpageActive = onSubpageActive)
            3 -> AiSearchScreen(viewModel = viewModel)
            4 -> MoreScreen(viewModel = viewModel, onSubpageActive = onSubpageActive)
        }
    }
}
