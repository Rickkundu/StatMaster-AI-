package com.example.data.repository

import com.example.data.remote.RCompilerApi
import com.example.data.remote.RExecutionRequest
import com.example.data.remote.RExecutionResponse
import com.example.statistics.StatsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class RCompilerRepository(private val api: RCompilerApi = RCompilerApi.create()) {

    suspend fun executeRCode(code: String, sharedNumbers: List<Double>): RExecutionResponse = withContext(Dispatchers.IO) {
        try {
            // Attempt remote server sandbox R run
            api.runRCode(RExecutionRequest(code))
        } catch (e: Exception) {
            // Fallback: Run offline simulated compilation
            executeSimulatedR(code, sharedNumbers)
        }
    }

    private fun executeSimulatedR(code: String, sharedNumbers: List<Double>): RExecutionResponse {
        val lines = code.split("\n").map { it.trim() }
        val outputBuilder = StringBuilder()

        val definedVariables = mutableSetOf<String>("iris", "mtcars")
        if (sharedNumbers.isNotEmpty()) {
            definedVariables.add("my_data")
            definedVariables.add("x")
        }

        val irisSepalLength = listOf(5.1, 4.9, 4.7, 4.6, 5.0, 5.4, 4.6, 5.0, 4.4, 4.9, 5.4, 4.8, 4.8, 4.3, 5.8)
        val irisSepalWidth  = listOf(3.5, 3.0, 3.2, 3.1, 3.6, 3.9, 3.4, 3.4, 2.9, 3.1, 3.7, 3.4, 3.0, 3.0, 4.0)
        val mtcarsMpg = listOf(21.0, 21.0, 22.8, 21.4, 18.7, 18.1, 14.3, 24.4, 22.8, 19.2, 17.8, 16.4, 17.3, 15.2, 10.4)
        val mtcarsWt  = listOf(2.62, 2.875, 2.32, 3.215, 3.44, 3.46, 3.57, 3.19, 3.15, 3.44, 3.44, 4.07, 3.73, 3.78, 5.25)

        var hasPlot = false
        var plotBase64: String? = null
        val warnings = mutableListOf<String>()

        for (line in lines) {
            if (line.isEmpty() || line.startsWith("#")) continue

            val lowered = line.lowercase(Locale.ROOT)

            if (line.contains("<-")) {
                val varName = line.substringBefore("<-").trim()
                val varVal = line.substringAfter("<-").trim()
                if (varName.isNotEmpty()) {
                    definedVariables.add(varName)
                }
                continue
            }

            val functionNames = listOf("mean", "sd", "summary", "plot", "hist", "lm")
            var undefinedVarName: String? = null

            for (func in functionNames) {
                if (lowered.startsWith("$func(")) {
                    val paramSpec = line.substringAfter("(").substringBeforeLast(")").trim()
                    if (func == "lm" && paramSpec.contains("~")) {
                        val sides = paramSpec.split("~")
                        for (side in sides) {
                            val cleanSide = side.trim()
                            val baseVar = cleanSide.substringBefore("$").trim()
                            if (baseVar.isNotEmpty() && baseVar !in definedVariables) {
                                undefinedVarName = baseVar
                                break
                            }
                        }
                    } else if (paramSpec.isNotEmpty() && !paramSpec.startsWith("\"") && !paramSpec.startsWith("'") && paramSpec.toDoubleOrNull() == null) {
                        val baseVar = paramSpec.substringBefore("(").substringBefore(",").trim()
                        if (baseVar.isNotEmpty() && baseVar !in definedVariables && baseVar.toDoubleOrNull() == null) {
                            undefinedVarName = baseVar
                        }
                    }
                }
            }

            if (undefinedVarName != null) {
                return RExecutionResponse(
                    success = false,
                    output = "",
                    error = "object '$undefinedVarName' not found",
                    errorLine = line,
                    hint = "Check whether all variables are defined before using them.",
                    plots = emptyList(),
                    executionTimeMs = 12
                )
            }

            when {
                lowered.startsWith("library(") -> {
                    val lib = line.substringAfter("(").substringBefore(")").trim().replace("\"", "").replace("'", "")
                    outputBuilder.append("Loading required package: $lib\n")
                }
                lowered == "help()" || lowered == "help" -> {
                    outputBuilder.append("StatMaster R-like environment support console lists:\n")
                    outputBuilder.append(" • summary(x)        - Provides five-number summary and mean of x\n")
                    outputBuilder.append(" • mean(x), sd(x)    - Calculates Mean and Standard Deviation\n")
                    outputBuilder.append(" • lm(y ~ x)         - Simple Linear Regression on variables\n")
                    outputBuilder.append(" • plot(x, y)        - Draws beautiful Scatterplot\n")
                    outputBuilder.append(" • hist(x)           - Draws Sample frequency histogram\n")
                    outputBuilder.append(" • head(iris)        - Browse multivariate classical datasets\n")
                    outputBuilder.append(" • head(mtcars)      - Gas consumption data\n")
                }
                lowered == "head(iris)" -> {
                    outputBuilder.append("    Sepal.Length Sepal.Width Petal.Length Petal.Width   Species\n")
                    for (i in 0 until 5) {
                        outputBuilder.append("${i+1}          ${irisSepalLength[i]}         ${irisSepalWidth[i]}          1.4         0.2    setosa\n")
                    }
                }
                lowered == "head(mtcars)" -> {
                    outputBuilder.append("                   mpg cyl  disp  hp   drat    wt  qsec vs am gear carb\n")
                    val names = listOf("Mazda RX4", "Mazda RX4 Wag", "Datsun 710", "Hornet 4 Drive", "Hornet Sportabout")
                    for (i in 0 until 5) {
                        outputBuilder.append(String.format("%-18s %.1f   6 160.0 110   3.90 %.3f 16.46  0  1    4    4\n", names[i], mtcarsMpg[i], mtcarsWt[i]))
                    }
                }
                lowered == "summary(iris)" -> {
                    outputBuilder.append("  Sepal.Length    Sepal.Width  \n")
                    outputBuilder.append(" Min.   :4.300   Min.   :2.900  \n")
                    outputBuilder.append(" 1st Qu.:4.650   1st Qu.:3.000  \n")
                    outputBuilder.append(" Median :4.850   Median :3.400  \n")
                    outputBuilder.append(" Mean   :4.893   Mean   :3.347  \n")
                    outputBuilder.append(" 3rd Qu.:5.050   3rd Qu.:3.550  \n")
                    outputBuilder.append(" Max.   :5.800   Max.   :4.000  \n")
                }
                lowered.startsWith("summary(") -> {
                    val varName = line.substringAfter("(").substringBefore(")").trim()
                    val targetData = if (varName == "x" || varName == "my_data") sharedNumbers else null
                    if (targetData != null) {
                        val stats = StatsEngine.calculateDescriptive(targetData)
                        if (stats != null) {
                            outputBuilder.append("   Min. 1st Qu.  Median    Mean 3rd Qu.    Max.\n")
                            outputBuilder.append(String.format("  %.1f   %.1f   %.1f   %.1f   %.1f   %.1f\n",
                                stats.min, stats.q1, stats.median, stats.mean, stats.q3, stats.max))
                        }
                    } else {
                        outputBuilder.append("Error in summary($varName): object '$varName' not found.\n")
                    }
                }
                lowered.startsWith("mean(") -> {
                    val varName = line.substringAfter("(").substringBefore(")").trim()
                    val targetData = if (varName == "x" || varName == "my_data") sharedNumbers else null
                    if (targetData != null) {
                        if (targetData.isNotEmpty()) {
                            outputBuilder.append(String.format("[1] %.5f\n", targetData.average()))
                        } else {
                            outputBuilder.append("[1] NaN\n")
                        }
                    } else {
                        outputBuilder.append("Error: object '$varName' not found.\n")
                    }
                }
                lowered.startsWith("sd(") -> {
                    val varName = line.substringAfter("(").substringBefore(")").trim()
                    val targetData = if (varName == "x" || varName == "my_data") sharedNumbers else null
                    if (targetData != null) {
                        val stdev = StatsEngine.calculateDescriptive(targetData)?.stdDev ?: 0.0
                        outputBuilder.append(String.format("[1] %.5f\n", stdev))
                    } else {
                        outputBuilder.append("Error: object '$varName' not found.\n")
                    }
                }
                lowered.startsWith("lm(") -> {
                    val formulaSpec = line.substringAfter("(").substringBefore(")").trim()
                    val parts = formulaSpec.split("~")
                    if (parts.size == 2) {
                        val lhs = parts[0].trim().lowercase(Locale.ROOT)
                        val rhs = parts[1].trim().lowercase(Locale.ROOT)

                        if (lhs == "mtcars\$mpg" && rhs == "mtcars\$wt") {
                            val reg = StatsEngine.simpleLinearRegression(mtcarsWt, mtcarsMpg)
                            if (reg != null) {
                                outputBuilder.append("Call:\nlm(formula = mtcars\$mpg ~ mtcars\$wt)\n\n")
                                outputBuilder.append("Coefficients:\n")
                                outputBuilder.append(String.format(" (Intercept)    mtcars\$wt  \n   %.4f       %.4f  \n\n", reg.intercept, reg.slope))
                            }
                        } else {
                            outputBuilder.append("Error: Formula variables are not matching offline preloaded symbols.\n")
                        }
                    }
                }
                lowered.startsWith("plot(") || lowered.startsWith("hist(") -> {
                    hasPlot = true
                    plotBase64 = "SIMULATED_PLOT_TRIGGER"
                    outputBuilder.append("[Graphics Device: Output plot generated]\n")
                }
                else -> {
                    if (definedVariables.contains(line)) {
                        if (line == "x" || line == "my_data") {
                            outputBuilder.append("[1] ${sharedNumbers.joinToString(" ")}\n")
                        } else {
                            outputBuilder.append("[1] Active console variable $line\n")
                        }
                    } else {
                        outputBuilder.append("Executed: $line\n")
                    }
                }
            }
        }

        return RExecutionResponse(
            success = true,
            output = outputBuilder.toString(),
            error = "",
            errorLine = null,
            hint = "",
            warnings = warnings,
            plots = if (hasPlot) listOf(plotBase64 ?: "") else emptyList(),
            executionTimeMs = 45
        )
    }
}
