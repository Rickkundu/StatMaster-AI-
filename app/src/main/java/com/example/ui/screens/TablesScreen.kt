package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import com.example.statistics.StatsEngine
import com.example.ui.components.FullStatTableView
import com.example.ui.components.StatCard
import com.example.ui.components.StatTextField
import kotlin.math.abs

// Model representing lookups
data class TableDefinition(
    val id: String,
    val title: String,
    val description: String,
    val formulaNotation: String,
    val icon: ImageVector,
    val iconColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TablesScreen(
    onSubpageActive: (Boolean) -> Unit = {}
) {
    var activeTableId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeTableId) {
        onSubpageActive(activeTableId != null)
    }

    BackHandler(enabled = activeTableId != null) {
        activeTableId = null
    }

    val tables = listOf(
        TableDefinition("z_table", "Z Table", "Standard Normal cumulative distribution lookup", "Z ~ N(0, 1)", Icons.Default.GridOn, Color(0xFF3B82F6)),
        TableDefinition("t_table", "t Table", "Student's t-distribution critical boundary values", "t ~ t(df)", Icons.Default.QueryStats, Color(0xFF10B981)),
        TableDefinition("chisq_table", "Chi-Square Table", "Chi-squared distribution right-tail markers", "χ² ~ χ²(df)", Icons.Default.Timeline, Color(0xFFF59E0B)),
        TableDefinition("f_table", "F Table", "Variance ratio critical limits index", "F ~ F(df1, df2)", Icons.Default.SsidChart, Color(0xFF8B5CF6)),
        TableDefinition("binomial_table", "Binomial Table", "Exact probabilities for dual outcome trials", "X ~ Bin(n, p)", Icons.Default.BarChart, Color(0xFFEC4899)),
        TableDefinition("poisson_table", "Poisson Table", "Isolated events mean frequency occurrence lookup", "X ~ Pois(λ)", Icons.Default.AutoGraph, Color(0xFF06B6D4)),
        TableDefinition("critical_values", "Critical Limits", "Academic thresholds for common significance levels", "α ∈ {0.10, 0.05, 0.01}", Icons.Default.Rule, Color(0xFF64748B))
    )

    AnimatedContent(
        targetState = activeTableId,
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
            } else {
                (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
            }
        },
        label = "TableTransitions"
    ) { currentId ->
        if (currentId == null) {
            // Main clean categorical chooser
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Statistical Tables", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Reference critical values & exact probabilities", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                    )
                }
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(tables) { table ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeTableId = table.id },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier.size(40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = table.icon,
                                            contentDescription = table.title,
                                            tint = table.iconColor,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = table.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = table.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Open",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Precise Table visual detail screen
            val activeDef = tables.firstOrNull { it.id == currentId } ?: tables[0]
            TableDetailView(
                definition = activeDef,
                onBack = { activeTableId = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableDetailView(
    definition: TableDefinition,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Lookup, 1 = Full Table

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(definition.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(definition.formulaNotation, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to tables index")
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
            Text(
                text = definition.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Lookup", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Full Table", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                )
            }

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (definition.id) {
                        "z_table" -> ZTableInteractive()
                        "t_table" -> TTableInteractive()
                        "chisq_table" -> ChiSquareTableInteractive()
                        "f_table" -> FTableInteractive()
                        "binomial_table" -> BinomialTableInteractive()
                        "poisson_table" -> PoissonTableInteractive()
                        "critical_values" -> CriticalValuesTableInteractive()
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            } else {
                FullStatTableView(
                    tableId = definition.id,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Statistical calculations (Real equations)
// -------------------------------------------------------------

@Composable
fun ZTableInteractive() {
    var rawValue by remember { mutableStateOf("1.96") }
    var isInverseMode by remember { mutableStateOf(false) } // False = Z to Prob, True = Prob to Z

    StatCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Lookup Direction", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (isInverseMode) "P ➜ Critical Z" else "Z ➜ Probability", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = isInverseMode, onCheckedChange = { isInverseMode = it })
            }
        }

        StatTextField(
            value = rawValue,
            onValueChange = { rawValue = it },
            label = if (isInverseMode) "Probability Target (e.g. 0.95)" else "Z Score input (e.g. 1.96)"
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isInverseMode) {
            val p = rawValue.toDoubleOrNull() ?: 0.95
            if (p in 0.0001..0.9999) {
                val criticalZ = StatsEngine.inverseNormalCdf(p)
                ResultCard(
                    title = "Inverse Z Critical Threshold",
                    results = listOf(
                        "Right critical boundary (+Z)" to String.format("%.5f", criticalZ),
                        "Left critical boundary (-Z)" to String.format("%.5f", -criticalZ),
                        "Two-tailed interval [α = ${String.format("%.3f", (1.0-p))}]" to String.format("[-%.4f, +%.4f]", StatsEngine.inverseNormalCdf(1.0 - (1.0-p)/2.0), StatsEngine.inverseNormalCdf(1.0 - (1.0-p)/2.0))
                    )
                )
            } else {
                InvalidInputCard("Probability index must be strictly between 0 and 1.0")
            }
        } else {
            val z = rawValue.toDoubleOrNull() ?: 0.0
            val lessProb = StatsEngine.normalCdf(z)
            ResultCard(
                title = "Standard Normal Integrals",
                results = listOf(
                    "P(Z ≤ z) [Lower Cumulative]" to String.format("%.5f", lessProb),
                    "P(Z > z) [Upper Tail]" to String.format("%.5f", 1.0 - lessProb),
                    "P(-|z| ≤ Z ≤ |z|) [Two-tailed probability]" to String.format("%.5f", 1.0 - 2.0 * (1.0 - StatsEngine.normalCdf(abs(z))))
                )
            )
        }
    }
}

@Composable
fun TTableInteractive() {
    var rawT by remember { mutableStateOf("2.086") }
    var dfVal by remember { mutableStateOf("20") }
    var isInverseMode by remember { mutableStateOf(false) }

    StatCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Lookup Type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Switch(checked = isInverseMode, onCheckedChange = { isInverseMode = it })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTextField(
                value = dfVal,
                onValueChange = { dfVal = it },
                label = "Degrees of freedom (df)",
                modifier = Modifier.weight(1f)
            )
            StatTextField(
                value = rawT,
                onValueChange = { rawT = it },
                label = if (isInverseMode) "Probability Target (P)" else "t-statistic (|t|)",
                modifier = Modifier.weight(1.5f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val df = dfVal.toDoubleOrNull() ?: 20.0
        if (df >= 1.0) {
            if (isInverseMode) {
                val p = rawT.toDoubleOrNull() ?: 0.95
                if (p in 0.001..0.999) {
                    val critT = StatsEngine.inverseTCdf(p, df)
                    val alpha = 1.0 - p
                    val twoTailedCrit = StatsEngine.inverseTCdf(1.0 - alpha/2.0, df)
                    ResultCard(
                        title = "Inverse Student's t critical points",
                        results = listOf(
                            "One-tailed Critical t (${String.format("%.3f", p)})" to String.format("t = %.5f", critT),
                            "Two-tailed Critical t (α = ${String.format("%.3f", alpha)})" to String.format("± %.5f", twoTailedCrit)
                        )
                    )
                } else {
                    InvalidInputCard("Probability target P must reside within 0.001 and 0.999 limits.")
                }
            } else {
                val t = rawT.toDoubleOrNull() ?: 2.0
                val probLess = StatsEngine.tCdf(t, df)
                val alphaTwo = (1.0 - StatsEngine.tCdf(abs(t), df)) * 2.0
                ResultCard(
                    title = "Student's t cumulative probability",
                    results = listOf(
                        "P(T ≤ t) [Lower probability]" to String.format("%.5f", probLess),
                        "P(T > t) [One-tailed tail probability]" to String.format("%.5f", 1.0 - probLess),
                        "Two-tailed P-value (|T| > |t|)" to String.format("%.5f", alphaTwo)
                    )
                )
            }
        } else {
            InvalidInputCard("Degrees of freedom must be greater than or equal to 1.")
        }
    }
}

@Composable
fun ChiSquareTableInteractive() {
    var rawVal by remember { mutableStateOf("3.841") }
    var dfVal by remember { mutableStateOf("1") }
    var isInverseMode by remember { mutableStateOf(false) }

    StatCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Operation Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Switch(checked = isInverseMode, onCheckedChange = { isInverseMode = it })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTextField(
                value = dfVal,
                onValueChange = { dfVal = it },
                label = "df",
                modifier = Modifier.weight(1f)
            )
            StatTextField(
                value = rawVal,
                onValueChange = { rawVal = it },
                label = if (isInverseMode) "Probability Target" else "Chi-Square statistic",
                modifier = Modifier.weight(1.5f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val df = dfVal.toDoubleOrNull() ?: 1.0
        if (df >= 1.0) {
            if (isInverseMode) {
                val p = rawVal.toDoubleOrNull() ?: 0.95
                if (p in 0.001..0.999) {
                    val crit = StatsEngine.inverseChiSquareCdf(p, df)
                    ResultCard(
                        title = "Critical chi-squared limits",
                        results = listOf(
                            "Right-tail limit Critical (1-α)" to String.format("χ²_crit = %.4f", crit)
                        )
                    )
                } else {
                    InvalidInputCard("Probability limit must be within 0.001 and 0.999")
                }
            } else {
                val x = rawVal.toDoubleOrNull() ?: 3.84
                if (x >= 0.0) {
                    val pLess = StatsEngine.chiSquareCdf(x, df)
                    ResultCard(
                        title = "Chi-squared right tail integration",
                        results = listOf(
                            "Cumulative probability P(X² ≤ χ²)" to String.format("%.5f", pLess),
                            "Right-tail (P-Value / α-equivalent)" to String.format("%.5f", 1.0 - pLess)
                        )
                    )
                } else {
                    InvalidInputCard("Chi-Square statistic cannot be negative.")
                }
            }
        } else {
            InvalidInputCard("Degrees of freedom must be ≥ 1.")
        }
    }
}

@Composable
fun FTableInteractive() {
    var rawF by remember { mutableStateOf("4.35") }
    var df1Val by remember { mutableStateOf("10") }
    var df2Val by remember { mutableStateOf("10") }
    var isInverseMode by remember { mutableStateOf(false) }

    StatCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Operation Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Switch(checked = isInverseMode, onCheckedChange = { isInverseMode = it })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTextField(
                value = df1Val,
                onValueChange = { df1Val = it },
                label = "df1 (num)",
                modifier = Modifier.weight(1f)
            )
            StatTextField(
                value = df2Val,
                onValueChange = { df2Val = it },
                label = "df2 (den)",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        StatTextField(
            value = rawF,
            onValueChange = { rawF = it },
            label = if (isInverseMode) "Probability Target" else "F statistic value"
        )

        Spacer(modifier = Modifier.height(16.dp))

        val df1 = df1Val.toDoubleOrNull() ?: 10.0
        val df2 = df2Val.toDoubleOrNull() ?: 10.0
        if (df1 >= 1.0 && df2 >= 1.0) {
            if (isInverseMode) {
                val p = rawF.toDoubleOrNull() ?: 0.95
                if (p in 0.001..0.999) {
                    val crit = StatsEngine.inverseFCdf(p, df1, df2)
                    ResultCard(
                        title = "F Critical Ratio Limit",
                        results = listOf(
                            "Critical F threshold (P = $p)" to String.format("F_crit = %.4f", crit)
                        )
                    )
                } else {
                    InvalidInputCard("Probability must be within 0.001 to 0.999 boundaries.")
                }
            } else {
                val f = rawF.toDoubleOrNull() ?: 1.0
                if (f >= 0.0) {
                    val pLess = StatsEngine.fCdf(f, df1, df2)
                    ResultCard(
                        title = "F-Distribution variance integrations",
                        results = listOf(
                            "P(F_ratio ≤ f) Cumulative Probability" to String.format("%.5f", pLess),
                            "Right-tail significance interval (P-Value)" to String.format("%.5f", 1.0 - pLess)
                        )
                    )
                } else {
                    InvalidInputCard("F-ratio statistic cannot be negative.")
                }
            }
        } else {
            InvalidInputCard("Numerator models and denominators must be ≥ 1.0")
        }
    }
}

@Composable
fun BinomialTableInteractive() {
    var rawN by remember { mutableStateOf("10") }
    var rawP by remember { mutableStateOf("0.5") }
    var rawK by remember { mutableStateOf("5") }

    StatCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTextField(value = rawN, onValueChange = { rawN = it }, label = "Trials (n)", modifier = Modifier.weight(1f))
            StatTextField(value = rawP, onValueChange = { rawP = it }, label = "Success Rate (p)", modifier = Modifier.weight(1f))
            StatTextField(value = rawK, onValueChange = { rawK = it }, label = "Successes (k)", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        val n = rawN.toIntOrNull() ?: 10
        val p = rawP.toDoubleOrNull() ?: 0.5
        val k = rawK.toIntOrNull() ?: 5

        if (n in 1..2500 && p in 0.0..1.0 && k in 0..n) {
            val pmf = StatsEngine.binomialProbability(k, n, p)
            val cdf = StatsEngine.binomialCdf(k, n, p)
            ResultCard(
                title = "Binomial Event Cumulative Probabilities",
                results = listOf(
                    "Exact Probability P(X = k)" to String.format("%.5f", pmf),
                    "Cumulative Probability P(X ≤ k)" to String.format("%.5f", cdf),
                    "Right Tail Interval P(X > k)" to String.format("%.5f", 1.0 - cdf),
                    "At least éxitos P(X ≥ k)" to String.format("%.5f", 1.0 - cdf + pmf)
                )
            )
        } else {
            InvalidInputCard("Verify standard bounds: n ∈ [1, 2500], p ∈ [0, 1], and k ≤ n.")
        }
    }
}

@Composable
fun PoissonTableInteractive() {
    var rawLambda by remember { mutableStateOf("3.0") }
    var rawK by remember { mutableStateOf("2") }

    StatCard {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTextField(value = rawLambda, onValueChange = { rawLambda = it }, label = "Mean Rate (λ)", modifier = Modifier.weight(1.5f))
            StatTextField(value = rawK, onValueChange = { rawK = it }, label = "Events (k)", modifier = Modifier.weight(1.0f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        val lambda = rawLambda.toDoubleOrNull() ?: 3.0
        val k = rawK.toIntOrNull() ?: 2

        if (lambda > 0.0 && k >= 0) {
            val pmf = StatsEngine.poissonProbability(k, lambda)
            val cdf = StatsEngine.poissonCdf(k, lambda)
            ResultCard(
                title = "Poisson Distribution Probability Output",
                results = listOf(
                    "Exact occurrence P(X = k)" to String.format("%.5f", pmf),
                    "At most occurrence P(X ≤ k)" to String.format("%.5f", cdf),
                    "Strictly greater occurrence P(X > k)" to String.format("%.5f", 1.0 - cdf)
                )
            )
        } else {
            InvalidInputCard("Mean rate λ must run positive, and event integer count k must be positive (≥ 0).")
        }
    }
}

@Composable
fun CriticalValuesTableInteractive() {
    var rawAlpha by remember { mutableStateOf("0.05") }
    var isTwoTailed by remember { mutableStateOf(true) }

    StatCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tails Definition", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (isTwoTailed) "Two-Tailed test" else "One-Tailed test", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = isTwoTailed, onCheckedChange = { isTwoTailed = it })
            }
        }

        StatTextField(
            value = rawAlpha,
            onValueChange = { rawAlpha = it },
            label = "Common Alphas level (α: e.g. 0.05, 0.01)"
        )

        Spacer(modifier = Modifier.height(16.dp))

        val alpha = rawAlpha.toDoubleOrNull() ?: 0.05
        if (alpha in 0.0001..0.4999) {
            val tailProb = if (isTwoTailed) 1.0 - alpha / 2.0 else 1.0 - alpha
            val zCrit = StatsEngine.inverseNormalCdf(tailProb)
            val tCrit15 = StatsEngine.inverseTCdf(tailProb, 15.0)
            val tCrit30 = StatsEngine.inverseTCdf(tailProb, 30.0)
            val tCrit100 = StatsEngine.inverseTCdf(tailProb, 100.0)

            ResultCard(
                title = "Common Academic Threshold Bounds",
                results = listOf(
                    "Z-Critical limit (asymptotic)" to (if (isTwoTailed) String.format("± %.4f", zCrit) else String.format("+ %.4f", zCrit)),
                    "Student's t Critical (df = 15)" to (if (isTwoTailed) String.format("± %.4f", tCrit15) else String.format("+ %.4f", tCrit15)),
                    "Student's t Critical (df = 30)" to (if (isTwoTailed) String.format("± %.4f", tCrit30) else String.format("+ %.4f", tCrit30)),
                    "Student's t Critical (df = 100)" to (if (isTwoTailed) String.format("± %.4f", tCrit100) else String.format("+ %.4f", tCrit100))
                )
            )
        } else {
            InvalidInputCard("Alpha significance level must lie safely within 0.0001 and 0.5")
        }
    }
}

// Reusable display blocks
@Composable
fun ResultCard(
    title: String,
    results: List<Pair<String, String>>
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(14.dp).fillMaxWidth()) {
            Text(
                title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            results.forEach { (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
fun InvalidInputCard(message: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Error, "Input error icon", tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(10.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}
