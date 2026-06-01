package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppRoutes(val route: String, val title: String, val icon: ImageVector) {
    object Home : AppRoutes("home", "Home", Icons.Default.Home)
    object Tables : AppRoutes("tables", "Tables", Icons.Default.GridOn)
    object Tools : AppRoutes("calculators", "Tools", Icons.Default.Calculate)
    object AI : AppRoutes("ai_search", "AI", Icons.Default.Chat)
    object More : AppRoutes("more", "More", Icons.Default.MoreHoriz)

    companion object {
        val mainPages = listOf(Home, Tables, Tools, AI, More)
    }
}
