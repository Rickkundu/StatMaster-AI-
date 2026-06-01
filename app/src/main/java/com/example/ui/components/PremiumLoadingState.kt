package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PremiumLoadingState(
    modifier: Modifier = Modifier,
    cardCount: Int = 3
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(cardCount) {
            ShimmerCardPlaceholder(heightDp = 120)
        }
    }
}
