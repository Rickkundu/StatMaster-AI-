package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text

@Composable
fun StatMasterLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val isDark = isSystemInDarkTheme()
    val primaryColor = if (isDark) Color(0xFF60A5FA) else Color(0xFF0061A4)
    val accentColor = Color(0xFF14B8A6) // Soft Teal
    val curveColor = primaryColor.copy(alpha = 0.8f)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // We draw a gorgeous Bell Curve with AI data nodes
        Canvas(modifier = Modifier.size(size)) {
            val width = size.toPx()
            val height = size.toPx()

            // 1. Draw Bell Curve
            val path = Path()
            val startX = 0f
            val endX = width
            val centerY = height * 0.75f
            
            path.moveTo(startX, centerY)
            // Draw smooth normal distribution bell curve
            path.cubicTo(
                width * 0.35f, centerY,
                width * 0.4f, height * 0.2f,
                width * 0.5f, height * 0.2f
            )
            path.cubicTo(
                width * 0.6f, height * 0.2f,
                width * 0.65f, centerY,
                endX, centerY
            )
            
            drawPath(
                path = path,
                color = curveColor,
                style = Stroke(width = 4.dp.toPx())
            )

            // 2. Draw Data Node point at the peak
            drawCircle(
                color = accentColor,
                radius = 3.5.dp.toPx(),
                center = Offset(width * 0.5f, height * 0.2f)
            )

            // Draw left-right lower data nodes
            drawCircle(
                color = primaryColor,
                radius = 2.dp.toPx(),
                center = Offset(width * 0.25f, height * 0.58f)
            )
            drawCircle(
                color = primaryColor,
                radius = 2.dp.toPx(),
                center = Offset(width * 0.75f, height * 0.58f)
            )
        }

        // 3. Render Sigma symbol (Σ) cleanly in the absolute center bottom/middle
        Text(
            text = "Σ",
            color = if (isDark) Color.White else Color(0xFF0F172A),
            fontSize = (size.value * 0.35f).sp,
            fontWeight = FontWeight.Black
        )
    }
}
