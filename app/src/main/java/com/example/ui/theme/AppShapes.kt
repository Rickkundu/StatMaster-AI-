package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object AppShapes {
    val None = RoundedCornerShape(0.dp)
    val Small = RoundedCornerShape(8.dp)
    val Medium = RoundedCornerShape(12.dp)
    val Large = RoundedCornerShape(16.dp)
    val XLarge = RoundedCornerShape(24.dp)
    val Full = RoundedCornerShape(50.dp)

    val scale = Shapes(
        small = Small,
        medium = Medium,
        large = Large,
        extraLarge = XLarge
    )
}
