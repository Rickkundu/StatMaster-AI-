package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.BackHandler
import android.widget.Toast
import com.example.ui.components.AiAnswerCard
import com.example.ui.components.StatCard
import com.example.ui.components.StatSectionTitle
import com.example.ui.theme.PolishBlueSecondary
import com.example.ui.theme.PolishNavyDark
import com.example.ui.viewmodel.StatsViewModel
import com.example.ui.viewmodel.QuizViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MoreScreen(
    viewModel: StatsViewModel,
    onSubpageActive: (Boolean) -> Unit = {}
) {
    val activeSubScreen by viewModel.activeSubScreen.collectAsStateWithLifecycle()

    LaunchedEffect(activeSubScreen) {
        onSubpageActive(activeSubScreen != null)
    }

    BackHandler(enabled = activeSubScreen != null) {
        viewModel.navigateToSubScreen(null)
    }

    AnimatedContent(
        targetState = activeSubScreen,
        transitionSpec = {
            if (targetState != null) {
                slideInHorizontally { width -> width } + fadeIn() with
                        slideOutHorizontally { width -> -width } + fadeOut()
            } else {
                slideInHorizontally { width -> -width } + fadeIn() with
                        slideOutHorizontally { width -> width } + fadeOut()
            }
        }
    ) { screenId ->
        if (screenId == null) {
            MoreScreenDirectory(onNavigate = { viewModel.navigateToSubScreen(it) })
        } else if (screenId == "settings") {
            SettingsScreen(
                onBack = { viewModel.navigateToSubScreen(null) },
                onSubpageActive = { isActive ->
                    onSubpageActive(true) // disable outer swipe while settings is shown
                }
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Shared header for all subscreens
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.navigateToSubScreen(null) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = getSubScreenTitle(screenId),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (screenId) {
                        "r_workspace" -> RStudioScreen(viewModel)
                        "graphs" -> GraphingLabScreen(viewModel)
                        "formulas" -> FormulaLibraryTab()
                        "saved_work" -> SavedWorkScreen(viewModel)
                        "learning_mode" -> LearningLabsScreen()
                        "decision_assistant" -> TestDecisionAssistantScreen(onNavigateToTools = {
                            viewModel.navigateToSubScreen(null)
                        })
                        "graph_assistant" -> GraphChoiceAssistantScreen(onNavigateToTools = {
                            viewModel.navigateToSubScreen(null)
                        })
                    }
                }
            }
        }
    }
}

fun getSubScreenTitle(id: String): String {
    return when (id) {
        "r_workspace" -> "R Studio Workspace"
        "graphs" -> "Graphing Lab"
        "formulas" -> "Formula Library"
        "saved_work" -> "Saved Workspace"
        "settings" -> "System Settings & Info"
        "learning_mode" -> "Learning Labs"
        "decision_assistant" -> "Decision Assistant"
        "graph_assistant" -> "Graph Assistant"
        else -> "More"
    }
}

@Composable
fun MoreScreenDirectory(onNavigate: (String) -> Unit) {
    val menuItems = listOf(
        DirectoryItem("r_workspace", "R Workspace Console", "Offline environment to write and compile code", Icons.Default.Code, Color(0xFFC084FC)),
        DirectoryItem("graphs", "Graphing Lab", "Interactive statistics distribution plotter", Icons.Default.Timeline, Color(0xFF38BDF8)),
        DirectoryItem("decision_assistant", "Test Decision Assistant", "Identify correct hypotheses and academic tests", Icons.Default.Assessment, Color(0xFFF59E0B)),
        DirectoryItem("graph_assistant", "Graph Assistant", "Identify correct chart visual style based on data types", Icons.Default.BarChart, Color(0xFF0EA5E9)),
        DirectoryItem("formulas", "Formula Library", "Quick formula lookup reference card guide", Icons.Default.Book, Color(0xFF10B981)),
        DirectoryItem("saved_work", "Saved Workspace", "Browse locally saved AI answer sheets", Icons.Default.Bookmark, Color(0xFFEC4899)),
        DirectoryItem("learning_mode", "Learning Labs & Quiz", "Enhance comprehension with metrics lessons & evaluations", Icons.Default.School, Color(0xFF6366F1)),
        DirectoryItem("settings", "App Help & Settings", "Statistical library credits and version details", Icons.Default.Settings, Color(0xFF64748B))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PolishNavyDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Explorer Suite",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Workspace Directory",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Select a toolkit module to explore offline analytics and formulas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(menuItems) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(item.id) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(item.color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = item.color,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Navigate",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

data class DirectoryItem(val id: String, val title: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color)

@Composable
fun SavedWorkScreen(viewModel: StatsViewModel) {
    val savedAnswers by viewModel.savedAiAnswers.collectAsStateWithLifecycle()
    var expandedId by remember { mutableStateOf<Long?>(null) }

    if (savedAnswers.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Icon(Icons.Default.BookmarkBorder, "Saved", modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(12.dp))
                Text("No Saved Worksheets", fontWeight = FontWeight.Bold, color = getNavyColor())
                Text(
                    "While using the AI assistant, click the bookmark icon or complete reports to save explanations offline.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(savedAnswers) { answer ->
                val isExpanded = expandedId == answer.id
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedId = if (isExpanded) null else answer.id },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = answer.query,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = getNavyColor()
                                )
                                Text("Saved Worksheet", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { viewModel.deleteAiAnswer(answer.id) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        if (isExpanded) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            AiAnswerCard(rawText = answer.markdownAnswer, onReset = { viewModel.deleteAiAnswer(answer.id) })
                        }
                    }
                }
            }
        }
    }
}



// GraphingLabScreen is now imported and referenced from its own clean file GraphingLabScreen.kt

@Composable
fun LearningLabsScreen() {
    var modeTabIndex by remember { mutableStateOf(0) } // 0 = Learning Labs, 1 = Knowledge Quiz
    val tabNames = listOf("Learning Labs", "Knowledge Quiz")
    val quizViewModel: QuizViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = modeTabIndex) {
            tabNames.forEachIndexed { i, name ->
                Tab(
                    selected = modeTabIndex == i,
                    onClick = { modeTabIndex = i },
                    text = { Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (modeTabIndex) {
                0 -> LearningLabsTab()
                1 -> KnowledgeQuizTab(quizViewModel)
            }
        }
    }
}

@Composable
fun TestDecisionAssistantScreen(onNavigateToTools: () -> Unit) {
    var selectedGoal by remember { mutableStateOf<String?>(null) }
    var selectedGroups by remember { mutableStateOf<String?>(null) }
    var selectedScale by remember { mutableStateOf<String?>(null) } // "parametric" or "nonparametric"
    var selectedCategoriesCount by remember { mutableStateOf<String?>(null) } // "one_category" or "two_categories"

    // Backstack implementation to support multiple levels of back buttons
    var stepHistory = remember { mutableStateListOf<Int>(1) }
    val currentStep = stepHistory.lastOrNull() ?: 1

    fun navigateToStep(step: Int) {
        stepHistory.add(step)
    }

    fun navigateBack() {
        if (stepHistory.size > 1) {
            stepHistory.removeAt(stepHistory.size - 1)
        }
    }

    fun resetWizard() {
        selectedGoal = null
        selectedGroups = null
        selectedScale = null
        selectedCategoriesCount = null
        stepHistory.clear()
        stepHistory.add(1)
    }

    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header with Breadcrumbs
            Column {
                Text(
                    "DECISION PATH TRACK",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                // Interactive horizontal breadcrumb Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BreadcrumbChip(text = "Start", active = currentStep == 1) {
                        resetWizard()
                    }
                    if (selectedGoal != null) {
                        Text("➔", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        BreadcrumbChip(text = selectedGoal!!.uppercase(), active = currentStep == 2) {
                            selectedGroups = null
                            selectedScale = null
                            selectedCategoriesCount = null
                            stepHistory.clear()
                            stepHistory.addAll(listOf(1, 2))
                        }
                    }
                    if (selectedGroups != null || selectedCategoriesCount != null) {
                        Text("➔", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        val txt = (selectedGroups ?: selectedCategoriesCount)!!.uppercase()
                        BreadcrumbChip(text = txt, active = currentStep == 3) {
                            selectedScale = null
                            stepHistory.clear()
                            stepHistory.addAll(listOf(1, 2, 3))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Central Interactive Body
            Box(modifier = Modifier.weight(1f)) {
                when (currentStep) {
                    1 -> {
                        Column {
                            DecisionQuestionHeader("What is your primary analytical study goal?")
                            
                            val goals = listOf(
                                Triple("means", "Compare groups means / averages", "Checking if averages significantly differ between subgroups."),
                                Triple("relations", "Analyze relations, correlation & trend", "Assessing correlation trends, regression slopes, or joint predictions."),
                                Triple("shapes", "Compare proportions/category counts", "Checking if occurrences match theoretical allocations, or associations between discrete criteria."),
                                Triple("variance", "Compare variance / dispersion spread", "Verifying if standard deviation shapes sit equally across populations.")
                            )

                            goals.forEach { item ->
                                OptionSelectCard(
                                    title = item.second,
                                    subtitle = item.third,
                                    selected = selectedGoal == item.first,
                                    onClick = {
                                        selectedGoal = item.first
                                        // Auto-route based onGoal choice
                                        if (item.first == "relations") {
                                            selectedGroups = "any" // Relations don't need group selections
                                            navigateToStep(3) // Jump directly to scale distribution selection
                                        } else {
                                            navigateToStep(2)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    2 -> {
                        Column {
                            DecisionQuestionHeader("What is the structure of your sampling groups?")

                            val choices = when (selectedGoal) {
                                "shapes" -> listOf(
                                    Pair("one_category", "Single categorical variable (Uniform expectation fit)"),
                                    Pair("two_categories", "Two categorical variables (Interdependence matrix look)")
                                )
                                "variance" -> listOf(
                                    Pair("two_ind", "Comparing exactly standard spreads of 2 independent groups")
                                )
                                else -> listOf(
                                    Pair("one", "One group (Evaluating against baseline targets)"),
                                    Pair("paired", "Two matched/paired groups (Pre-and-post tests)"),
                                    Pair("two_ind", "Two independent groups (Treatments vs placebos)"),
                                    Pair("three_ind", "Three or more independent groups simultaneously")
                                )
                            }

                            choices.forEach { pair ->
                                val isSel = selectedGroups == pair.first || selectedCategoriesCount == pair.first
                                OptionSelectCard(
                                    title = pair.second,
                                    subtitle = "Identifies sample counts and dependency matrices.",
                                    selected = isSel,
                                    onClick = {
                                        if (selectedGoal == "shapes") {
                                            selectedCategoriesCount = pair.first
                                            // Shapes tests are nonparametric by design, jump to result
                                            navigateToStep(4)
                                        } else {
                                            selectedGroups = pair.first
                                            navigateToStep(3)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    3 -> {
                        Column {
                            DecisionQuestionHeader("Does your data fit parametric assumptions (Normality Check)?")

                            listOf(
                                Triple("parametric", "Yes: Normally distributed interval/ratio scale", "Applies parametric methods with high statistical efficiency, assuming symmetric Gauss distribution shape."),
                                Triple("nonparametric", "No: Highly skewed, rank ordinal scales", "Applies nonparametric methods robust to outliers, small samples, skewed distributions or ranking orders.")
                            ).forEach { item ->
                                OptionSelectCard(
                                    title = item.second,
                                    subtitle = item.third,
                                    selected = selectedScale == item.first,
                                    onClick = {
                                        selectedScale = item.first
                                        navigateToStep(4)
                                    }
                                )
                            }
                        }
                    }

                    4 -> {
                        // DETAILED RESULT CARD
                        val r = evaluateCustomTestPath(selectedGoal, selectedGroups, selectedCategoriesCount, selectedScale)
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(16.dp)
                                ) {
                                    Column {
                                        Text(
                                            "RECOMMENDED ACADEMIC CHOSEN STATISTIC",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = r.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = getNavyColor()
                                        )
                                    }
                                }
                            }

                            item {
                                AcademicMetricPanel(title = "WHY THIS IS SUGGESTED", body = r.whyRecommended, icon = Icons.Default.Info)
                            }

                            item {
                                Text(
                                    "MATHEMATICAL ESTIMATION KEY FORMULA",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = r.formulaPlain,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = getNavyColor(),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            item {
                                Text(
                                    "VALIDITY CRITICAL ASSUMPTIONS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        r.assumptions.forEach { ass ->
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    "Assumption Verified",
                                                    tint = Color(0xFF10B981),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(ass, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                AcademicMetricPanel(title = "REAL-WORLD APPLICATION SCENARIO", body = r.exampleScenario, icon = Icons.Default.PlayArrow)
                            }
                        }
                    }
                }
            }

            // Bottom Nav controllers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { navigateBack() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Back")
                    }
                }
                
                Button(
                    onClick = {
                        if (currentStep == 4) {
                            resetWizard()
                        } else {
                            onNavigateToTools()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (currentStep == 4) "Restart Stepper" else "Close Assistant")
                }
            }
        }
    }
}

@Composable
fun DecisionQuestionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = getNavyColor(),
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun BreadcrumbChip(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (active) MaterialTheme.colorScheme.primaryContainer 
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun OptionSelectCard(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
        ),
        border = BorderStroke(1.2.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = getNavyColor())
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
fun AcademicMetricPanel(title: String, body: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, "Icon", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
        }
    }
}

// GRAPH CHOICE ASSISTANT SCREEN - NEW FEATURE
@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GraphChoiceAssistantScreen(onNavigateToTools: () -> Unit) {
    var selectedGoal by remember { mutableStateOf<String?>(null) }
    var selectedScale by remember { mutableStateOf<String?>(null) }
    var selectedSize by remember { mutableStateOf<String?>(null) }

    val stepHistory = remember { mutableStateListOf<Int>(1) }
    val currentStep = stepHistory.lastOrNull() ?: 1

    fun navigateToStep(step: Int) {
        stepHistory.add(step)
    }

    fun navigateBack() {
        if (stepHistory.size > 1) {
            stepHistory.removeAt(stepHistory.size - 1)
        }
    }

    fun resetWizard() {
        selectedGoal = null
        selectedScale = null
        selectedSize = null
        stepHistory.clear()
        stepHistory.add(1)
    }

    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header with Breadcrumbs
            Column {
                Text(
                    "CHART DECISION TREE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BreadcrumbChip(text = "Start", active = currentStep == 1) {
                        resetWizard()
                    }
                    if (selectedGoal != null) {
                        Text("➔", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        BreadcrumbChip(text = selectedGoal!!.uppercase(), active = currentStep == 2) {
                            selectedScale = null
                            selectedSize = null
                            stepHistory.clear()
                            stepHistory.addAll(listOf(1, 2))
                        }
                    }
                    if (selectedScale != null) {
                        Text("➔", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                        BreadcrumbChip(text = selectedScale!!.uppercase(), active = currentStep == 3) {
                            selectedSize = null
                            stepHistory.clear()
                            stepHistory.addAll(listOf(1, 2, 3))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Central Dynamic layout
            Box(modifier = Modifier.weight(1f)) {
                when (currentStep) {
                    1 -> {
                        Column {
                            DecisionQuestionHeader("What is the primary visual goal of your chart?")

                            val goals = listOf(
                                Triple("dist", "Show frequency distribution & dispersion spreads", "Visualizes outlier density, bins width count bounds, or probability curves."),
                                Triple("comp", "Compare magnitude values between groups", "Contrasting numeric aggregations across several qualitative categories."),
                                Triple("rel", "Show joint correlation, linear trends or relationship", "Assessing if numeric properties correlate or fit along slopes."),
                                Triple("part", "Show compositional parts-to-whole slices", "Viewing relative ratios adding up to absolute totals.")
                            )

                            goals.forEach { item ->
                                OptionSelectCard(
                                    title = item.second,
                                    subtitle = item.third,
                                    selected = selectedGoal == item.first,
                                    onClick = {
                                        selectedGoal = item.first
                                        navigateToStep(2)
                                    }
                                )
                            }
                        }
                    }

                    2 -> {
                        Column {
                            DecisionQuestionHeader("What measurement variable scale types are involved?")

                            val options = when (selectedGoal) {
                                "part" -> listOf(
                                    Pair("one_cat_one_cont", "One qualitative category + one numerical continuous (Ratios sum)")
                                )
                                "rel" -> listOf(
                                    Pair("two_cont", "Two numerical continuous variables (E.g. age vs income speed)")
                                )
                                "dist" -> listOf(
                                    Pair("one_cont", "Single numerical continuous variable (Evaluating one pool)"),
                                    Pair("one_cat_one_cont", "Comparing numeric pools distributions segmented by qualitative categories")
                                )
                                else -> listOf(
                                    Pair("one_cat_one_cont", "One qualitative category + one numerical continuous"),
                                    Pair("two_cat", "Two distinct discrete qualitative classifications")
                                )
                            }

                            options.forEach { pair ->
                                OptionSelectCard(
                                    title = pair.second,
                                    subtitle = "Defines horizontal axes, color markings, or facet grids.",
                                    selected = selectedScale == pair.first,
                                    onClick = {
                                        selectedScale = pair.first
                                        // Auto-advance to size checks if relational distributions are chosen
                                        if (selectedGoal == "dist" && pair.first == "one_cont" || selectedGoal == "rel") {
                                            navigateToStep(3)
                                        } else {
                                            navigateToStep(4)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    3 -> {
                        Column {
                            DecisionQuestionHeader("What is the approximate size of your observations data pool?")

                            listOf(
                                Pair("small", "Small data set count (Less than 50 observations)"),
                                Pair("large", "Large data set count (Hundreds or thousands of instances)")
                            ).forEach { pair ->
                                OptionSelectCard(
                                    title = pair.second,
                                    subtitle = "Helps select between detailed scatter plots vs aggregated hexagons.",
                                    selected = selectedSize == pair.first,
                                    onClick = {
                                        selectedSize = pair.first
                                        navigateToStep(4)
                                    }
                                )
                            }
                        }
                    }

                    4 -> {
                        val gr = evaluateGraphRecommendation(selectedGoal, selectedScale, selectedSize)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                        .padding(16.dp)
                                ) {
                                    Column {
                                        Text(
                                            "RECOMMENDED GRAPHICAL VISUAL PLOT",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = gr.plotName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = getNavyColor()
                                        )
                                    }
                                }
                            }

                            item {
                                AcademicMetricPanel(title = "WHY THIS IS BEST SUITED", body = gr.whyBest, icon = Icons.Default.BarChart)
                            }

                            item {
                                AcademicMetricPanel(title = "DESIGN & GRAPHICAL POLISH RULES", body = gr.designRules, icon = Icons.Default.Brush)
                            }

                            item {
                                AcademicMetricPanel(title = "SCENARIO DEMONSTRATION EXAMPLE", body = gr.illustrationScenario, icon = Icons.Default.PlayArrow)
                            }
                        }
                    }
                }
            }

            // Bottom Nav controllers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { navigateBack() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Back")
                    }
                }

                Button(
                    onClick = {
                        if (currentStep == 4) {
                            resetWizard()
                        } else {
                            onNavigateToTools()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (currentStep == 4) "Restart Stepper" else "Close Assistant")
                }
            }
        }
    }
}

// Struct models for advanced results
data class AcademicTestDecision(
    val name: String,
    val whyRecommended: String,
    val formulaPlain: String,
    val assumptions: List<String>,
    val exampleScenario: String
)

data class AcademicGraphRecommendation(
    val plotName: String,
    val whyBest: String,
    val designRules: String,
    val illustrationScenario: String
)

// Academic decision parser including parametric vs nonparametric choices
fun evaluateCustomTestPath(goal: String?, groups: String?, catCount: String?, scale: String?): AcademicTestDecision {
    return when (goal) {
        "means" -> {
            when (groups) {
                "one" -> {
                    if (scale == "parametric") {
                        AcademicTestDecision(
                            "One-Sample t-test (Parametric)",
                            "Evaluates if a single continuous sample group's statistical average significantly deviates from a declared population benchmark.",
                            "t = (X̄ - μ₀) / (s / √n)",
                            listOf("Continuous interval or ratio scale metric", "Normally distributed sample observations", "Mutually independent sample records"),
                            "Testing if the average density of widgets produced on Assembly Line A differs from the corporate standard target of 500g."
                        )
                    } else {
                        AcademicTestDecision(
                            "One-Sample Wilcoxon Signed-Rank Test (Nonparametric)",
                            "Evaluates if a single continuous/ordinal sample group's median significantly deviates from a predetermined benchmark, without assuming normal distribution standard shape.",
                            "W = ∑ [ sgn(xᵢ - m₀) · rank(|xᵢ - m₀|) ]",
                            listOf("Continuous or ordinal ranked scale metric", "Symmetrical distribution shape around the estimated median", "Mutually independent sample instances"),
                            "Comparing highly skewed website feedback scores on a 1-5 scale against a neutral baseline rating median of 3."
                        )
                    }
                }
                "paired" -> {
                    if (scale == "parametric") {
                        AcademicTestDecision(
                            "Paired-Samples t-test (Parametric)",
                            "Evaluates changes in matched observations pairs or repeated tests (e.g. comparing scores before vs after treatments for same subjects).",
                            "t = d̄ / (s_d / √n)",
                            listOf("Continuous interval/ratio differences metric", "Normally distributed pair differences", "Symmetric repeated data structures"),
                            "Testing clinical patient systolic blood pressure scores before versus after a 30-day course of therapeutic treatment."
                        )
                    } else {
                        AcademicTestDecision(
                            "Paired Wilcoxon Signed-Rank Test (Nonparametric)",
                            "Evaluates if matched observations pairs exhibit median shifts, without assuming normally distributed sample differences.",
                            "W = ∑ [ sgn(dᵢ) · rank(|dᵢ|) ]",
                            listOf("Continuous or ordinal ranked paired differences", "Independent repeated pairs observations", "Symmetrical distribution of differences"),
                            "Comparing patient subjective pain score scales (1-10) before and after acupressure treatments."
                        )
                    }
                }
                "two_ind" -> {
                    if (scale == "parametric") {
                        AcademicTestDecision(
                            "Independent Two-Sample t-test (Parametric)",
                            "Contrasts statistical averages across two distinct independent sampling groups.",
                            "t = (X̄₁ - X̄₂) / (s_p · √(1/n₁ + 1/n₂))",
                            listOf("Continuous interval/ratio scale metric", "Normally distributed sample subgroups", "Homogeneity of group variance (Homoscedasticity)"),
                            "Comparing final exam grades of student group A (assigned textbooks) versus student group B (assigned interactive software)."
                        )
                    } else {
                        AcademicTestDecision(
                            "Mann-Whitney U Test (Wilcoxon Rank-Sum) (Nonparametric)",
                            "Evaluates rank distributions of two distinct independent groups, assessing if one group scores stochastically higher than the other.",
                            "U₁ = n₁n₂ + [n₁(n₁+1)/2] - R₁",
                            listOf("Continuous or ordinal ranked scale metric", "Two mutually independent groups", "Distributions exhibit similar variance shapes"),
                            "Comparing salary ranks of candidates with certificate titles versus non-cert holders during job screenings."
                        )
                    }
                }
                else -> { // "three_ind"
                    if (scale == "parametric") {
                        AcademicTestDecision(
                            "One-Way ANOVA (Parametric)",
                            "Contrasts mean averages of three or more distinct independent groups simultaneously using F-statistics.",
                            "F = MST / MSE",
                            listOf("Continuous interval/ratio scale metric", "Normal distribution in every subgroup", "Equal group variances (Homoscedasticity)"),
                            "Measuring agricultural crop yields across four distinct synthetic soil fertilizer treatments."
                        )
                    } else {
                        AcademicTestDecision(
                            "Kruskal-Wallis H Test (Nonparametric)",
                            "Contrasts ordinal rank distributions of three or more separate independent groups, bypassing normal distribution needs.",
                            "H = (12 / [N(N+1)]) · ∑(Rⱼ² / nⱼ) - 3(N+1)",
                            listOf("Continuous or ordinal ranked scale metric", "Three or more mutually independent groups", "All groups have equal distribution shapes"),
                            "Comparing consumer preference ranks across three competing commercial soda flavors."
                        )
                    }
                }
            }
        }
        "relations" -> {
            if (scale == "parametric") {
                AcademicTestDecision(
                    "Pearson Model Correlation Coefficient (r) (Parametric)",
                    "Measures linear bivariate correlation trends between two continuous properties.",
                    "r = Cov(X, Y) / (s_x · s_y)",
                    listOf("Two continuous interval or ratio metrics", "Bivariate normal distribution shapes", "Relationship exhibits a linear trend"),
                    "Analyzing correlation levels between study hours and achievement points scored on final university tests."
                )
            } else {
                AcademicTestDecision(
                    "Spearman Rank Correlation Coefficient (ρ) (Nonparametric)",
                    "Measures monotonic correlation trends of ordinal or continuous properties, robust to non-linear curvatures.",
                    "r_s = 1 - (6 · ∑ dᵢ²) / [n · (n² - 1)]",
                    listOf("Two continuous or ordinal rank metrics", "Monotonic relationship trend shape (consistent rise or fall)", "Pairs are mutually independent"),
                    "Correlating spelling contest rankings against childhood reading speed rankings."
                )
            }
        }
        "shapes" -> {
            if (catCount == "one_category") {
                AcademicTestDecision(
                    "Chi-Square Goodness of Fit Test",
                    "Compares observed categorical counts in a single sample against specific expected ratio probabilities.",
                    "χ² = ∑ [ (O - E)² / E ]",
                    listOf("Categorical nominal scale classifications", "Expected cell count estimates are adequate (E >= 5)", "Mutually exclusive counting slots"),
                    "Verifying if a coin-toss sequence matches an unbiased 50:50 probability standard."
                )
            } else {
                AcademicTestDecision(
                    "Chi-Square Test of Independence",
                    "Assesses associations and joint correlation dependencies between multiple categorical classifications.",
                    "χ² = ∑∑</ [ (O_ij - E_ij)² / E_ij ]",
                    listOf("Two distinct categorical nominal classifications", "Adequate expect count values (E >= 5)", "Mutually exclusive contingency slots"),
                    "Checking if voting intentions (Yes/No) associate with demographic gender profiles."
                )
            }
        }
        else -> { // "variance"
            if (scale == "parametric") {
                AcademicTestDecision(
                    "Fisher's F-Test of Two Variances",
                    "Measures if variance spreads in two independent groups significantly differ, assuming strong normality symmetry.",
                    "F = s₁² / s₂²",
                    listOf("Continuous interval/ratio scale metrics", "Perfect normal distribution trends inside both pools", "Independent sample groupings"),
                    "Testing if synthetic process machine A outputs products with lower width variability than process machine B."
                )
            } else {
                AcademicTestDecision(
                    "Levene's Test of Homogeneity (Nonparametric)",
                    "Evaluates equivalence of variance spreads across multiple groups, highly robust to non-normal skew patterns.",
                    "W_stat = (N-k)/(k-1) · [ ∑(N_i(Z_mean_i - Z_grand_mean)²) / ∑(Z_ij - Z_mean_i)² ]",
                    listOf("Continuous metric (any distribution shape)", "Independent sample groupings", "Continuous scale observations"),
                    "Homogeneity checks of crop heights across groupings before launching subsequent comparative studies."
                )
            }
        }
    }
}

// Graph recommendation parser
fun evaluateGraphRecommendation(goal: String?, scale: String?, size: String?): AcademicGraphRecommendation {
    return when (goal) {
        "dist" -> {
            if (scale == "one_cont") {
                if (size == "large") {
                    AcademicGraphRecommendation(
                        "Aggregated Density Histogram",
                        "Aggregates large continuous numbers into sorted bin categories to demonstrate general spread shapes clearly.",
                        "Select adequate bin widths (Sturges Rule: k = 1 + log₂N). Label the y-axis 'Frequency Or Density'. Paint bar colors mildly.",
                        "Illustrating blood cholesterol scores over a patient list of 10,000 cases."
                    )
                } else {
                    AcademicGraphRecommendation(
                        "Individual Dot / Density Plot",
                        "Maintains representation of individual observations without loss of detail, ideal for small observation samples.",
                        "Map clean jittering heights or thin dots paths. Overlay a light density curve showing central trends.",
                        "Weight records of 15 infants observed in high-altitude developmental nurseries."
                    )
                }
            } else { // one_cat_one_cont
                AcademicGraphRecommendation(
                    "Box & Whisker Plot with Jittered Data Points",
                    "Displays five-number summary: median, IQR (box), variance ranges (whiskers) and individual outlier points sequentially.",
                    "Order box categories logically by median height. Display a horizontal line inside for the median. Draw outlier particles cleanly.",
                    "Analyzing salary ranges across corporate engineering vs marketing subgroups."
                )
            }
        }
        "comp" -> {
            if (scale == "two_cat") {
                AcademicGraphRecommendation(
                    "Grouped Column Chart",
                    "Contrasts grouped categories magnitudes across nested criteria side-by-side easily.",
                    "Use high-contrast distinct coloring segments. Limit stacked variables to 4 max to preserve readability. Draw a clear categorical legend.",
                    "Contrasting voter turnouts mapped across multiple age categories and region groups."
                )
            } else { // one_cat_one_cont
                AcademicGraphRecommendation(
                    "Discrete Category Bar Chart",
                    "Provides high visual contrast comparing magnitudes of independent qualitative category entries.",
                    "Orient charts horizontally if qualitative names are long to prevent tilt. Sort category list size in descending magnitude order.",
                    "Comparing food item average sales numbers across various franchise stores."
                )
            }
        }
        "rel" -> {
            if (size == "large") {
                AcademicGraphRecommendation(
                    "Binned Hexagonal Heatmap Plot",
                    "Solves issue of intense particle overlap in large datasets by aggregating points into colored hexagons.",
                    "Apply continuous sequential color ramps. Avoid high-contrast rainbow palettes. Provide a clear color key detailing case densities.",
                    "Plotting geographic latitude vs longitude points for 50,000 cab ride events."
                )
            } else {
                AcademicGraphRecommendation(
                    "Bivariate Scatter Plot with Fitted Regression Line",
                    "Displays relational bivariate trends, highlighting linear coordinate pairings.",
                    "Overlay a mild confidence interval band (95% standard grey) along the fitted line. Keep coordinate dots translucent.",
                    "Studying height versus body mass correlations across a clinical group of 45 subjects."
                )
            }
        }
        else -> { // "part"
            AcademicGraphRecommendation(
                "Subdivided Stacked Column Chart",
                "Displays parts-to-whole relative component proportions while preserving overall magnitude trends.",
                "Verify percentage slices sum up to exactly 100%. Use distinct adjacent color palettes. Place the largest slices starting at the baseline.",
                "Reviewing financial budget allocation ratios across corporate departments."
            )
        }
    }
}

// FormulaLibraryTab is now cleanly imported and called from its own public class FormulaLibraryScreen.kt

@Composable
fun LearningLabsTab() {
    val lessons = listOf(
        LessonModel(
            title = "1. Introduction to Hypotheses & Alpha (α)",
            level = "Beginner",
            content = "A hypothesis test is a formal method of making decisions using data observations.\n\n" +
                    "• The Null Hypothesis (H₀) states that there is no change, effect, or relationship (status quo).\n" +
                    "• The Alternative Hypothesis (H_a) is what you aim to prove.\n" +
                    "• The Significance Level (α) is the risk tolerance of rejecting H₀ when it is true (Type I error). Typically set to 0.05 (5.0%)."
        ),
        LessonModel(
            title = "2. Demystifying P-Values",
            level = "Beginner",
            content = "A p-value measures the probability of obtaining test statistics at least as extreme as the observed results, assuming H₀ is true.\n\n" +
                    "• Small p-value (p < α) ➜ The data is highly unlikely to occur under H₀. We REJECT the null.\n" +
                    "• Large p-value (p >= α) ➜ The outcome is common. We FAIL TO REJECT the null."
        ),
        LessonModel(
            title = "3. Power and Sample Size (β)",
            level = "Advanced",
            content = "Statistical Power (1 - β) is the likelihood of correctly rejecting a false null hypothesis.\n\n" +
                    "• To bolster power, increase sample size (n) or effect size (d).\n" +
                    "• Type II Error (β) is failing to reject H₀ when it is actually false."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(lessons) { lesson ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(lesson.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        SuggestionChip(onClick = {}, label = { Text(lesson.level) })
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(lesson.content, style = MaterialTheme.typography.bodySmall, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
fun KnowledgeQuizTab(viewModel: QuizViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        if (!state.isFinished && state.activeQuestions.isNotEmpty()) {
            // QUIZ IN PROGRESS
            val activeQ = state.activeQuestions[state.currentQuestionIndex]
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUESTION ${state.currentQuestionIndex + 1} OF 10",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                if (state.isTimerEnabled) {
                    val isLow = state.secondsRemaining <= 5
                    AssistChip(
                        onClick = {},
                        label = { Text("0:${String.format("%02d", state.secondsRemaining)}", fontWeight = FontWeight.Bold) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Timer,
                                "Time",
                                modifier = Modifier.size(16.dp),
                                tint = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            // Linear Progress indicators
            LinearProgressIndicator(
                progress = (state.currentQuestionIndex + 1) / 10f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Scrollable question box to avoid offscreen overflows on smaller displays
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Question Type and Category Labels
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(activeQ.category) }
                                )
                                SuggestionChip(
                                    onClick = {},
                                    label = {
                                        Text(
                                            when (activeQ.type) {
                                                "A" -> "Formula Identification"
                                                "B" -> "Conceptual"
                                                "C" -> "Application Case"
                                                "D" -> "Calculation"
                                                else -> "True / False"
                                            }
                                        )
                                    }
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = activeQ.question,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = getNavyColor()
                            )
                        }
                    }
                }

                // Answer Options List
                items(activeQ.options.size) { idx ->
                    val optionText = activeQ.options[idx]
                    val isSelected = state.selectedOptionIndex == idx
                    val isSubmitted = state.isAnswerSubmitted
                    val isCorrectIdx = activeQ.correctIndex == idx
                    
                    val cardBgColor = when {
                        isSubmitted && isCorrectIdx -> Color(0xFFD1FAE5) // Soft green for correct answer
                        isSubmitted && isSelected && !isCorrectIdx -> Color(0xFFFEE2E2) // Soft red for wrong selected
                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val outlineColor = when {
                        isSubmitted && isCorrectIdx -> Color(0xFF10B981)
                        isSubmitted && isSelected && !isCorrectIdx -> Color(0xFFEF4444)
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    }

                    Card(
                        onClick = { viewModel.selectOption(idx) },
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = BorderStroke(1.5.dp, outlineColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary 
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (idx + 65).toChar().toString(), // A, B, C, D
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = getNavyColor()
                            )
                        }
                    }
                }

                // Post-submission Explanation Card
                if (state.isAnswerSubmitted) {
                    item {
                        val userCorrect = state.selectedOptionIndex == activeQ.correctIndex
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (userCorrect) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                            ),
                            border = BorderStroke(1.dp, if (userCorrect) Color(0xA110B981) else Color(0xA1EF4444))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (userCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = "Status",
                                        tint = if (userCorrect) Color(0xFF10B981) else Color(0xFFEF4444)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (userCorrect) "✓ Correct Answer" else "✗ Incorrect Statement",
                                        fontWeight = FontWeight.Bold,
                                        color = if (userCorrect) Color(0xFF065F46) else Color(0xFF991B1B)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = activeQ.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Row
            if (!state.isAnswerSubmitted) {
                Button(
                    onClick = { viewModel.submitAnswer() },
                    enabled = state.selectedOptionIndex != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Submit Answer", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { viewModel.advanceToNextQuestion() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (state.currentQuestionIndex < 9) "Next Question" else "Reveal Assessment Results",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

        } else if (state.isFinished) {
            // QUIZ FINISHED - SCORE AND BREAKDOWN GRAPHICS
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PolishNavyDark),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "ACADEMIC VERDICT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when {
                                    state.scoreValue >= 9 -> "Summa Cum Laude"
                                    state.scoreValue >= 7 -> "Magna Cum Laude"
                                    state.scoreValue >= 5 -> "Satisfactory Pass"
                                    else -> "Remedial Recommendation"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .border(4.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${state.scoreValue}/10",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${state.scoreValue * 10}% Correct",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Section breakdown list with linear ratios
                item {
                    Text(
                        "CATEGORY SCORE CARD",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                items(state.categoryBreakdown.keys.toList()) { category ->
                    val pair = state.categoryBreakdown[category] ?: Pair(0, 0)
                    val ratio = if (pair.second > 0) pair.first.toFloat() / pair.second else 0f
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(category, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text("${pair.first}/${pair.second} correct", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = ratio,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (ratio >= 0.7f) Color(0xFF10B981) else Color(0xFFF59E0B),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                // Mistakes and related formula linking
                val missed = state.wrongQuestions
                if (missed.isNotEmpty()) {
                    item {
                        Text(
                            "MISSED QUESTIONS CORRECTION & FORMULAS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    items(missed) { pair ->
                        val itemQ = pair.first
                        val choiceIdx = pair.second
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2).copy(alpha = 0.2f)),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(itemQ.question, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = getNavyColor())
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Your Selection: ${itemQ.options.getOrNull(choiceIdx) ?: "None"}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFDC2626))
                                Text("Correct Answer: ${itemQ.options[itemQ.correctIndex]}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Direct integration to Formula library! Let's help student study formulas.
                                AssistChip(
                                    onClick = {
                                        Toast.makeText(context, "Search for '${itemQ.category}' in the Formula Library for deep review", Toast.LENGTH_LONG).show()
                                    },
                                    label = { Text("Study Related Formula (${itemQ.category})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    leadingIcon = { Icon(Icons.Default.MenuBook, "Book", modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { viewModel.startNewQuizSession() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Start New Session", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // SETUP VIEW (Select exam configuration)
            Text(
                text = "Welcome to Knowledge Evaluation",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = getNavyColor()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Configure your curriculum settings to start a randomized, non-repeating 10-question metrics exam.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Timer Toggle
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable Active Exam Timer", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Paces of 20 seconds standard countdown limit per question.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.isTimerEnabled,
                        onCheckedChange = { viewModel.setTimerEnabled(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("SELECT TARGET TOPIC FIELD", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable list of categories for exam focus
            val examCategories = listOf("All") + listOf("Descriptive", "Probability", "Hypothesis", "Regression", "Correlation", "Nonparametric", "ML", "Advanced", "Neural Networks")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(examCategories) { cat ->
                    val isSel = state.selectedCategory == cat
                    FilterChip(
                        selected = isSel,
                        onClick = { viewModel.setCategoryFilter(cat) },
                        label = { Text(if (cat == "All") "Comprehensive General Exam" else cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.startNewQuizSession() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Start Evaluation Session", fontWeight = FontWeight.Bold)
            }
        }
    }
}

data class FormulaSection(val category: String, val items: List<FormulaModel>)
data class FormulaModel(val name: String, val formula: String, val symbols: String, val whenToUse: String, val commonMistake: String)
data class LessonModel(val title: String, val level: String, val content: String)

@Composable
fun getNavyColor(): Color = if (isSystemInDarkTheme()) Color(0xFFE8EEFF) else Color(0xFF001D31)


