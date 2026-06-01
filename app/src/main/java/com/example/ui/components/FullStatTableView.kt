package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.statistics.StatsEngine
import kotlin.math.roundToInt

@Composable
fun FullStatTableView(
    tableId: String,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCell by remember { mutableStateOf<Triple<String, String, String>?>(null) } // Row, Col, Value
    val clipboardManager = LocalClipboardManager.current

    // Generate table data based on tableId
    val (headers, rows) = remember(tableId) {
        generateTableData(tableId)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search & Export Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search value...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                textStyle = MaterialTheme.typography.bodySmall,
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).height(48.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
                onClick = {
                    val csv = buildString {
                        append(headers.joinToString(",")).append("\n")
                        rows.forEach { row ->
                            append(row.first).append(",").append(row.second.joinToString(",")).append("\n")
                        }
                    }
                    clipboardManager.setText(AnnotatedString(csv))
                },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = "Grab CSV", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy CSV", fontSize = 11.sp)
            }
        }

        // Active selection card
        selectedCell?.let { (row, col, valStr) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Selected coordinate:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Row ($row) × Column ($col)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("Computed Value: $valStr", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    IconButton(onClick = { clipboardManager.setText(AnnotatedString(valStr)) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy cell value", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Horizontal & Vertical Scrollable Main Spreadsheet Frame
        val horizScrollState = rememberScrollState()
        val vertScrollState = rememberScrollState()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(max = 380.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(vertScrollState)
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(horizScrollState)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    // Header Row
                    headers.forEachIndexed { index, header ->
                        Box(
                            modifier = Modifier
                                .width(if (index == 0) 74.dp else 70.dp)
                                .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = header,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Table Rows
                rows.forEach { (rowHeader, rowCells) ->
                    Row(
                        modifier = Modifier.horizontalScroll(horizScrollState)
                    ) {
                        // First Col Sticky Row Header Indicator
                        Box(
                            modifier = Modifier
                                .width(74.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                                .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rowHeader,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Data cells
                        rowCells.forEachIndexed { colIndex, cellVal ->
                            val colHeader = if (colIndex + 1 < headers.size) headers[colIndex + 1] else ""
                            val isMatched = searchQuery.isNotBlank() && cellVal.contains(searchQuery, ignoreCase = true)
                            val isSelected = selectedCell?.first == rowHeader && selectedCell?.second == colHeader

                            Box(
                                modifier = Modifier
                                    .width(70.dp)
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                                            isMatched -> Color(0xFFFEF3C7) // soft highlighted amber
                                            else -> Color.Transparent
                                        }
                                    )
                                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                                    .clickable {
                                        selectedCell = Triple(rowHeader, colHeader, cellVal)
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cellVal,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isMatched) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun generateTableData(tableId: String): Pair<List<String>, List<Pair<String, List<String>>>> {
    val headers = mutableListOf<String>()
    val rows = mutableListOf<Pair<String, List<String>>>()

    when (tableId) {
        "z_table" -> {
            // Standard Normal Z: 0.0 to 3.0, step 0.1
            headers.add("Z")
            for (j in 0..9) {
                headers.add(String.format(".%02d", j))
            }
            for (i in 0..30) {
                val zBase = i.toDouble() / 10.0
                val cells = mutableListOf<String>()
                for (j in 0..9) {
                    val z = zBase + (j.toDouble() / 100.0)
                    val p = StatsEngine.normalCdf(z)
                    cells.add(String.format("%.4f", p))
                }
                rows.add(String.format("%.1f", zBase) to cells)
            }
        }
        "t_table" -> {
            // Column headers are alpha values: 0.10, 0.05, 0.025, 0.01, 0.005
            headers.add("df")
            headers.addAll(listOf("t.10", "t.05", "t.025", "t.01", "t.005"))

            val dfs = (1..30).toList() + listOf(40, 60, 120)
            dfs.forEach { df ->
                val cells = mutableListOf<String>()
                listOf(0.90, 0.95, 0.975, 0.99, 0.995).forEach { p ->
                    val tVal = StatsEngine.inverseTCdf(p, df.toDouble())
                    cells.add(String.format("%.3f", tVal))
                }
                rows.add(df.toString() to cells)
            }
        }
        "chisq_table" -> {
            // Columns are alpha right-tail values: 0.99, 0.95, 0.90, 0.10, 0.05, 0.01
            headers.add("df")
            headers.addAll(listOf("χ².99", "χ².95", "χ².90", "χ².10", "χ².05", "χ².01"))

            val dfs = (1..20).toList() + listOf(25, 30)
            dfs.forEach { df ->
                val cells = mutableListOf<String>()
                listOf(0.01, 0.05, 0.10, 0.90, 0.95, 0.99).forEach { rightP ->
                    val cValue = StatsEngine.inverseChiSquareCdf(rightP, df.toDouble())
                    cells.add(String.format("%.3f", cValue))
                }
                rows.add(df.toString() to cells)
            }
        }
        "f_table" -> {
            // FTable: Columns df1 (numerator), rows df2 (denominator). Alpha = 0.05 fixed
            headers.add("df₂\\df₁")
            val df1s = listOf(1, 2, 3, 4, 5, 8, 10, 15)
            df1s.forEach { headers.add("df₁=$it") }

            val df2s = listOf(1, 2, 3, 4, 5, 6, 8, 10, 12, 15, 20, 30)
            df2s.forEach { df2 ->
                val cells = mutableListOf<String>()
                df1s.forEach { df1 ->
                    val fVal = StatsEngine.inverseFCdf(0.95, df1.toDouble(), df2.toDouble())
                    cells.add(String.format("%.2f", fVal))
                }
                rows.add("df₂=$df2" to cells)
            }
        }
        "binomial_table" -> {
            // Binomial: trials n = 10, Columns are probability p values. Rows are successes k.
            headers.add("k\\p")
            val ps = listOf(0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9)
            ps.forEach { headers.add(String.format("p=%.1f", it)) }

            val n = 10
            for (k in 0..n) {
                val cells = mutableListOf<String>()
                ps.forEach { p ->
                    val prob = StatsEngine.binomialProbability(k, n, p)
                    cells.add(String.format("%.4f", prob))
                }
                rows.add("k=$k" to cells)
            }
        }
        "poisson_table" -> {
            // Poisson: Columns lambda rates. Rows successes k.
            headers.add("k\\λ")
            val lambdas = listOf(0.5, 1.0, 1.5, 2.0, 3.0, 4.0, 5.0, 7.5, 10.0)
            lambdas.forEach { headers.add(String.format("λ=%.1f", it)) }

            for (k in 0..12) {
                val cells = mutableListOf<String>()
                lambdas.forEach { l ->
                    val prob = StatsEngine.poissonProbability(k, l)
                    cells.add(String.format("%.4f", prob))
                }
                rows.add("k=$k" to cells)
            }
        }
        "critical_values" -> {
            // Common thresholds
            headers.add("LimitType")
            headers.addAll(listOf("α=0.10", "α=0.05", "α=0.01"))

            // Row 1: Z One-tailed
            val z1 = listOf(0.90, 0.95, 0.99).map { String.format("%.3f", StatsEngine.inverseNormalCdf(it)) }
            rows.add("Z (1-tail)" to z1)

            // Row 2: Z Two-tailed
            val z2 = listOf(0.95, 0.975, 0.995).map { String.format("±%.3f", StatsEngine.inverseNormalCdf(it)) }
            rows.add("Z (2-tail)" to z2)

            // Row 3: t (df=15, 2-tailed)
            val t1 = listOf(0.95, 0.975, 0.995).map { String.format("±%.3f", StatsEngine.inverseTCdf(it, 15.0)) }
            rows.add("t, df=15" to t1)

            // Row 4: t (df=30, 2-tailed)
            val t2 = listOf(0.95, 0.975, 0.995).map { String.format("±%.3f", StatsEngine.inverseTCdf(it, 30.0)) }
            rows.add("t, df=30" to t2)
        }
    }
    return headers to rows
}
