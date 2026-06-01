package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.BackHandler
import com.example.statistics.StatsEngine
import com.example.ui.components.StatCard
import com.example.ui.components.StatTextField
import com.example.ui.viewmodel.StatsViewModel
import kotlin.math.abs

import com.example.ui.screens.MatrixCalculatorScreen

// Categories structure
data class ToolCategory(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val AccentColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorsScreen(
    viewModel: StatsViewModel,
    onSubpageActive: (Boolean) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedCategoryId) {
        onSubpageActive(selectedCategoryId != null)
    }

    BackHandler(enabled = selectedCategoryId != null) {
        selectedCategoryId = null
    }

    val sharedNumbers by viewModel.sharedNumbers.collectAsStateWithLifecycle()

    val categories = listOf(
        ToolCategory("descriptive", "Descriptive Statistics", "Mean, median, variance, std dev, range, shapes", Icons.Default.Functions, Color(0xFF3B82F6)),
        ToolCategory("probability", "Probability", "Classical events, combinations, factorials & outcomes", Icons.Default.Casino, Color(0xFFE11D48)),
        ToolCategory("distributions", "Distributions", "Binomial, Poisson, normal density calculators", Icons.Default.BarChart, Color(0xFFEC4899)),
        ToolCategory("hypothesis", "Hypothesis Testing", "One-sample t-test, Two-sample Welch, significance", Icons.Default.QueryStats, Color(0xFF10B981)),
        ToolCategory("regression", "Regression & Correlation", "Pearson correlation index and linear fit lines", Icons.Default.Timeline, Color(0xFF8B5CF6)),
        ToolCategory("anova", "ANOVA", "One-way F variance ratios comparison", Icons.Default.GridOn, Color(0xFFF59E0B)),
        ToolCategory("matrix", "Matrix Calculator", "Solvers, trace, eigenvalues, inverse, RREF, product", Icons.Default.Calculate, Color(0xFF14B8A6)),
        ToolCategory("advanced", "Advanced Tools", "Non-parametric tests, Monte Carlo & Sample Size", Icons.Default.Psychology, Color(0xFF64748B))
    )

    // Filter categories or list based on query
    val filteredCategories = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            categories
        } else {
            categories.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    AnimatedContent(
        targetState = selectedCategoryId,
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
            } else {
                (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
            }
        },
        label = "ToolsTransition"
    ) { currentCatId ->
        if (currentCatId == null) {
            // Main Category Grid view screen
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Research Toolkits", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Select a scientific toolkit below to compute parameters", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp)
                ) {
                    // Modern clean Search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        placeholder = { Text("Search tools (e.g. Mean, ANOVA, t-test)", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, "Search") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    )

                    // 2-Column visual layout of the tool category cards
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredCategories) { cat ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clickable { selectedCategoryId = cat.id },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier.size(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = cat.icon,
                                            contentDescription = cat.title,
                                            tint = cat.AccentColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = cat.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = cat.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            lineHeight = 11.sp,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (currentCatId == "matrix") {
            MatrixCalculatorScreen(
                onBack = { selectedCategoryId = null }
            )
        } else {
            // Details view for selected tool category
            val catDef = categories.first { it.id == currentCatId }
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(catDef.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Interactive scientific stats executor", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { selectedCategoryId = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to toolkit list")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentCatId) {
                        "descriptive" -> DescriptiveCalculator(sharedNumbers)
                        "probability" -> SimpleProbabilityCalculator()
                        "distributions" -> ProbabilityCalculator()
                        "hypothesis" -> InferentialCalculator(viewModel)
                        "regression" -> RegressionCalculator(viewModel)
                        "anova" -> AnovaCalculator()
                        "advanced" -> AdvancedToolsSelector()
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// INDIVIDUAL CALCULATOR VIEW PANELS
// -------------------------------------------------------------

@Composable
fun ProbabilityCalculator() {
    var lambdaInput by remember { mutableStateOf("3.5") }
    var tTrials by remember { mutableStateOf("15") }
    var sProb by remember { mutableStateOf("0.4") }
    var successCount by remember { mutableStateOf("6") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Binomial Distribution PMF", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            StatCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTextField(value = tTrials, onValueChange = { tTrials = it }, label = "Total Trials (n)", modifier = Modifier.weight(1f))
                    StatTextField(value = sProb, onValueChange = { sProb = it }, label = "Probability (p)", modifier = Modifier.weight(1f))
                    StatTextField(value = successCount, onValueChange = { successCount = it }, label = "Successes (k)", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))

                val n = tTrials.toIntOrNull() ?: 15
                val p = sProb.toDoubleOrNull() ?: 0.4
                val k = successCount.toIntOrNull() ?: 6

                if (n > 0 && p in 0.0..1.0 && k in 0..n) {
                    val pExact = StatsEngine.binomialProbability(k, n, p)
                    val pCdf = StatsEngine.binomialCdf(k, n, p)
                    ResultDisplayBox(
                        results = listOf(
                            "Exact Probability P(X = k)" to String.format("%.5f", pExact),
                            "Cumulative Probability P(X ≤ k)" to String.format("%.5f", pCdf)
                        )
                    )
                } else {
                    Text("Enter valid binomial coordinates (p bounds [0,1], k <= n).", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        item {
            Text("Poisson Distribution PMF", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            StatCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTextField(value = lambdaInput, onValueChange = { lambdaInput = it }, label = "Average Rate (λ)", modifier = Modifier.weight(1.5f))
                    StatTextField(value = successCount, onValueChange = { successCount = it }, label = "Occurrences (k)", modifier = Modifier.weight(1.0f))
                }
                Spacer(modifier = Modifier.height(12.dp))

                val lambda = lambdaInput.toDoubleOrNull() ?: 3.5
                val k = successCount.toIntOrNull() ?: 6

                if (lambda > 0.0 && k >= 0) {
                    val pExact = StatsEngine.poissonProbability(k, lambda)
                    val pCdf = StatsEngine.poissonCdf(k, lambda)
                    ResultDisplayBox(
                        results = listOf(
                            "Exact Probability P(X = k)" to String.format("%.5f", pExact),
                            "Cumulative Probability P(X ≤ k)" to String.format("%.5f", pCdf)
                        )
                    )
                } else {
                    Text("Enter positive average rate lambda.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AnovaCalculator() {
    var rawValuesG1 by remember { mutableStateOf("12.5, 14.2, 11.8, 15.6") }
    var rawValuesG2 by remember { mutableStateOf("10.1, 11.5, 9.8, 12.2") }
    var rawValuesG3 by remember { mutableStateOf("15.2, 16.8, 14.5, 17.1") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("One-Way ANOVA (Comparison of 3 Means)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            StatCard {
                StatTextField(value = rawValuesG1, onValueChange = { rawValuesG1 = it }, label = "Group 1 Vector")
                Spacer(modifier = Modifier.height(8.dp))
                StatTextField(value = rawValuesG2, onValueChange = { rawValuesG2 = it }, label = "Group 2 Vector")
                Spacer(modifier = Modifier.height(8.dp))
                StatTextField(value = rawValuesG3, onValueChange = { rawValuesG3 = it }, label = "Group 3 Vector")

                Spacer(modifier = Modifier.height(16.dp))

                val g1 = rawValuesG1.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                val g2 = rawValuesG2.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                val g3 = rawValuesG3.split(",").mapNotNull { it.trim().toDoubleOrNull() }

                if (g1.size >= 2 && g2.size >= 2 && g3.size >= 2) {
                    val means = listOf(g1.average(), g2.average(), g3.average())
                    val grandMean = (g1.sum() + g2.sum() + g3.sum()) / (g1.size + g2.size + g3.size)
                    val dfBetween = 2
                    val dfWithin = (g1.size + g2.size + g3.size) - 3

                    // Calculate Sum of Squares Between
                    val ssb = g1.size * (g1.average() - grandMean) * (g1.average() - grandMean) +
                              g2.size * (g2.average() - grandMean) * (g2.average() - grandMean) +
                              g3.size * (g3.average() - grandMean) * (g3.average() - grandMean)

                    // Sum of Squares Within
                    var ssw = 0.0
                    g1.forEach { ssw += (it - g1.average()) * (it - g1.average()) }
                    g2.forEach { ssw += (it - g2.average()) * (it - g2.average()) }
                    g3.forEach { ssw += (it - g3.average()) * (it - g3.average()) }

                    val msb = ssb / dfBetween
                    val msw = ssw / dfWithin
                    val fStat = msb / msw
                    val pValue = 1.0 - StatsEngine.fCdf(fStat, dfBetween.toDouble(), dfWithin.toDouble())

                    ResultDisplayBox(
                        results = listOf(
                            "Grand Mean of all samples" to String.format("%.4f", grandMean),
                            "Degrees of freedom (DF_between / DF_within)" to "$dfBetween / $dfWithin",
                            "F-Statistic value" to String.format("%.4f", fStat),
                            "P-Value significance" to String.format("%.5f", pValue),
                            "Interpretation" to if (pValue < 0.05) "Reject H₀: Significant difference between sample means." else "Fail to reject H₀: No statistically significant differences."
                        )
                    )
                } else {
                    Text("Provide at least 2 decimal figures per group vector to execute ANOVA.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun NonparametricCalculator() {
    var rawVectorModel by remember { mutableStateOf("14.5, 12.8, 16.1, 15.0, 11.2, 13.9") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Single-Sample Sign Test", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            StatCard {
                StatTextField(value = rawVectorModel, onValueChange = { rawVectorModel = it }, label = "Active Sample Data Vector")
                Spacer(modifier = Modifier.height(10.dp))

                val vec = rawVectorModel.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                if (vec.isNotEmpty()) {
                    val hypothesizedMedian = 14.0
                    val greater = vec.count { it > hypothesizedMedian }
                    val nonZeroN = vec.count { it != hypothesizedMedian }

                    // Standard binomial probability evaluation
                    val pval = StatsEngine.binomialCdf(minOf(greater, nonZeroN - greater), nonZeroN, 0.5) * 2.0

                    ResultDisplayBox(
                        results = listOf(
                            "Hypothesized Median Value" to "$hypothesizedMedian",
                            "Elements greater than median (+ markers)" to "$greater",
                            "Total non-tied items" to "$nonZeroN",
                            "Two-tailed Sign Test P-Value" to String.format("%.5f", pval),
                            "Result" to if (pval < 0.05) "Statistically significant change." else "No significant median deviance."
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SimulationCalculator() {
    var nSimInputs by remember { mutableStateOf("1000") }
    var simulationResult by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Monte Carlo Normal Distribution Simulator", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            StatCard {
                StatTextField(value = nSimInputs, onValueChange = { nSimInputs = it }, label = "Number of trials (Max 10,000)")
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val cycles = nSimInputs.toIntOrNull() ?: 1000
                        val capped = minOf(10000, maxOf(10, cycles))
                        // Generate dynamic normal numbers sum averages
                        var successes = 0
                        for (i in 0 until capped) {
                            val noise = (0..11).map { Math.random() }.sum() - 6.0 // central limit theorem approximation of normal(0,1)
                            if (noise > 1.96) successes++
                        }
                        val rate = successes.toDouble() / capped
                        simulationResult = "Successfully simulated $capped trials.\n" +
                                "Simulated observations with Z > 1.96: $successes.\n" +
                                "Simulated Tail probability: ${String.format("%.4f", rate)} (Theoretical: 0.0250)"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Trigger Simulation Run")
                }

                if (simulationResult != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                            .padding(12.dp)
                    ) {
                        Text(simulationResult!!, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
fun SampleSizeCalculator() {
    var confidenceChoice by remember { mutableStateOf("0.95") }
    var marginError by remember { mutableStateOf("0.05") }
    var popVariance by remember { mutableStateOf("0.25") } // p*(1-p) worst case default

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Sample Size Target Calculator (Cochran Model)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            StatCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTextField(value = confidenceChoice, onValueChange = { confidenceChoice = it }, label = "Confidence (1-α)", modifier = Modifier.weight(1f))
                    StatTextField(value = marginError, onValueChange = { marginError = it }, label = "Margin of Error (E)", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                StatTextField(value = popVariance, onValueChange = { popVariance = it }, label = "Estimated Proportion variance (p)")

                Spacer(modifier = Modifier.height(12.dp))

                val conf = confidenceChoice.toDoubleOrNull() ?: 0.95
                val me = marginError.toDoubleOrNull() ?: 0.05
                val p = popVariance.toDoubleOrNull() ?: 0.25

                if (conf in 0.5..0.999 && me > 0.0 && p in 0.0..1.0) {
                    val alpha = 1.0 - conf
                    val zVal = StatsEngine.inverseNormalCdf(1.0 - alpha / 2.0)
                    val neededN = (zVal * zVal * p * (1.0 - p)) / (me * me)

                    ResultDisplayBox(
                        results = listOf(
                            "Computed critical Z Value" to String.format("%.4f", zVal),
                            "Required sample size N (Count)" to "${kotlin.math.ceil(neededN).toInt()} items"
                        )
                    )
                } else {
                    Text("Enter coordinates: E > 0, confidence [0.5, 0.99].", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// Reuse helper result visualizer
@Composable
fun ResultDisplayBox(results: List<Pair<String, String>>) {
    Spacer(modifier = Modifier.height(10.dp))
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
            results.forEach { (lbl, valStr) ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(valStr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

// -------------------------------------------------------------
// REQUIRED DETAILED SUB-CALCULATORS FOR REDESIGNED CATEGORIES
// -------------------------------------------------------------

@Composable
fun DescriptiveCalculator(data: List<Double>) {
    val results = remember(data) { StatsEngine.calculateDescriptive(data) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StatCard(backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Functions, "Descriptive Stats icon", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Active Home Dataset Vector",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                     "These aggregates are dynamically pulled from the numerical values defined on the Home Dashboard. Current size: ${data.size} numbers.",
                     style = MaterialTheme.typography.bodySmall,
                     color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (results == null) {
            item {
                Text(
                    text = "No samples found. Go to the Home screen to enter numeric values first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            item {
                Text("Central Tendency Measures", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val m = Modifier.weight(1f)
                    ParameterDisplayCard("Mean (μ)", String.format("%.4f", results.mean), "Average value", m)
                    ParameterDisplayCard("Median (M̃)", String.format("%.4f", results.median), "Sorted middle item", m)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val modeText = if (results.mode.isEmpty()) "None" else results.mode.joinToString(", ")
                    ParameterDisplayCard("Mode", modeText, "Most common value", Modifier.weight(1f))
                    ParameterDisplayCard("Sample Count (N)", "${results.count}", "Total items count", Modifier.weight(1f))
                }
            }

            item {
                Text("Measures of Dispersion & Shape", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val m = Modifier.weight(1f)
                    ParameterDisplayCard("Variance (s²)", String.format("%.4f", results.variance), "Deviations sum / (n-1)", m)
                    ParameterDisplayCard("Standard Dev (s)", String.format("%.4f", results.stdDev), "Standard error spread", m)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val m = Modifier.weight(1f)
                    ParameterDisplayCard("IQR", String.format("%.4f", results.iqr), "Q3 percentile - Q1", m)
                    ParameterDisplayCard("Range", String.format("%.4f", results.range), "Max - Min spread", m)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val m = Modifier.weight(1f)
                    ParameterDisplayCard("Skewness", String.format("%.4f", results.skewness), "3rd moment shape", m)
                    ParameterDisplayCard("Kurtosis", String.format("%.4f", results.kurtosis), "Tails excess load", m)
                }
            }
        }
    }
}

@Composable
fun InferentialCalculator(viewModel: StatsViewModel) {
    var activeTestType by remember { mutableStateOf(0) } // 0 = One Sample T, 1 = Two Sample Independent Welch
    val testNames = listOf("One-Sample t-test", "Two-Sample Welch-t")

    // Input fields state
    var sampleMean by remember { mutableStateOf("14.5") }
    var sampleSd by remember { mutableStateOf("2.8") }
    var sampleN by remember { mutableStateOf("30") }
    var hypothesisMean by remember { mutableStateOf("12.0") }
    var alphaVal by remember { mutableStateOf("0.05") }
    var sideChoice by remember { mutableStateOf(true) } // true = two-tailed

    // Group 2 inputs for two sample
    var g1Mean by remember { mutableStateOf("15.2") }
    var g1Sd by remember { mutableStateOf("3.1") }
    var g1N by remember { mutableStateOf("25") }
    var g2Mean by remember { mutableStateOf("12.8") }
    var g2Sd by remember { mutableStateOf("2.7") }
    var g2N by remember { mutableStateOf("28") }

    var calculatedResultText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScrollableTabRow(selectedTabIndex = activeTestType, edgePadding = 0.dp, indicator = {}) {
                testNames.forEachIndexed { i, title ->
                    Tab(
                        selected = activeTestType == i,
                        onClick = {
                            activeTestType = i
                            calculatedResultText = null
                        },
                        text = { Text(title, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        if (activeTestType == 0) { // One Sample T
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTextField(value = sampleMean, onValueChange = { sampleMean = it }, label = "Sample Mean (X̄)", modifier = Modifier.weight(1f))
                    StatTextField(value = sampleSd, onValueChange = { sampleSd = it }, label = "Sample SD (s)", modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTextField(value = sampleN, onValueChange = { sampleN = it }, label = "Sample Size (n)", modifier = Modifier.weight(1f))
                    StatTextField(value = hypothesisMean, onValueChange = { hypothesisMean = it }, label = "H₀ mean (μ₀)", modifier = Modifier.weight(1f))
                }
            }
        } else { // Two Sample Welch
            item {
                Text("Group 1 Parameters", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatTextField(value = g1Mean, onValueChange = { g1Mean = it }, label = "Mean (X̄₁)", modifier = Modifier.weight(1f))
                    StatTextField(value = g1Sd, onValueChange = { g1Sd = it }, label = "SD (s₁)", modifier = Modifier.weight(1f))
                    StatTextField(value = g1N, onValueChange = { g1N = it }, label = "Size (n₁)", modifier = Modifier.weight(1f))
                }
            }
            item {
                Text("Group 2 Parameters", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatTextField(value = g2Mean, onValueChange = { g2Mean = it }, label = "Mean (X̄₂)", modifier = Modifier.weight(1f))
                    StatTextField(value = g2Sd, onValueChange = { g2Sd = it }, label = "SD (s₂)", modifier = Modifier.weight(1f))
                    StatTextField(value = g2N, onValueChange = { g2N = it }, label = "Size (n₂)", modifier = Modifier.weight(1f))
                }
            }
        }

        // Settings row common to both
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatTextField(value = alphaVal, onValueChange = { alphaVal = it }, label = "Alpha Level (α)", modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .weight(1.2f)
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Two-Tailed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Switch(checked = sideChoice, onCheckedChange = { sideChoice = it }, modifier = Modifier.padding(start = 4.dp))
                }
            }
        }

        // Action Trigger
        item {
            Button(
                onClick = {
                    val alpha = alphaVal.toDoubleOrNull() ?: 0.05
                    if (activeTestType == 0) {
                        val mean = sampleMean.toDoubleOrNull() ?: 0.0
                        val sd = sampleSd.toDoubleOrNull() ?: 1.0
                        val n = sampleN.toIntOrNull() ?: 10
                        val h0 = hypothesisMean.toDoubleOrNull() ?: 0.0
                        val res = viewModel.runAndSaveOneSampleTTest(mean, sd, n, h0, alpha, sideChoice)
                        calculatedResultText = res.interpretation
                    } else {
                        val m1 = g1Mean.toDoubleOrNull() ?: 0.0
                        val s1 = g1Sd.toDoubleOrNull() ?: 1.0
                        val n1 = g1N.toIntOrNull() ?: 10
                        val m2 = g2Mean.toDoubleOrNull() ?: 0.0
                        val s2 = g2Sd.toDoubleOrNull() ?: 1.0
                        val n2 = g2N.toIntOrNull() ?: 10
                        val res = viewModel.runAndSaveTwoSampleTTest(m1, s1, n1, m2, s2, n2, alpha, sideChoice)
                        calculatedResultText = res.interpretation
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayArrow, "Calculate")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Execute test & Log to Database")
            }
        }

        // Display results
        if (calculatedResultText != null) {
            item {
                StatCard(backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)) {
                    Text("Statistical Calculation report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = calculatedResultText!!,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
fun RegressionCalculator(viewModel: StatsViewModel) {
    // Custom values arrays
    var inputXString by remember { mutableStateOf("1.5, 2.4, 3.1, 4.7, 5.0, 6.2, 7.8, 8.1") }
    var inputYString by remember { mutableStateOf("2.8, 4.1, 5.0, 7.9, 8.5, 9.9, 12.1, 13.0") }

    val numbersX = remember(inputXString) { inputXString.split(",").mapNotNull { it.trim().toDoubleOrNull() } }
    val numbersY = remember(inputYString) { inputYString.split(",").mapNotNull { it.trim().toDoubleOrNull() } }

    val regResult = remember(numbersX, numbersY) { StatsEngine.simpleLinearRegression(numbersX, numbersY) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Simple Linear Regression & Correlation", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            StatCard {
                StatTextField(value = inputXString, onValueChange = { inputXString = it }, label = "Predictor Vector (X)")
                Spacer(modifier = Modifier.height(8.dp))
                StatTextField(value = inputYString, onValueChange = { inputYString = it }, label = "Response Vector (Y)")

                Spacer(modifier = Modifier.height(14.dp))

                if (numbersX.size >= 3 && numbersX.size == numbersY.size && regResult != null) {
                    ResultDisplayBox(
                        results = listOf(
                            "Pearson Correlation Coefficient (r)" to String.format("%.5f", regResult.r),
                            "Coefficient of Determination (R²)" to String.format("%.4f", regResult.rSquared),
                            "Slope (β₁)" to String.format("%.5f", regResult.slope),
                            "Intercept (β₀)" to String.format("%.5f", regResult.intercept),
                            "F-Statistic Ratio / p-value" to String.format("%.4f (p = %.5f)", regResult.fStat, regResult.pValue),
                            "Computed Regression Line Equation" to "Ŷ = ${String.format("%.4f", regResult.intercept)} + ${String.format("%.4f", regResult.slope)} * X"
                        )
                    )
                } else {
                    Text(
                        text = "Verify vectors are of equal sizes and have at least 3 elements.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun ParameterDisplayCard(
    title: String,
    value: String,
    formula: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(formula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun SimpleProbabilityCalculator() {
    var rawN by remember { mutableStateOf("10") }
    var rawK by remember { mutableStateOf("3") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Classical Probability Tools", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Compute partitions, selections, combinations (nCr) and permutations (nPr).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))

            StatCard {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTextField(value = rawN, onValueChange = { rawN = it }, label = "Total items (n)", modifier = Modifier.weight(1f))
                    StatTextField(value = rawK, onValueChange = { rawK = it }, label = "Selected items (k)", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(16.dp))

                val n = rawN.toIntOrNull() ?: 10
                val k = rawK.toIntOrNull() ?: 3

                if (n in 1..100 && k in 0..n) {
                    val nCr = StatsEngine.combinations(n, k)
                    val nPr = StatsEngine.permutations(n, k)
                    
                    ResultDisplayBox(
                        results = listOf(
                            "Combinations nCr (Subset Choice)" to String.format("%.0f subsets", nCr),
                            "Permutations nPr (Ordered Layout)" to String.format("%.0f lineups", nPr),
                            "Probability of matching choice (1 / nCr)" to String.format("%.6f%%", (1.0 / nCr) * 100.0)
                        )
                    )
                } else {
                    Text("Please verify sizes: n in [1, 100], and k <= n.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AdvancedToolsSelector() {
    var activeSubTool by remember { mutableStateOf(0) } // 0 = Nonparametric, 1 = Monte Carlo, 2 = Power analysis

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TabRow(
            selectedTabIndex = activeSubTool,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Tab(
                selected = activeSubTool == 0,
                onClick = { activeSubTool = 0 },
                text = { Text("Rank Tests", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeSubTool == 1,
                onClick = { activeSubTool = 1 },
                text = { Text("Monte Carlo", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeSubTool == 2,
                onClick = { activeSubTool = 2 },
                text = { Text("Power & Sample", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeSubTool) {
                0 -> NonparametricCalculator()
                1 -> SimulationCalculator()
                2 -> SampleSizeCalculator()
            }
        }
    }
}

