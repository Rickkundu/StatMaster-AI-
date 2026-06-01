package com.example.ui.theme

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset

object AppAnimations {
    // Duration Tokens
    const val Instant = 0
    const val Fast = 150
    const val Normal = 250
    const val Slow = 350
    const val Gentle = 500

    // Easing specs
    val StandardEasing: Easing = FastOutSlowInEasing
    val DecelerateEasing: Easing = LinearOutSlowInEasing
    val AccelerateEasing: Easing = FastOutLinearInEasing

    // Spring animations
    fun <T> springDefault(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    fun <T> springLowBouncy(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> springResponsive(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    // Animated content transition helpers
    fun <T> tweenStandard(duration: Int = Normal) = tween<T>(
        durationMillis = duration,
        easing = StandardEasing
    )

    fun <T> tweenDecelerate(duration: Int = Normal) = tween<T>(
        durationMillis = duration,
        easing = DecelerateEasing
    )

    fun <T> tweenAccelerate(duration: Int = Normal) = tween<T>(
        durationMillis = duration,
        easing = AccelerateEasing
    )
}
