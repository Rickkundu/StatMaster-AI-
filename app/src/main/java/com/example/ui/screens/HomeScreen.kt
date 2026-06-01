package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppHeader
import com.example.ui.components.PremiumFeatureCard
import com.example.ui.components.PremiumSearchBar
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppSpacing
import com.example.ui.viewmodel.StatsViewModel
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: StatsViewModel,
    onNavigateToTab: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    
    // Rotating tips
    val academicTips = listOf(
        "A p-value ≤ 0.05 is standard in scientific publications, but is increasingly criticized for inflating Type I false positives.",
        "The Central Limit Theorem ensures that sampling distributions of means tend toward normality as N increases, regardless of population shape.",
        "William Gosset published the t-distribution under the pseudonym 'Student' in 1908 while working as Guinness brewery statistician.",
        "Degrees of freedom represent the count of independent observations available to calculate statistical parameters without constraints.",
        "Type I error is a false positive (finding effect when none exists). Type II error is a false negative (missing a true effect)."
    )
    var currentTipIndex by remember { mutableStateOf(0) }

    // Dynamic hour-based greeting
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning, Analytica"
            hour < 17 -> "Good afternoon, Researcher"
            else -> "Good evening, Scholar"
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Minimalist Header Logo Block
            AppHeader(
                viewModel = viewModel,
                onNavigateToTab = onNavigateToTab
            )

            // Dynamic Personalized Greeting
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Welcome to your premium academic workspace. Ready for modeling today?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Beautiful High-Grade AI Query Bar
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PremiumSearchBar(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = "Ask a statistics question (e.g. explain ANOVA)",
                    onSearch = {
                        if (searchText.isNotBlank()) {
                            viewModel.triggerHomeSearch(searchText)
                            onNavigateToTab("ai_search")
                            searchText = ""
                        }
                    }
                )

                // High-Contrast tag suggestion indicators
                val suggestions = listOf("p-value", "t-test", "ANOVA", "Regression")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(suggestions) { item ->
                        SuggestionChip(
                            onClick = {
                                viewModel.triggerHomeSearch("Explain $item concept with formulas")
                                onNavigateToTab("ai_search")
                            },
                            label = { Text(item, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                labelColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = AppShapes.Small
                        )
                    }
                }
            }

            // Rotating "Did You Know?" Fact Card
            Card(
                onClick = {
                    currentTipIndex = (currentTipIndex + 1) % academicTips.size
                },
                shape = AppShapes.Large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Stats facts icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Did You Know?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = academicTips[currentTipIndex],
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Section Title
            Text(
                text = "Primary Research Toolkits",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Grid of Primary modules
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumFeatureCard(
                        title = "AI Assistant",
                        subtitle = "Stat derivations & explanations",
                        icon = Icons.Default.Chat,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBackground = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        onClick = { onNavigateToTab("ai_search") },
                        isNew = true,
                        modifier = Modifier.weight(1f)
                    )
                    
                    PremiumFeatureCard(
                        title = "Stat Tables",
                        subtitle = "Z, t, Chi-sq & F critical limits",
                        icon = Icons.Default.GridOn,
                        iconTint = Color(0xFF10B981),
                        iconBackground = Color(0xFF10B981).copy(alpha = 0.12f),
                        onClick = { onNavigateToTab("tables") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumFeatureCard(
                        title = "Calculators",
                        subtitle = "Run tests & calculate probabilities",
                        icon = Icons.Default.Calculate,
                        iconTint = Color(0xFFF59E0B),
                        iconBackground = Color(0xFFF59E0B).copy(alpha = 0.12f),
                        onClick = { onNavigateToTab("calculators") },
                        modifier = Modifier.weight(1f)
                    )
                    
                    PremiumFeatureCard(
                        title = "Graphs",
                        subtitle = "Plot curves & scatter charts",
                        icon = Icons.Default.Timeline,
                        iconTint = Color(0xFF38BDF8),
                        iconBackground = Color(0xFF38BDF8).copy(alpha = 0.12f),
                        onClick = {
                            viewModel.navigateToSubScreen("graphs")
                            onNavigateToTab("more")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumFeatureCard(
                        title = "R Workspace",
                        subtitle = "Offline compiler console",
                        icon = Icons.Default.Code,
                        iconTint = Color(0xFFC084FC),
                        iconBackground = Color(0xFFC084FC).copy(alpha = 0.12f),
                        onClick = {
                            viewModel.navigateToSubScreen("r_workspace")
                            onNavigateToTab("more")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    
                    PremiumFeatureCard(
                        title = "Formula Library",
                        subtitle = "Academic equation derivations",
                        icon = Icons.Default.Book,
                        iconTint = Color(0xFFEC4899),
                        iconBackground = Color(0xFFEC4899).copy(alpha = 0.12f),
                        onClick = {
                            viewModel.navigateToSubScreen("formulas")
                            onNavigateToTab("more")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
