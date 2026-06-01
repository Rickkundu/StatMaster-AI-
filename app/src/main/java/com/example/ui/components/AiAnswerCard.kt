package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PolishBlueSecondary
import com.example.ui.theme.PolishNavyDark
import org.json.JSONObject

data class StructuredAiAnswer(
    val title: String,
    val shortExplanation: String,
    val equationsLatex: List<String>,
    val symbolDefinitions: List<String>,
    val steps: List<String>,
    val example: String,
    val interpretation: String,
    val assumptions: List<String>,
    val graphSuggestion: String?,
    val references: List<String>
)

fun parseStructuredAnswer(raw: String): StructuredAiAnswer? {
    try {
        val cleanStr = raw.trim()
        if (!cleanStr.startsWith("{")) return null
        val obj = JSONObject(cleanStr)
        
        val title = obj.optString("title", "Statistical Summary")
        val shortExplanation = obj.optString("shortExplanation", "")
        
        val eqList = mutableListOf<String>()
        val eqArray = obj.optJSONArray("equationsLatex")
        if (eqArray != null) {
            for (i in 0 until eqArray.length()) {
                eqList.add(eqArray.getString(i))
            }
        }
        
        val symList = mutableListOf<String>()
        val symArray = obj.optJSONArray("symbolDefinitions")
        if (symArray != null) {
            for (i in 0 until symArray.length()) {
                symList.add(symArray.getString(i))
            }
        }
        
        val stepList = mutableListOf<String>()
        val stepArray = obj.optJSONArray("steps")
        if (stepArray != null) {
            for (i in 0 until stepArray.length()) {
                stepList.add(stepArray.getString(i))
            }
        }
        
        val example = obj.optString("example", "")
        val interpretation = obj.optString("interpretation", "")
        
        val assList = mutableListOf<String>()
        val assArray = obj.optJSONArray("assumptions")
        if (assArray != null) {
            for (i in 0 until assArray.length()) {
                assList.add(assArray.getString(i))
            }
        }
        
        val graphSuggestion = if (obj.has("graphSuggestion")) obj.optString("graphSuggestion") else null
        
        val refList = mutableListOf<String>()
        val refArray = obj.optJSONArray("references")
        if (refArray != null) {
            for (i in 0 until refArray.length()) {
                refList.add(refArray.getString(i))
            }
        }
        
        return StructuredAiAnswer(
            title = title,
            shortExplanation = shortExplanation,
            equationsLatex = eqList,
            symbolDefinitions = symList,
            steps = stepList,
            example = example,
            interpretation = interpretation,
            assumptions = assList,
            graphSuggestion = graphSuggestion,
            references = refList
        )
    } catch (e: Exception) {
        return null
    }
}

@Composable
fun AiAnswerCard(
    rawText: String,
    modifier: Modifier = Modifier,
    onReset: () -> Unit = {}
) {
    val structured = remember(rawText) { parseStructuredAnswer(rawText) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Analysis Result",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = structured?.title ?: "Statistical Report",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                IconButton(onClick = onReset) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            if (structured != null) {
                // Render beautiful structured items!
                
                // 1. Short Explanation
                if (structured.shortExplanation.isNotBlank()) {
                    Text(
                        text = "CONCEPT DESCRIPTION",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = structured.shortExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 2. Equation Block
                if (structured.equationsLatex.isNotEmpty()) {
                    structured.equationsLatex.forEach { eq ->
                        EquationBlock(
                            equation = eq,
                            label = "Statistical Formula"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // 3. Symbol Definitions
                if (structured.symbolDefinitions.isNotEmpty()) {
                    Text(
                        text = "SYMBOLS DEFINED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    structured.symbolDefinitions.forEach { sym ->
                        Row(
                            modifier = Modifier.padding(bottom = 6.dp, start = 8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("•", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 8.dp))
                            // Render inline symbol nicely via simple math blocks if needed, here just text
                            Text(
                                text = sym,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 4. Steps / Calculation
                if (structured.steps.isNotEmpty()) {
                    Text(
                        text = "STEP-BY-STEP CALCULATION",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    structured.steps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 12.dp, top = 2.dp)
                                    .size(18.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (idx + 1).toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 5. Practical Example
                if (structured.example.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = "Example", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WORKED EXAMPLE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            // Might contain LaTeX, use MathRenderer
                            MathRenderer(
                                text = structured.example,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 6. Interpretation
                if (structured.interpretation.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PolishBlueSecondary.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Psychology, contentDescription = "Interpretation", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "INTERPRETATION & CONFINES",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = structured.interpretation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 7. Assumptions
                if (structured.assumptions.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = "Assumptions", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "REQUIRED TESTING ASSUMPTIONS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            structured.assumptions.forEach { ass ->
                                Row(modifier = Modifier.padding(bottom = 4.dp)) {
                                    Text("•", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(end = 8.dp))
                                    Text(text = ass, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 8. References
                if (structured.references.isNotEmpty()) {
                    Text(
                        text = "ACADEMIC SOURCES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    structured.references.forEach { ref ->
                        ReferenceCard(reference = ref)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

            } else {
                // JSON parsing failed, fallback to direct LaTeX markdown renderer to be absolutely safe!
                MathRenderer(
                    text = rawText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
