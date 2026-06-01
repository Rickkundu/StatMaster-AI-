package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    content: @Composable ColumnScope.() -> Unit
) {
    var cardModifier = modifier
        .fillMaxWidth()
        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        .background(backgroundColor, RoundedCornerShape(16.dp))
        .padding(16.dp)

    if (onClick != null) {
        cardModifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .background(backgroundColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    }

    Column(
        modifier = cardModifier,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isErroneous: Boolean = false,
    supportingText: String? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        isError = isErroneous,
        supportingText = supportingText?.let { { Text(it, color = if (isErroneous) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) } },
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun StatSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (action != null) {
            action()
        }
    }
}

/**
 * Custom line/density curve graph painted onto canvas.
 */
@Composable
fun StatsLineChart(
    points: List<Offset>, // normalized points between 0.0 & 1.0 (X & Y)
    modifier: Modifier = Modifier,
    curveColor: Color = CurveNormal,
    shadedBrush: Brush? = Brush.verticalGradient(listOf(CurveNormal.copy(alpha = 0.4f), Color.Transparent)),
    xLabelMin: String = "0.0",
    xLabelMax: String = "1.0",
    yLabelMin: String = "0.0",
    yLabelMax: String = "Max",
    drawShading: Boolean = true
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pWidth = size.width
                val pHeight = size.height

                // 1. Draw Grid lines
                val gridAlpha = 0.15f
                drawLine(Color.Gray, Offset(0f, 0f), Offset(pWidth, 0f), strokeWidth = 1f, alpha = gridAlpha)
                drawLine(Color.Gray, Offset(0f, pHeight * 0.25f), Offset(pWidth, pHeight * 0.25f), strokeWidth = 1f, alpha = gridAlpha)
                drawLine(Color.Gray, Offset(0f, pHeight * 0.5f), Offset(pWidth, pHeight * 0.5f), strokeWidth = 1f, alpha = gridAlpha)
                drawLine(Color.Gray, Offset(0f, pHeight * 0.75f), Offset(pWidth, pHeight * 0.75f), strokeWidth = 1f, alpha = gridAlpha)
                drawLine(Color.Gray, Offset(0f, pHeight), Offset(pWidth, pHeight), strokeWidth = 2f, alpha = 0.4f)

                // Vertical grids
                drawLine(Color.Gray, Offset(pWidth * 0.25f, 0f), Offset(pWidth * 0.25f, pHeight), strokeWidth = 1f, alpha = gridAlpha)
                drawLine(Color.Gray, Offset(pWidth * 0.5f, 0f), Offset(pWidth * 0.5f, pHeight), strokeWidth = 1f, alpha = gridAlpha)
                drawLine(Color.Gray, Offset(pWidth * 0.75f, 0f), Offset(pWidth * 0.75f, pHeight), strokeWidth = 1f, alpha = gridAlpha)

                if (points.size > 1) {
                    val path = Path()
                    val shadePath = Path()

                    val firstPoint = points.first()
                    path.moveTo(firstPoint.x * pWidth, pHeight - (firstPoint.y * pHeight))
                    shadePath.moveTo(firstPoint.x * pWidth, pHeight)
                    shadePath.lineTo(firstPoint.x * pWidth, pHeight - (firstPoint.y * pHeight))

                    for (i in 1 until points.size) {
                        val pt = points[i]
                        val cx = pt.x * pWidth
                        val cy = pHeight - (pt.y * pHeight)
                        path.lineTo(cx, cy)
                        shadePath.lineTo(cx, cy)
                    }

                    // Complete shading shape
                    val lastPoint = points.last()
                    shadePath.lineTo(lastPoint.x * pWidth, pHeight)
                    shadePath.close()

                    if (drawShading && shadedBrush != null) {
                        drawPath(shadePath, shadedBrush)
                    }
                    drawPath(path, curveColor, style = Stroke(width = 5f))
                }
            }

            // Title/Labels layer
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(yLabelMax, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(xLabelMin, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(xLabelMax, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/**
 * Coordinates and Regression Plot model
 */
@Composable
fun StatsScatterPlot(
    xData: List<Double>,
    yData: List<Double>,
    modifier: Modifier = Modifier,
    plotTitle: String = "Scatterplot",
    slope: Double? = null,
    intercept: Double? = null
) {
    if (xData.isEmpty() || yData.isEmpty()) {
         Box(modifier = modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
             Text("No graphical data available")
         }
         return
    }

    val minX = xData.minOrNull() ?: 0.0
    val maxX = xData.maxOrNull() ?: 1.0
    val rx = if (maxX != minX) maxX - minX else 1.0
    val paddingX = rx * 0.1 // pad 10% along edges

    val minY = yData.minOrNull() ?: 0.0
    val maxY = yData.maxOrNull() ?: 1.0
    val ry = if (maxY - minY != 0.0) maxY - minY else 1.0
    val paddingY = ry * 0.1

    val finalMinX = minX - paddingX
    val finalMaxX = maxX + paddingX
    val finalMinY = minY - paddingY
    val finalMaxY = maxY + paddingY

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw X and Y Axes
                drawLine(Color.Gray.copy(alpha = 0.5f), Offset(0f, h), Offset(w, h), strokeWidth = 3f)
                drawLine(Color.Gray.copy(alpha = 0.5f), Offset(0f, 0f), Offset(0f, h), strokeWidth = 3f)

                // Draw standard grid
                for (i in 1..3) {
                    val fy = (i / 4.0)
                    drawLine(Color.Gray.copy(alpha = 0.1f), Offset(0f, (fy * h).toFloat()), Offset(w, (fy * h).toFloat()), strokeWidth = 1f)
                    drawLine(Color.Gray.copy(alpha = 0.1f), Offset((fy * w).toFloat(), 0f), Offset((fy * w).toFloat(), h), strokeWidth = 1f)
                }

                // Plot Dots
                for (idx in xData.indices) {
                    val px = xData[idx]
                    val py = yData[idx]

                    val screenX = ((px - finalMinX) / (finalMaxX - finalMinX) * w).toFloat()
                    val screenY = (h - ((py - finalMinY) / (finalMaxY - finalMinY) * h)).toFloat()

                    // Ensure within bounds
                    if (screenX in 0f..w && screenY in 0f..h) {
                        drawCircle(
                            color = CurveNormal,
                            radius = 8f,
                            center = Offset(screenX, screenY)
                        )
                    }
                }

                // Draw slope/intercept regression line if present
                if (slope != null && intercept != null) {
                    val x1 = finalMinX
                    val y1 = slope * x1 + intercept
                    val x2 = finalMaxX
                    val y2 = slope * x2 + intercept

                    val sX1 = 0f
                    val sY1 = (h - ((y1 - finalMinY) / (finalMaxY - finalMinY) * h)).toFloat()
                    val sX2 = w
                    val sY2 = (h - ((y2 - finalMinY) / (finalMaxY - finalMinY) * h)).toFloat()

                    drawLine(
                        color = CurveF,
                        start = Offset(sX1, sY1),
                        end = Offset(sX2, sY2),
                        strokeWidth = 4f
                    )
                }
            }

            // Labels overlay
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(plotTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    Text(String.format("Y_max: %.2f", finalMaxY), style = MaterialTheme.typography.bodySmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.weight(1f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(String.format("XMin: %.2f", finalMinX), style = MaterialTheme.typography.bodySmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(String.format("XMax: %.2f", finalMaxX), style = MaterialTheme.typography.bodySmall, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/**
 * Quick Markdown formatter for AI answers
 */
@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier
) {
    val lines = text.split("\n")
    Column(modifier = modifier.fillMaxWidth()) {
        for (line in lines) {
            when {
                line.startsWith("### ") -> {
                    Text(
                        text = line.replace("### ", ""),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                }
                line.startsWith("## ") -> {
                    Text(
                        text = line.replace("## ", ""),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
                    )
                }
                line.startsWith("# ") -> {
                    Text(
                        text = line.replace("# ", ""),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
                    )
                }
                line.trim().startsWith("•") || line.trim().startsWith("*") -> {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("•  ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = line.trim().substring(1).trim(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                line.isBlank() -> {
                    Spacer(modifier = Modifier.height(6.dp))
                }
                else -> {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}
