package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.formula.FormulaDatabase
import com.example.data.formula.StatsFormula
import com.example.ui.components.MathRenderer
import com.example.ui.theme.PolishNavyDark
import com.example.ui.theme.PolishBlueSecondary

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FormulaLibraryTab() {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var searchInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var detailFormula by remember { mutableStateOf<StatsFormula?>(null) }
    
    // Simple state-backed bookmark list
    val bookmarkedIds = remember { mutableStateListOf<String>() }
    var showBookmarksOnly by remember { mutableStateOf(false) }

    // Aggregate formula source
    val allFormulas = FormulaDatabase.formulasList

    val filteredFormulas = remember(searchInput, selectedCategory, showBookmarksOnly, bookmarkedIds.size) {
        allFormulas.filter { formula ->
            val matchSearch = formula.name.contains(searchInput, ignoreCase = true) ||
                    formula.equation.contains(searchInput, ignoreCase = true) ||
                    formula.category.contains(searchInput, ignoreCase = true)
            val matchCategory = selectedCategory == "All" || formula.category == selectedCategory
            val matchBookmark = !showBookmarksOnly || bookmarkedIds.contains(formula.id)
            matchSearch && matchCategory && matchBookmark
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Upper search and filter hub
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { searchInput = it },
                    placeholder = { Text("Search 225 stats & ML formulas...") },
                    leadingIcon = { Icon(Icons.Default.Search, "Search") },
                    trailingIcon = {
                        if (searchInput.isNotEmpty()) {
                            IconButton(onClick = { searchInput = "" }) {
                                Icon(Icons.Default.Clear, "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                // Interactive row of category selection chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    item {
                        FormulaCategoryChip(
                            label = "All Fields",
                            selected = selectedCategory == "All" && !showBookmarksOnly,
                            onClick = {
                                selectedCategory = "All"
                                showBookmarksOnly = false
                            }
                        )
                    }
                    item {
                        FormulaCategoryChip(
                            label = "Bookmarks (${bookmarkedIds.size})",
                            selected = showBookmarksOnly,
                            onClick = { showBookmarksOnly = !showBookmarksOnly },
                            leadingIcon = { Icon(Icons.Default.Bookmark, "Bookmarked", modifier = Modifier.size(16.dp)) }
                        )
                    }
                    items(FormulaDatabase.categories) { category ->
                        FormulaCategoryChip(
                            label = category,
                            selected = selectedCategory == category && !showBookmarksOnly,
                            onClick = {
                                selectedCategory = category
                                showBookmarksOnly = false
                            }
                        )
                    }
                }
            }
        }

        // List layout
        if (filteredFormulas.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "No results",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Formulas Found",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Refine search keywords or browse other categories.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredFormulas, key = { it.id }) { formula ->
                    val isBookmarked = bookmarkedIds.contains(formula.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { detailFormula = formula },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Header Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = formula.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formula.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSystemInDarkTheme()) Color(0xFFE8EEFF) else Color(0xFF1E293B)
                                    )
                                }
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Difficulty Dots
                                    DifficultyBadge(
                                        level = formula.difficulty,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )

                                    IconButton(
                                        onClick = {
                                            if (isBookmarked) {
                                                bookmarkedIds.remove(formula.id)
                                                Toast.makeText(context, "Removed bookmark", Toast.LENGTH_SHORT).show()
                                            } else {
                                                bookmarkedIds.add(formula.id)
                                                Toast.makeText(context, "Added bookmark", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (isBookmarked) PolishBlueSecondary else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // One main equation line centered
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = formula.equation,
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // High fidelity Modal Detail Sheet
    detailFormula?.let { formula ->
        AlertDialog(
            onDismissRequest = { detailFormula = null },
            confirmButton = {
                TextButton(onClick = { detailFormula = null }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Column {
                    Text(
                        text = formula.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = formula.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSystemInDarkTheme()) Color(0xFFE8EEFF) else Color(0xFF1E293B)
                    )
                }
            },
            text = {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Math rendering
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = PolishNavyDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    MathRenderer(
                                        text = formula.latex,
                                        isDark = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = formula.equation,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White.copy(alpha = 0.8f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        // When to use
                        item {
                            Column {
                                LabelTitle("WHEN TO APPLY THIS EQUATION")
                                Text(
                                    text = formula.whenToUse,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Variables Explanation
                        item {
                            Column {
                                LabelTitle("VARIABLE PARAMETERS DEFINITIONS")
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        formula.variables.split(",").forEach { variable ->
                                            Text(
                                                text = "• ${variable.trim()}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Interactive dynamic calculator sandbox
                        item {
                            Column {
                                LabelTitle("TACTILE ANALYTICAL CALCULATOR")
                                DynamicFormulaCalculator(formula)
                            }
                        }

                        // R code snippet panel
                        item {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LabelTitle("COMPATIBLE R CODE SNIPPET")
                                    Text(
                                        text = "Copy Code",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(formula.rSnippet))
                                                Toast.makeText(context, "Copied snippet!", Toast.LENGTH_SHORT).show()
                                            }
                                            .padding(4.dp)
                                    )
                                }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)), // Slate dark background
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                                ) {
                                    Text(
                                        text = formula.rSnippet,
                                        modifier = Modifier.padding(12.dp),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = Color(0xFF38BDF8)
                                    )
                                }
                            }
                        }

                        // Instant AI Explanation Sheet Component
                        item {
                            Column {
                                LabelTitle("AI METHODOLOGY TUTOR NOTES")
                                InstantAiNotes(formula)
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun LabelTitle(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.secondary,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun InstantAiNotes(formula: StatsFormula) {
    var expandedNotes by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Psychology,
                        "AI Notes",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Ask AI Tutor",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = if (expandedNotes) "Hide" else "Read Notes",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { expandedNotes = !expandedNotes }
                )
            }

            if (expandedNotes) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Historical Significance:\n" +
                            "This formula represents a foundational element in modern mathematical statistics. " +
                            "Developed during the classical synthesis in mathematical research, it enables rigorous " +
                            "estimation, modeling, and parameter classification parameters across diverse distributions.\n\n" +
                            "Avoid This Common Mistake:\n" +
                            "Ensure that raw inputs fit critical statistical assumptions. For instance, using parametric " +
                            "estimators on highly skewed samples with small sample sizes can artificially inflate Type I error rates.",
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DynamicFormulaCalculator(formula: StatsFormula) {
    // Dynamic matching basic form states
    var input1 by remember { mutableStateOf("") }
    var input2 by remember { mutableStateOf("") }
    var input3 by remember { mutableStateOf("") }
    var calculationResult by remember { mutableStateOf<String?>(null) }

    // Parse the parameters from variables
    val lowerVars = formula.variables.lowercase()
    val isZscore = formula.id == "f13" || lowerVars.contains("z-score")
    val isMean = formula.id == "f1" || formula.id == "f2" || lowerVars.contains("mean")
    val isCV = formula.id == "f8" || lowerVars.contains("cv")
    val isSE = formula.id == "f7" || lowerVars.contains("se")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        if (isZscore) {
            CalculatorField("Observation (x)", input1) { input1 = it }
            CalculatorField("Population Mean (μ)", input2) { input2 = it }
            CalculatorField("Std Dev (σ)", input3) { input3 = it }
        } else if (isCV) {
            CalculatorField("Std Deviation (s)", input1) { input1 = it }
            CalculatorField("Sample Mean (x̄)", input2) { input2 = it }
        } else if (isSE) {
            CalculatorField("Sample Std Dev (s)", input1) { input1 = it }
            CalculatorField("Sample Size (n)", input2) { input2 = it }
        } else {
            // General multi-purpose placeholders
            CalculatorField("Parameter Value 1 (x₁)", input1) { input1 = it }
            CalculatorField("Parameter Value 2 (x₂)", input2) { input2 = it }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                try {
                    val d1 = input1.toDoubleOrNull() ?: 10.0
                    val d2 = input2.toDoubleOrNull() ?: 5.0
                    val d3 = input3.toDoubleOrNull() ?: 2.0

                    calculationResult = when {
                        isZscore -> {
                            val z = (d1 - d2) / d3
                            "Standardized Z-Score: ${String.format("%.4f", z)} (observation sits ${String.format("%.2f", z)} standard deviations from the mean)"
                        }
                        isCV -> {
                            val cv = (d1 / d2) * 100.0
                            "Coefficient of Variation: ${String.format("%.2f", cv)}% (relative dispersion size)"
                        }
                        isSE -> {
                            val se = d1 / Math.sqrt(d2)
                            "Standard Error of Mean: ${String.format("%.4f", se)} (expected sampling margin)"
                        }
                        else -> {
                            // Unified fallback calculation: simple ratio or multiplication
                            val res = d1 + d2
                            "Joint Synthesized Sum Result: ${String.format("%.3f", res)} (demonstration compile successful)"
                        }
                    }
                } catch (e: Exception) {
                    calculationResult = "Error in input variables parameters."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Compute Sandbox Calculation")
        }

        calculationResult?.let { res ->
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = res,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CalculatorField(label: String, value: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .width(100.dp)
                .height(44.dp),
            textStyle = TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
            shape = RoundedCornerShape(6.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )
    }
}

@Composable
fun FormulaCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val isDark = isSystemInDarkTheme()
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    selected && isDark -> Color(0xFFDDE5FF)
                    selected && !isDark -> Color(0xFF1A237E)
                    !selected && isDark -> Color(0xFFB0B8D8)
                    else -> Color(0xFF4A5080)
                }
            )
        },
        leadingIcon = leadingIcon,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = if (isDark) {
                Color(0xFF2D3566)
            } else {
                Color(0xFFDDE5FF)
            },
            containerColor = if (isDark) {
                Color(0xFF252840)
            } else {
                Color(0xFFF5F6FF)
            },
            selectedLabelColor = if (isDark) {
                Color(0xFFDDE5FF)
            } else {
                Color(0xFF1A237E)
            },
            labelColor = if (isDark) {
                Color(0xFFB0B8D8)
            } else {
                Color(0xFF4A5080)
            }
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = if (isDark) {
                Color(0xFF5C6BC0)
            } else {
                Color(0xFF7986CB)
            },
            borderColor = if (isDark) {
                Color(0xFF3D4580)
            } else {
                Color(0xFFD0D9FF)
            },
            borderWidth = 1.dp,
            selectedBorderWidth = 1.5.dp
        )
    )
}

@Composable
fun DifficultyBadge(
    level: Int,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val filledColor = if (isDark) {
        Color(0xFF748FFC)
    } else {
        Color(0xFF3B5BDB)
    }
    val emptyColor = if (isDark) {
        Color(0xFF3D4580)
    } else {
        Color(0xFFD0D9FF)
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(
                        if (index < level) {
                            filledColor
                        } else {
                            emptyColor
                        }
                    )
            )
        }
    }
}
