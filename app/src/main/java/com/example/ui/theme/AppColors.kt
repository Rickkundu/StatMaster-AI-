package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object AppColors {
    // Brand base colors
    val BluePrimaryLight = Color(0xFF3B5BDB)
    val BlueContainerLight = Color(0xFFDBE4FF)
    val BluePrimaryDark = Color(0xFF748FFC)
    val BlueContainerDark = Color(0xFF2C2E33)

    val IndigoPrimaryLight = Color(0xFF4C6EF5)
    val IndigoContainerLight = Color(0xFFE5EDFF)
    val IndigoPrimaryDark = Color(0xFFBAC8FF)
    val IndigoContainerDark = Color(0xFF2F323A)

    val TealPrimaryLight = Color(0xFF0C8599)
    val TealContainerLight = Color(0xFFC5F6FA)
    val TealPrimaryDark = Color(0xFF66D9E8)
    val TealContainerDark = Color(0xFF1F2D30)

    val GreenPrimaryLight = Color(0xFF2F9E44)
    val GreenContainerLight = Color(0xFFD3F9D8)
    val GreenPrimaryDark = Color(0xFF8CE99A)
    val GreenContainerDark = Color(0xFF233226)

    val PurplePrimaryLight = Color(0xFF7048E8)
    val PurpleContainerLight = Color(0xFFE5DBFF)
    val PurplePrimaryDark = Color(0xFF9775FA)
    val PurpleContainerDark = Color(0xFF2E273D)

    val OrangePrimaryLight = Color(0xFFE67700)
    val OrangeContainerLight = Color(0xFFFFF3BF)
    val OrangePrimaryDark = Color(0xFFFFD43B)
    val OrangeContainerDark = Color(0xFF3E2D12)

    val PinkPrimaryLight = Color(0xFFA61E4D)
    val PinkContainerLight = Color(0xFFFFDEEB)
    val PinkPrimaryDark = Color(0xFFFAA2C1)
    val PinkContainerDark = Color(0xFF411825)

    // Base surface colors (Light Theme)
    val SurfaceLight = Color(0xFFF8F9FA)
    val SurfaceVariantLight = Color(0xFFF1F3F5)
    val BackgroundLight = Color(0xFFFFFFFF)
    val OnBackgroundLight = Color(0xFF1A1B1E)
    val OutlineLight = Color(0xFFDEE2E6)
    val OutlineVariantLight = Color(0xFFF1F3F5)

    // Base surface colors (Dark Theme)
    val SurfaceDark = Color(0xFF1A1B1E)
    val SurfaceVariantDark = Color(0xFF25262B)
    val BackgroundDark = Color(0xFF141517)
    val OnBackgroundDark = Color(0xFFF8F9FA)
    val OutlineDark = Color(0xFF373A40)
    val OutlineVariantDark = Color(0xFF2C2E33)

    // Light Theme equation colors
    val EquationBackground_Light = Color(0xFFF0F4FF)
    val EquationText_Light = Color(0xFF1A1B3A)
    val EquationOperator_Light = Color(0xFF3B5BDB)
    val EquationVariable_Light = Color(0xFF2F4AC0)
    val EquationNumber_Light = Color(0xFF1A1B3A)
    val EquationFraction_Light = Color(0xFF1A1B3A)
    val EquationGreek_Light = Color(0xFF5C4DDB)
    val EquationBorder_Light = Color(0xFFD0D9FF)

    // Dark Theme equation colors
    val EquationBackground_Dark = Color(0xFF1E2140)
    val EquationText_Dark = Color(0xFFE8EEFF)
    val EquationOperator_Dark = Color(0xFF748FFC)
    val EquationVariable_Dark = Color(0xFF91A7FF)
    val EquationNumber_Dark = Color(0xFFE8EEFF)
    val EquationFraction_Dark = Color(0xFFE8EEFF)
    val EquationGreek_Dark = Color(0xFFB197FC)
    val EquationBorder_Dark = Color(0xFF3D4580)

    // Dynamic color helper
    fun getColorScheme(accent: String, isDark: Boolean) = when (isDark) {
        true -> darkColorScheme(
            primary = when (accent.lowercase()) {
                "indigo" -> IndigoPrimaryDark
                "teal" -> TealPrimaryDark
                "green" -> GreenPrimaryDark
                "purple" -> PurplePrimaryDark
                "orange" -> OrangePrimaryDark
                "pink" -> PinkPrimaryDark
                else -> BluePrimaryDark
            },
            onPrimary = Color(0xFF1A1B1E),
            primaryContainer = when (accent.lowercase()) {
                "indigo" -> IndigoContainerDark
                "teal" -> TealContainerDark
                "green" -> GreenContainerDark
                "purple" -> PurpleContainerDark
                "orange" -> OrangeContainerDark
                "pink" -> PinkContainerDark
                else -> BlueContainerDark
            },
            secondary = when (accent.lowercase()) {
                "indigo" -> IndigoPrimaryDark
                "teal" -> TealPrimaryDark
                "green" -> GreenPrimaryDark
                "purple" -> PurplePrimaryDark
                "orange" -> OrangePrimaryDark
                "pink" -> PinkPrimaryDark
                else -> BluePrimaryDark
            },
            background = BackgroundDark,
            onBackground = OnBackgroundDark,
            surface = SurfaceDark,
            onSurface = OnBackgroundDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = OnBackgroundDark,
            outline = OutlineDark,
            outlineVariant = OutlineVariantDark
        )
        false -> lightColorScheme(
            primary = when (accent.lowercase()) {
                "indigo" -> IndigoPrimaryLight
                "teal" -> TealPrimaryLight
                "green" -> GreenPrimaryLight
                "purple" -> PurplePrimaryLight
                "orange" -> OrangePrimaryLight
                "pink" -> PinkPrimaryLight
                else -> BluePrimaryLight
            },
            onPrimary = Color.White,
            primaryContainer = when (accent.lowercase()) {
                "indigo" -> IndigoContainerLight
                "teal" -> TealContainerLight
                "green" -> GreenContainerLight
                "purple" -> PurpleContainerLight
                "orange" -> OrangeContainerLight
                "pink" -> PinkContainerLight
                else -> BlueContainerLight
            },
            secondary = when (accent.lowercase()) {
                "indigo" -> PurplePrimaryLight
                "teal" -> TealPrimaryLight
                "green" -> GreenPrimaryLight
                "purple" -> PurplePrimaryLight
                "orange" -> OrangePrimaryLight
                "pink" -> PinkPrimaryLight
                else -> PurplePrimaryLight
            },
            background = BackgroundLight,
            onBackground = OnBackgroundLight,
            surface = SurfaceLight,
            onSurface = OnBackgroundLight,
            surfaceVariant = SurfaceVariantLight,
            onSurfaceVariant = OnBackgroundLight,
            outline = OutlineLight,
            outlineVariant = OutlineVariantLight
        )
    }
}
