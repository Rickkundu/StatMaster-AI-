package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.StatsViewModel

enum class GraphTheme(
    val title: String,
    val bg: Color,
    val grid: Color,
    val axis: Color,
    val curve: Color,
    val accent: Color,
    val isDark: Boolean
) {
    DESMOS_NOIR(
        "Desmos Noir",
        Color(0xFF121214),
        Color(0xFF232329),
        Color(0xFF4A5568),
        Color(0xFF22D3EE), // Neon Cyan
        Color(0xFFF472B6), // Light Pink
        true
    ),
    WOLFRAM_COBALT(
        "Wolfram Cobalt",
        Color(0xFF0F172A),
        Color(0xFF1E293B),
        Color(0xFF64748B),
        Color(0xFFEC4899), // Fluorescent Pink
        Color(0xFFF59E0B), // Golden Amber
        true
    ),
    PAPER_BLUEPRINT(
        "Blueprint Cream",
        Color(0xFFFDFBF7),
        Color(0xFFE2E8F0),
        Color(0xFF94A3B8),
        Color(0xFF1D4ED8), // Royal Blue
        Color(0xFFDC2626), // Crimson Axis
        false
    )
}

enum class CurveType(val title: String, val formulaStr: String) {
    NORMAL_BELL("Normal Bell (Gaussian)", "f(x) = (1 / (σ√2π)) * e^(-0.5 * ((x-μ)/σ)^2)"),
    STUDENT_T("Student's T-Curve", "f(t) = C * (1 + (t²/ν)) ^ (-(ν+1)/2)"),
    CHI_SQUARE("Chi-Square (χ²)", "f(x) = (x^(k/2 - 1) * e^(-x/2)) / (2^(k/2) * Γ(k/2))"),
    F_DIST("Snedecor's F-Ratio", "f(x) = (v1/v2)^(v1/2) * x^(v1/2-1) / [ B(v1/2,v2/2) * (1 + v1*x/v2)^((v1+v2)/2) ]"),
    POISSON_STEPS("Poisson Process Frequencies", "P(k) = (λ^k * e^-λ) / k!"),
    LINEAR_REGRESSION("Bivariate Linear Slope", "y = β₀ + β₁x + ε")
}

@Composable
fun GraphingLabScreen(viewModel: StatsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedCurve by remember { mutableStateOf(CurveType.NORMAL_BELL) }
    var selectedTheme by remember { mutableStateOf(GraphTheme.DESMOS_NOIR) }

    // Plot parameters driven by interactive sliders
    var paramMean by remember { mutableStateOf(50f) }      // Serves as Mean (μ), lambda (λ) or Regression Y-Intercept (β₀)
    var paramScale by remember { mutableStateOf(15f) }     // Serves as Standard Deviation (σ), DF (ν), or Regression Slope (β₁)
    var paramSecondaryDf by remember { mutableStateOf(10f) } // Serves as second DF (v2) for F Distribution

    // Interactive Drag Coordinate Tracing
    var tracerRatioX by remember { mutableStateOf(0.5f) } // horizontal position coefficient (0f to 1f)
    var isDragging by remember { mutableStateOf(false) }

    // Re-initialize parameter ranges nicely on Curve Type modifications
    LaunchedEffect(selectedCurve) {
        when (selectedCurve) {
            CurveType.NORMAL_BELL -> {
                paramMean = 50f
                paramScale = 15f
            }
            CurveType.STUDENT_T -> {
                paramMean = 0f    // Centered at 0
                paramScale = 4f   // Degrees of freedom (v)
            }
            CurveType.CHI_SQUARE -> {
                paramMean = 4f    // Degrees of Freedom k
                paramScale = 1f   // Unused
            }
            CurveType.F_DIST -> {
                paramMean = 5f    // df1
                paramScale = 5f   // df2
            }
            CurveType.POISSON_STEPS -> {
                paramMean = 5f    // Event rate lambda (λ)
                paramScale = 1f   // Unused
            }
            CurveType.LINEAR_REGRESSION -> {
                paramMean = 30f   // β₀ intercept
                paramScale = 1.2f // β₁ slope
            }
        }
        tracerRatioX = 0.5f
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Topic Selector Catalog Bar
        item {
            ScrollableTabRow(
                selectedTabIndex = selectedCurve.ordinal,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                CurveType.values().forEach { curveItem ->
                    Tab(
                        selected = selectedCurve == curveItem,
                        onClick = { selectedCurve = curveItem },
                        text = {
                            Text(
                                text = curveItem.title,
                                fontWeight = if (selectedCurve == curveItem) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }
        }

        // Beautiful Desmos-style plotting canvas frame with full tracing badge overlay
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            RoundedCornerShape(24.dp)
                        )
                ) {
                    // Coordinates tracer overlay chip info
                    val computedTraceValues = getComputedTraceValues(
                        selectedCurve,
                        tracerRatioX,
                        paramMean,
                        paramScale,
                        paramSecondaryDf
                    )

                    Surface(
                        color = selectedTheme.bg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Render Native Canvas coordinate mesh
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { isDragging = true },
                                            onDragEnd = { isDragging = false },
                                            onDragCancel = { isDragging = false },
                                            onDrag = { change, _ ->
                                                val normX = change.position.x / size.width.toFloat()
                                                tracerRatioX = normX.coerceIn(0.01f, 0.99f)
                                            }
                                        )
                                    }
                                    .pointerInput(Unit) {
                                        detectTapGestures { offset ->
                                            val normX = offset.x / size.width.toFloat()
                                            tracerRatioX = normX.coerceIn(0.01f, 0.99f)
                                        }
                                    }
                            ) {
                                val w = size.width
                                val h = size.height

                                // Theme styling references
                                val gridColor = selectedTheme.grid
                                val axisColor = selectedTheme.axis
                                val curveColor = selectedTheme.curve
                                val accentColor = selectedTheme.accent

                                // 1. Draw Mesh grids
                                val gridGapX = w / 10f
                                val gridGapY = h / 8f
                                for (i in 1..10) {
                                    val x = gridGapX * i
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(x, 0f),
                                        end = Offset(x, h),
                                        strokeWidth = 1f
                                    )
                                }
                                for (i in 1..8) {
                                    val y = gridGapY * i
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = 1f
                                    )
                                }

                                // 2. Draw Focus Core Axis Lines
                                val originY = h * 0.85f // Lower baseline grid
                                drawLine(
                                    color = axisColor,
                                    start = Offset(0f, originY),
                                    end = Offset(w, originY),
                                    strokeWidth = 3f
                                )
                                // Vertical centerline Y axis for centered tests (Normal and Student T)
                                val originX = if (selectedCurve == CurveType.STUDENT_T) w * 0.5f else w * 0.15f
                                drawLine(
                                    color = axisColor,
                                    start = Offset(originX, 0f),
                                    end = Offset(originX, h),
                                    strokeWidth = 2f
                                )

                                // 3. Draw Dynamic Curves depending on estimator selection
                                drawSelectedCurvePath(
                                    canvasWidth = w,
                                    canvasHeight = h,
                                    originX = originX,
                                    originY = originY,
                                    curveType = selectedCurve,
                                    param1 = paramMean,
                                    param2 = paramScale,
                                    paramSecondaryDf = paramSecondaryDf,
                                    curveColor = curveColor,
                                    accentColor = accentColor
                                )

                                // 4. Draw active trace coordinate reticle
                                val tracerPixelX = w * tracerRatioX
                                val tracerPixelY = getCurvePixelY(
                                    tracerRatioX = tracerRatioX,
                                    canvasWidth = w,
                                    canvasHeight = h,
                                    originX = originX,
                                    originY = originY,
                                    curveType = selectedCurve,
                                    param1 = paramMean,
                                    param2 = paramScale,
                                    paramSecondaryDf = paramSecondaryDf
                                )

                                drawCircle(
                                    color = accentColor,
                                    radius = 7.dp.toPx(),
                                    center = Offset(tracerPixelX, tracerPixelY),
                                    style = Stroke(width = 3.dp.toPx())
                                )
                                drawCircle(
                                    color = curveColor,
                                    radius = 4.dp.toPx(),
                                    center = Offset(tracerPixelX, tracerPixelY)
                                )
                            }

                            // Glassmorphic floating tooltip overlay presenting $(x, y)$ coordinates in responsive UI
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selectedTheme.isDark) {
                                            Color.Black.copy(alpha = 0.7f)
                                        } else {
                                            Color.White.copy(alpha = 0.85f)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        selectedTheme.grid.copy(alpha = 0.6f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "TRACER CURSOR COORDINATES",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = selectedTheme.axis,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = "x = ${String.format("%.3f", computedTraceValues.first)}",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = selectedTheme.curve
                                        )
                                        Text(
                                            text = "y = ${String.format("%.4f", computedTraceValues.second)}",
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = selectedTheme.accent
                                        )
                                    }
                                }
                            }

                            // Floating visual theme selector inside the plotting area
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(selectedTheme.axis.copy(alpha = 0.15f))
                                    .clickable {
                                        val curIdx = selectedTheme.ordinal
                                        val nextIdx = (curIdx + 1) % GraphTheme.values().size
                                        selectedTheme = GraphTheme.values()[nextIdx]
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Themes",
                                        tint = selectedTheme.curve,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = selectedTheme.title,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedTheme.isDark) Color.White else Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Control Slides Panel for interactive parameter tweaks
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Real-Time Adjustments",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = selectedCurve.formulaStr,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    when (selectedCurve) {
                        CurveType.NORMAL_BELL -> {
                            // u (mean) and variance slider
                            ParameterSlider(
                                title = "Central Mean (μ)",
                                value = paramMean,
                                range = 20f..80f,
                                onValueChange = { paramMean = it },
                                displayValue = String.format("%.1f", paramMean)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            ParameterSlider(
                                title = "Spread Scaling Standard Deviation (σ)",
                                value = paramScale,
                                range = 5f..30f,
                                onValueChange = { paramScale = it },
                                displayValue = String.format("%.1f", paramScale)
                            )
                        }
                        CurveType.STUDENT_T -> {
                            ParameterSlider(
                                title = "Degrees of Freedom (ν)",
                                value = paramScale,
                                range = 1f..32f,
                                onValueChange = { paramScale = it },
                                displayValue = "${paramScale.toInt()}"
                            )
                            Text(
                                text = "Notice how higher values simulate normal Gaussian distribution; lower degrees of freedom thicken tails to accommodate outlying values.",
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        CurveType.CHI_SQUARE -> {
                            ParameterSlider(
                                title = "df Degrees of Freedom (k)",
                                value = paramMean,
                                range = 1f..15f,
                                onValueChange = { paramMean = it },
                                displayValue = "${paramMean.toInt()}"
                            )
                        }
                        CurveType.F_DIST -> {
                            ParameterSlider(
                                title = "Numerator Degrees of Freedom (d₁)",
                                value = paramMean,
                                range = 1f..16f,
                                onValueChange = { paramMean = it },
                                displayValue = "${paramMean.toInt()}"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            ParameterSlider(
                                title = "Denominator Degrees of Freedom (d₂)",
                                value = paramSecondaryDf,
                                range = 1f..16f,
                                onValueChange = { paramSecondaryDf = it },
                                displayValue = "${paramSecondaryDf.toInt()}"
                            )
                        }
                        CurveType.POISSON_STEPS -> {
                            ParameterSlider(
                                title = "Occurrences Rate Mean (λ)",
                                value = paramMean,
                                range = 1f..12f,
                                onValueChange = { paramMean = it },
                                displayValue = String.format("%.1f", paramMean)
                            )
                        }
                        CurveType.LINEAR_REGRESSION -> {
                            ParameterSlider(
                                title = "Y-Intercept Offset (β₀)",
                                value = paramMean,
                                range = 10f..60f,
                                onValueChange = { paramMean = it },
                                displayValue = String.format("%.1f", paramMean)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            ParameterSlider(
                                title = "Regression Slope Estimate (β₁)",
                                value = paramScale,
                                range = -2.5f..2.5f,
                                onValueChange = { paramScale = it },
                                displayValue = String.format("%.2f", paramScale)
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Calculations & Mathematical Property Sheets (Wolfram Style)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Analysis Properties",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ESTIMATOR MATHEMATICAL PROPERTIES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val factsList = getEstimatorsFacts(selectedCurve, paramMean, paramScale, paramSecondaryDf)
                    factsList.forEach { fact ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                "•",
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(
                                text = fact,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Link with sandboxed offline R environment to run compilations
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val rScript = getGeneratedRScript(selectedCurve, paramMean, paramScale, paramSecondaryDf)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E24))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color(0xFF2E2E38), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Code,
                                        contentDescription = null,
                                        tint = Color(0xFF38BDF8),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "MATHEMATICAL R-PLOT CODE",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE2E8F0)
                                )
                            }

                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(rScript))
                                    Toast.makeText(context, "Copied R Plot Script!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = Color(0xFFA0AEC0),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Visual R code representation
                        Text(
                            text = rScript,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFFA7F3D0), // Soft green monospace content
                            lineHeight = 15.sp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.setREditorPresetCode(rScript)
                                viewModel.navigateToSubScreen("r_workspace")
                                Toast.makeText(context, "Exported script to R workspace console!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3B82F6),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Instantly Compile and Run Plot",
                                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParameterSlider(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    displayValue: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = displayValue,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// Logic calculations for grid curves
fun DrawScope.drawSelectedCurvePath(
    canvasWidth: Float,
    canvasHeight: Float,
    originX: Float,
    originY: Float,
    curveType: CurveType,
    param1: Float,
    param2: Float,
    paramSecondaryDf: Float,
    curveColor: Color,
    accentColor: Color
) {
    val steps = 140
    val path = Path()

    when (curveType) {
        CurveType.NORMAL_BELL -> {
            // Normal PDF
            val meanX = canvasWidth * (param1 / 100f)
            val sdWidth = param2 * (canvasWidth / 350f)
            val peakY = canvasHeight * 0.45f

            for (i in 0..steps) {
                val x = (canvasWidth / steps) * i
                val diff = (x - meanX) / sdWidth
                val exponent = -0.5 * (diff * diff)
                val y = originY - (Math.exp(exponent).toFloat() * peakY)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
        }
        CurveType.STUDENT_T -> {
            // Student t approximates bell but with fatter tails
            val df = param2.toDouble().coerceAtLeast(1.0)
            val center = canvasWidth * 0.5f
            val spread = 45f * (canvasWidth / 350f)
            val peakY = canvasHeight * 0.42f

            for (i in 0..steps) {
                val x = (canvasWidth / steps) * i
                val tVal = (x - center) / spread
                // t pdf proportional term: (1 + t^2 / df)^(-(df+1)/2)
                val exponent = -(df + 1.0) / 2.0
                val ratio = 1.0 + (tVal * tVal) / df
                val y = originY - (Math.pow(ratio, exponent).toFloat() * peakY)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
        }
        CurveType.CHI_SQUARE -> {
            // Asymmetric, skewed right, x > 0
            val df = param1.toDouble().coerceAtLeast(1.0)
            val unitScale = canvasWidth * 0.04f
            val peakY = canvasHeight * 0.38f

            for (i in 0..steps) {
                val x = (canvasWidth / steps) * i
                val xVal = ((x - originX) / unitScale).toDouble()
                val y = if (xVal <= 0.0) {
                    originY
                } else {
                    // pdf: x^(k/2 - 1) * e^(-x/2)
                    val exponentTerm = Math.exp(-xVal / 2.0)
                    val powerTerm = Math.pow(xVal, (df / 2.0) - 1.0)
                    // Normalization multiplier factor to keep graph readable in viewport
                    val multiplier = if (df < 3) 1.2 else if (df < 6) 0.5 else 0.15
                    val density = (powerTerm * exponentTerm * multiplier).toFloat()
                    originY - (density * peakY).coerceAtMost(originY - 10f)
                }
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
        }
        CurveType.F_DIST -> {
            val d1 = param1.toDouble().coerceAtLeast(1.0)
            val d2 = paramSecondaryDf.toDouble().coerceAtLeast(1.0)
            val unitScale = canvasWidth * 0.05f
            val peakY = canvasHeight * 0.4f

            for (i in 0..steps) {
                val x = (canvasWidth / steps) * i
                val xVal = ((x - originX) / unitScale).toDouble()
                val y = if (xVal <= 0.01) {
                    originY
                } else {
                    // F-dist f(x) shape: x^(v1/2-1) / (v1*x + v2)^((v1+v2)/2)
                    val numeratorTerm = Math.pow(xVal, (d1 / 2.0) - 1.0)
                    val denominatorTerm = Math.pow((d1 * xVal + d2), (d1 + d2) / 2.0)
                    val factor = Math.pow(d1, d1 / 2.0) * Math.pow(d2, d2 / 2.0) * 15.0
                    val density = ((numeratorTerm / denominatorTerm) * factor).toFloat()
                    originY - (density * peakY).coerceIn(0f, originY)
                }
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
        }
        CurveType.POISSON_STEPS -> {
            // Discrete probability represented via stem/step segments
            val lam = param1.toDouble()
            val gridStep = canvasWidth / 15f
            val peakY = canvasHeight * 0.42f

            for (k in 0..14) {
                // Poisson PMF: P(k) = (lam^k * e^-lam)/factorial(k)
                val fact = getFactorial(k)
                val pmf = (Math.pow(lam, k.toDouble()) * Math.exp(-lam)) / fact
                val stemX = originX + (gridStep * k)
                val stemY = originY - (pmf.toFloat() * peakY)

                val nextStemX = originX + (gridStep * (k + 1))

                // draw step plateaus
                if (k == 0) {
                    path.moveTo(stemX, originY)
                    path.lineTo(stemX, stemY)
                } else {
                    path.lineTo(stemX, stemY)
                }
                path.lineTo(nextStemX, stemY)
                if (k == 14) {
                    path.lineTo(nextStemX, originY)
                }
            }
        }
        CurveType.LINEAR_REGRESSION -> {
            // Straight trend line
            val beta0 = param1
            val beta1 = param2
            val startY = originY - beta0
            val endY = originY - (beta0 + (canvasWidth * 0.7f * beta1))
            path.moveTo(originX, startY)
            path.lineTo(canvasWidth * 0.85f, endY)
        }
    }

    // Canvas draw path command
    drawPath(
        path = path,
        color = curveColor,
        style = Stroke(width = 8f)
    )

    // Highlight Regression dot coordinates
    if (curveType == CurveType.LINEAR_REGRESSION) {
        val dots = listOf(
            Pair(0.18f, 0.72f),
            Pair(0.38f, 0.58f),
            Pair(0.55f, 0.45f),
            Pair(0.68f, 0.38f),
            Pair(0.82f, 0.15f)
        )
        dots.forEach { dot ->
            drawCircle(
                color = accentColor,
                radius = 12f,
                center = Offset(canvasWidth * dot.first, canvasHeight * dot.second)
            )
        }
    }
}

// Trace snapping pixel computer
fun getCurvePixelY(
    tracerRatioX: Float,
    canvasWidth: Float,
    canvasHeight: Float,
    originX: Float,
    originY: Float,
    curveType: CurveType,
    param1: Float,
    param2: Float,
    paramSecondaryDf: Float
): Float {
    val pixelX = canvasWidth * tracerRatioX

    return when (curveType) {
        CurveType.NORMAL_BELL -> {
            val meanX = canvasWidth * (param1 / 100f)
            val sdWidth = param2 * (canvasWidth / 350f)
            val peakY = canvasHeight * 0.45f
            val diff = (pixelX - meanX) / sdWidth
            val exponent = -0.5 * (diff * diff)
            originY - (Math.exp(exponent).toFloat() * peakY)
        }
        CurveType.STUDENT_T -> {
            val df = param2.toDouble().coerceAtLeast(1.0)
            val center = canvasWidth * 0.5f
            val spread = 45f * (canvasWidth / 350f)
            val peakY = canvasHeight * 0.42f
            val tVal = (pixelX - center) / spread
            val exponent = -(df + 1.0) / 2.0
            val ratio = 1.0 + (tVal * tVal) / df
            originY - (Math.pow(ratio, exponent).toFloat() * peakY)
        }
        CurveType.CHI_SQUARE -> {
            val df = param1.toDouble().coerceAtLeast(1.0)
            val unitScale = canvasWidth * 0.04f
            val peakY = canvasHeight * 0.38f
            val xVal = ((pixelX - originX) / unitScale).toDouble()
            if (xVal <= 0.0) {
                originY
            } else {
                val exponentTerm = Math.exp(-xVal / 2.0)
                val powerTerm = Math.pow(xVal, (df / 2.0) - 1.0)
                val multiplier = if (df < 3) 1.2 else if (df < 6) 0.5 else 0.15
                val density = (powerTerm * exponentTerm * multiplier).toFloat()
                originY - (density * peakY).coerceAtMost(originY - 10f)
            }
        }
        CurveType.F_DIST -> {
            val d1 = param1.toDouble().coerceAtLeast(1.0)
            val d2 = paramSecondaryDf.toDouble().coerceAtLeast(1.0)
            val unitScale = canvasWidth * 0.05f
            val peakY = canvasHeight * 0.4f
            val xVal = ((pixelX - originX) / unitScale).toDouble()
            if (xVal <= 0.01) {
                originY
            } else {
                val numeratorTerm = Math.pow(xVal, (d1 / 2.0) - 1.0)
                val denominatorTerm = Math.pow((d1 * xVal + d2), (d1 + d2) / 2.0)
                val factor = Math.pow(d1, d1 / 2.0) * Math.pow(d2, d2 / 2.0) * 15.0
                val density = ((numeratorTerm / denominatorTerm) * factor).toFloat()
                originY - (density * peakY).coerceIn(0f, originY)
            }
        }
        CurveType.POISSON_STEPS -> {
            val lam = param1.toDouble()
            val gridStep = canvasWidth / 15f
            val peakY = canvasHeight * 0.42f
            // Snap to discrete bin corresponding to TracerX
            val binX = ((pixelX - originX) / gridStep).toInt().coerceIn(0, 14)
            val fact = getFactorial(binX)
            val pmf = (Math.pow(lam, binX.toDouble()) * Math.exp(-lam)) / fact
            originY - (pmf.toFloat() * peakY)
        }
        CurveType.LINEAR_REGRESSION -> {
            val beta0 = param1
            val beta1 = param2
            val rangeX = pixelX - originX
            originY - (beta0 + (rangeX * beta1))
        }
    }
}

// Convert tracer coordinates into actual mathematical $(X, Y)$ density function metrics
fun getComputedTraceValues(
    type: CurveType,
    ratioX: Float,
    p1: Float,
    p2: Float,
    secDf: Float
): Pair<Double, Double> {
    return when (type) {
        CurveType.NORMAL_BELL -> {
            val mean = p1.toDouble()
            val sd = p2.toDouble()
            // Map ratioX 0..1 to x range mean-3sd..mean+3sd
            val x = mean + (ratioX - 0.5) * 6.0 * sd
            // Gaussian density: (1/(sd*sqrt(2pi))) * exp(-0.5*((x-mean)/sd)^2)
            val exponent = -0.5 * Math.pow((x - mean) / sd, 2.0)
            val density = (1.0 / (sd * Math.sqrt(2.0 * Math.PI))) * Math.exp(exponent)
            Pair(x, density)
        }
        CurveType.STUDENT_T -> {
            val df = p2.toDouble()
            val t = (ratioX - 0.5) * 8.0 // map to t-stat range -4..4
            // t density: factor * (1 + t^2/v)^(-(v+1)/2)
            val factor = 0.3989 // approximations of raw gamma
            val density = factor * Math.pow(1.0 + (t * t) / df, -(df + 1.0) / 2.0)
            Pair(t, density)
        }
        CurveType.CHI_SQUARE -> {
            val df = p1.toDouble()
            val x = ratioX.toDouble() * 25.0 // map to chi range 0..25
            val density = if (x <= 0.0) {
                0.0
            } else {
                val num = Math.pow(x, (df / 2.0) - 1.0) * Math.exp(-x / 2.0)
                val den = Math.pow(2.0, df / 2.0) * getApproxGamma(df / 2.0)
                num / den
            }
            Pair(x, density)
        }
        CurveType.F_DIST -> {
            val d1 = p1.toDouble()
            val d2 = secDf.toDouble()
            val x = ratioX.toDouble() * 5.0 // map to F limit range 0..5
            val density = if (x <= 0.0) {
                0.0
            } else {
                val num = Math.pow(d1 * x, d1) * Math.pow(d2, d2)
                val den = Math.pow(d1 * x + d2, d1 + d2)
                val constant = x * getBetaTerm(d1 / 2.0, d2 / 2.0)
                if (constant == 0.0) 0.0 else Math.sqrt(num / den) / constant
            }
            Pair(x, density)
        }
        CurveType.POISSON_STEPS -> {
            val lam = p1.toDouble()
            // Map ratioX 0..1 to discrete k 0..15
            val k = (ratioX * 15f).toInt().coerceIn(0, 15)
            val fact = getFactorial(k)
            val pmf = (Math.pow(lam, k.toDouble()) * Math.exp(-lam)) / fact
            Pair(k.toDouble(), pmf)
        }
        CurveType.LINEAR_REGRESSION -> {
            val beta0 = p1.toDouble()
            val beta1 = p2.toDouble()
            val x = ratioX.toDouble() * 100.0 // X coordinate 0..100
            val y = beta0 + beta1 * x
            Pair(x, y)
        }
    }
}

// Statistics Wolfram facts compiler
fun getEstimatorsFacts(
    type: CurveType,
    p1: Float,
    p2: Float,
    secDf: Float
): List<String> {
    return when (type) {
        CurveType.NORMAL_BELL -> listOf(
            "Distribution: Gaussian Symmetric Bell Distribution: N(μ = ${p1.toInt()}, σ² = ${String.format("%.1f", p2 * p2)})",
            "Symmetry: Skewness is mathematically 0 (perfectly centered mode).",
            "Peak flatness: Kurtosis excess is equal to 0.",
            "Standard Width Boundaries (Empirical Rule): 68.27% of observations fall within 1 SD [${(p1 - p2).toInt()} - ${(p1 + p2).toInt()}]; 95.45% of measurements fall within 2 SD [${(p1 - (2 * p2)).toInt()} - ${(p1 + (2 * p2)).toInt()}]."
        )
        CurveType.STUDENT_T -> listOf(
            "Distribution: Student's Single Parameter t-Distribution with ν = ${p2.toInt()} degrees of freedom.",
            "Variance is specified as ν / (ν - 2) = ${if (p2 > 2) String.format("%.3f", p2 / (p2 - 2.0)) else "Infinite variance."}",
            "Concept: Tail is thicker than normal curve to capture probability of small sample outliers.",
            "Asymptotics: Converges perfectly to the Gaussian curve when degrees of freedom exceed 30."
        )
        CurveType.CHI_SQUARE -> listOf(
            "Distribution: Chi-Square (χ²) asymmetrical distribution with DF k = ${p1.toInt()}.",
            "Mean Expected Value E(X) = k = ${p1.toInt()}; Variance Var(X) = 2k = ${(p1 * 2).toInt()}.",
            "Skewness coefficient = √(8/k) = ${String.format("%.3f", Math.sqrt(8.0 / p1))}.",
            "Mode limit (peak point) occurs at x = max(0, k - 2) = ${Math.max(0, p1.toInt() - 2)}."
        )
        CurveType.F_DIST -> listOf(
            "Distribution: Snedecor's F-Distribution with shape params d₁ = ${p1.toInt()} and d₂ = ${secDf.toInt()}.",
            "Mean Expected Value (defined for d₂ > 2) = d₂ / (d₂ - 2) = ${if (secDf > 2) String.format("%.3f", secDf / (secDf - 2.0)) else "Undefined"}.",
            "Variance (defined for d₂ > 4) = [2 * d₂² * (d₁ + d₂ - 2)] / [d₁ * (d₂ - 2)² * (d₂ - 4)]",
            "Primary Academic Application: Contrasts variance ratios in Analysis of Variance (ANOVA)."
        )
        CurveType.POISSON_STEPS -> listOf(
            "Distribution: Discrete Poisson Interval Event Distribution with Event Rate Parameter λ = ${String.format("%.1f", p1)}.",
            "Properties: Mean Average E(X) equals Variance Var(X) equals λ = ${String.format("%.2f", p1)}.",
            "PMF definition: Represents the likelihood of exactly k items occurrences over set spaces/times.",
            "Probability of no events P(k = 0) = e^-λ = ${String.format("%.4f", Math.exp(-p1.toDouble()))}."
        )
        CurveType.LINEAR_REGRESSION -> listOf(
            "Regression Equations: Model intercept β₀ = ${p1.toInt()}, Model slope coefficient β₁ = ${String.format("%.2f", p2)}.",
            "Trend outcome: For every unit raise in X, the dependent variable Y ${if (p2 >= 0) "increases" else "decreases"} by ${Math.abs(p2)} units.",
            "Bivariate statistics: Fitted dots indicate sample data points distributed alongside linear trend.",
            "R-Squared (Effect Size): Illustrates the aggregate variance percentage described by the model."
        )
    }
}

// Generate matching R plot scripts for copy and compile console linkage
fun getGeneratedRScript(
    type: CurveType,
    p1: Float,
    p2: Float,
    secDf: Float
): String {
    return when (type) {
        CurveType.NORMAL_BELL -> """
# Compiled Plot of Gaussian Bell Distribution on StatMaster
mu <- ${p1.toInt()}
sigma <- ${p2.toInt()}
x <- seq(mu - 4*sigma, mu + 4*sigma, length.out=200)
y <- dnorm(x, mean=mu, sd=sigma)

# Output simulation summary
summary(x)
cat("Mode / Mean:", mu, "\n")

# Native workspace plot trigger
plot(x)
        """.trimIndent()

        CurveType.STUDENT_T -> """
# Student T tails simulation plot
df <- ${p2.toInt()}
t_stat <- seq(-4, 4, length.out=150)
y_density <- dt(t_stat, df=df)

# Print properties
cat("Degrees of Freedom:", df, "\n")
cat("Theoretical Variance:", df / (df - 2), "\n")

# Trigger plot
plot(t_stat)
        """.trimIndent()

        CurveType.CHI_SQUARE -> """
# Chi-Square distribution density curves
df_k <- ${p1.toInt()}
chi_values <- seq(0.1, 24, length.out=150)
y_density <- dchisq(chi_values, df=df_k)

# Frequency details
cat("Expected Mean value:", df_k, "\n")
cat("Variance:", 2 * df_k, "\n")

# Run plot
hist(chi_values)
        """.trimIndent()

        CurveType.F_DIST -> """
# Snedecor's F Ratio ANOVA plot simulation
df1 <- ${p1.toInt()}
df2 <- ${secDf.toInt()}
f_values <- seq(0.1, 5, length.out=150)
y_density <- df(f_values, df1=df1, df2=df2)

cat("ANOVA Ratio mean:", df2 / (df2 - 2), "\n")

# Plot curve
plot(f_values)
        """.trimIndent()

        CurveType.POISSON_STEPS -> """
# Poisson process occurrences simulation
lambda <- ${p1}
k_events <- 0:14
poisson_frequencies <- dpois(k_events, lambda=lambda)

cat("Mode Rate lambda lambda:", lambda, "\n")

# Run histogram
hist(poisson_frequencies)
        """.trimIndent()

        CurveType.LINEAR_REGRESSION -> """
# Ordinary Least Squares (OLS) Linear fit curves
# mtcars Sepal data simulation
x <- c(10, 15, 23, 31, 45, 52, 60, 75, 88, 95)
y <- ${p1} + ${p2} * x + rnorm(10, mean=0, sd=5)

# Fit linear model
model <- lm(y ~ x)
summary(model)

# Plot interactive regression coordinates
plot(x)
        """.trimIndent()
    }
}

// Math assistance helper functions
fun getFactorial(n: Int): Double {
    var result = 1.0
    for (i in 1..n) {
        result *= i
    }
    return result
}

fun getApproxGamma(z: Double): Double {
    // Lanczos Gamma Approximation
    if (z < 0.5) return Math.PI / (Math.sin(Math.PI * z) * getApproxGamma(1.0 - z))
    var curZ = z - 1.0
    val coefficients = doubleArrayOf(
        0.99999999999980993, 676.5203681218851, -1259.1392167224028,
        771.32342877765313, -176.61502916214059, 12.507343278686905,
        -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7
    )
    var sum = coefficients[0]
    for (i in 1 until coefficients.size) {
        sum += coefficients[i] / (curZ + i)
    }
    val t = curZ + coefficients.size - 1.5
    return Math.sqrt(2.0 * Math.PI) * Math.pow(t, curZ + 0.5) * Math.exp(-t) * sum
}

fun getBetaTerm(x: Double, y: Double): Double {
    return (getApproxGamma(x) * getApproxGamma(y)) / getApproxGamma(x + y)
}
