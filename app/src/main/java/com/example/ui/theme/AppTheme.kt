package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppTheme(
    themeMode: String = "Follow System",
    accentColor: String = "Blue",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        "Light Mode" -> false
        "Dark Mode" -> true
        "Auto by Time" -> {
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            hour < 6 || hour >= 18
        }
        else -> systemDark
    }

    val context = LocalContext.current
    val colorScheme = AppColors.getColorScheme(accentColor, isDarkTheme)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography.scale,
        shapes = AppShapes.scale,
        content = content
    )
}
