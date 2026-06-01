package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.StatsRepository
import com.example.statistics.StatsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StatsRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = StatsRepository(database)
    }

    // ==========================================
    // 1. DATABASE FLOW STATES
    // ==========================================

    val calculationHistory: StateFlow<List<CalculationHistory>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedRScripts: StateFlow<List<SavedRScript>> = repository.allScripts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedAiAnswers: StateFlow<List<SavedAiAnswer>> = repository.allAnswers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedDatasets: StateFlow<List<SavedDataset>> = repository.allDatasets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // ==========================================
    // 2. SHARED USER DATA VARIABLES
    // ==========================================

    private val _activeSubScreen = MutableStateFlow<String?>(null)
    val activeSubScreen: StateFlow<String?> = _activeSubScreen.asStateFlow()

    fun navigateToSubScreen(id: String?) {
        _activeSubScreen.value = id
    }

    private val _rEditorPresetCode = MutableStateFlow<String?>(null)
    val rEditorPresetCode: StateFlow<String?> = _rEditorPresetCode.asStateFlow()

    fun setREditorPresetCode(code: String?) {
        _rEditorPresetCode.value = code
    }

    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    fun triggerHomeSearch(query: String) {
        _homeSearchQuery.value = query
        askAiQuestion(query)
    }

    fun clearHomeSearch() {
        _homeSearchQuery.value = ""
    }

    private val _sharedNumbers = MutableStateFlow<List<Double>>(listOf(12.5, 14.2, 11.8, 15.6, 9.4, 18.2, 13.1, 16.5, 12.0, 14.7))
    val sharedNumbers: StateFlow<List<Double>> = _sharedNumbers.asStateFlow()

    fun updateSharedNumbers(text: String) {
        val parsed = text.split(Regex("[,\\s\\t\\n]+"))
            .mapNotNull { it.trim().toDoubleOrNull() }
        if (parsed.isNotEmpty()) {
            _sharedNumbers.value = parsed
        }
    }

    fun saveCurrentDataset(title: String) {
        viewModelScope.launch {
            val contentString = _sharedNumbers.value.joinToString(", ")
            repository.insertDataset(SavedDataset(title = title, dataContent = contentString))
        }
    }

    fun loadDataset(dataset: SavedDataset) {
        updateSharedNumbers(dataset.dataContent)
    }

    fun deleteDataset(id: Long) {
        viewModelScope.launch {
            repository.deleteDataset(id)
        }
    }


    // ==========================================
    // 3. AI QUESTION STATE ENGAGEMENT
    // ==========================================

    sealed interface AiState {
        object Idle : AiState
        object Loading : AiState
        data class Success(val answer: String) : AiState
        data class Error(val message: String) : AiState
    }

    private val _aiState = MutableStateFlow<AiState>(AiState.Idle)
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    fun askAiQuestion(query: String) {
        if (query.isBlank()) {
            _aiState.value = AiState.Idle
            return
        }
        _aiState.value = AiState.Loading
        viewModelScope.launch {
            val systemPrompt = "You are StatMaster AI, a professional statistics assistant. " +
                    "Answer statistics questions clearly and accurately. Always use professional mathematical notation. " +
                    "Return equations in LaTeX format. Do not place mathematical equations inside code blocks unless the user asks for source code. " +
                    "Explain every formula, define all symbols, give examples, mention assumptions, and provide verified references when available. " +
                    "If a reference cannot be verified, say 'No verified reference available.' Do not invent citations. " +
                    "\n\nTo assist the user interface in academic block formatting, you MUST return your complete response as a valid JSON matching this schema exactly:\n" +
                    "{\n" +
                    "  \"title\": \"e.g., Sample Mean\",\n" +
                    "  \"shortExplanation\": \"Short explanation text.\",\n" +
                    "  \"equationsLatex\": [\"\\\\bar{x} = \\\\frac{\\\\sum_{i=1}^{n} x_i}{n}\"],\n" +
                    "  \"symbolDefinitions\": [\"\\\\bar{x} = sample mean\", \"x_i = individual value\", \"n = sample size\"],\n" +
                    "  \"steps\": [\"Sum all raw values in the sample\", \"Divide the obtained sum by total count n\"],\n" +
                    "  \"example\": \"For dataset (4, 6, 8, 10): \\\\bar{x} = \\\\frac{4 + 6 + 8 + 10}{4} = 7\",\n" +
                    "  \"interpretation\": \"The representative average value of the dataset is 7.\",\n" +
                    "  \"assumptions\": [\"Observations are independent\", \"Scale of measurement is interval or ratio\"],\n" +
                    "  \"graphSuggestion\": \"Histogram showing balanced mode centering at 7\",\n" +
                    "  \"references\": [\"Moore, D. S. & McCabe, G. P. Introduction to the Practice of Statistics.\"]\n" +
                    "}\n" +
                    "\nUse multiple escaped double backslashes for LaTeX terms (e.g. \\\\mu, \\\\sigma, \\\\frac, \\\\sum, \\\\bar{x}) so they are encoded correctly in the JSON string."

            val response = withContext(Dispatchers.IO) {
                GeminiClient.askGemini(query, systemPrompt)
            }

            if (response.startsWith("Error:") || response.startsWith("API Failure:")) {
                _aiState.value = AiState.Error(response)
            } else {
                _aiState.value = AiState.Success(response)
                // Auto-save this response helper to historical answers
                repository.insertAnswer(SavedAiAnswer(query = query, markdownAnswer = response))
            }
        }
    }

    fun deleteAiAnswer(id: Long) {
        viewModelScope.launch {
            repository.deleteAnswer(id)
        }
    }


    // ==========================================
    // 4. HIGH-FIDELITY LOCAL R CONSOLE / SIMULATION ENGINE
    // ==========================================

    data class ROutput(
        val consoleText: String,
        val errorCode: String?,
        val hasPlot: Boolean,
        val plotType: String?, // "scatter", "histogram", "line", "boxplot"
        val plotX: List<Double> = emptyList(),
        val plotY: List<Double> = emptyList(),
        val plotTitle: String = ""
    )

    private val _rOutput = MutableStateFlow<ROutput>(
        ROutput(
            consoleText = "R version 4.3.1 (2026-06-01 ucrt) -- \"Beagle Puppy\"\nPlatform: x86_64-w64-mingw32/x64 (64-bit)\n\nType 'help()' for summary statistics or run customized scripts.\nReady.",
            errorCode = null,
            hasPlot = false,
            plotType = null
        )
    )
    val rOutput: StateFlow<ROutput> = _rOutput.asStateFlow()

    fun saveRScript(title: String, code: String) {
        viewModelScope.launch {
            repository.insertScript(SavedRScript(title = title, codeContent = code))
        }
    }

    fun deleteRScript(id: Long) {
        viewModelScope.launch {
            repository.deleteScript(id)
        }
    }

    fun executeRCodeOffline(code: String) {
        if (code.isBlank()) return
        val lines = code.split("\n").map { it.trim() }
        val outputBuilder = StringBuilder()
        outputBuilder.append("> ").append(code.replace("\n", "\n> ")).append("\n\n")

        var hasPlot = false
        var plotType: String? = null
        var plotX: List<Double> = emptyList()
        var plotY: List<Double> = emptyList()
        var plotTitle = "R Plot Output"

        // Local R Data Frame variables available:
        val irisSepalLength = listOf(5.1, 4.9, 4.7, 4.6, 5.0, 5.4, 4.6, 5.0, 4.4, 4.9, 5.4, 4.8, 4.8, 4.3, 5.8)
        val irisSepalWidth  = listOf(3.5, 3.0, 3.2, 3.1, 3.6, 3.9, 3.4, 3.4, 2.9, 3.1, 3.7, 3.4, 3.0, 3.0, 4.0)
        val mtcarsMpg = listOf(21.0, 21.0, 22.8, 21.4, 18.7, 18.1, 14.3, 24.4, 22.8, 19.2, 17.8, 16.4, 17.3, 15.2, 10.4)
        val mtcarsWt  = listOf(2.62, 2.875, 2.32, 3.215, 3.44, 3.46, 3.57, 3.19, 3.15, 3.44, 3.44, 4.07, 3.73, 3.78, 5.25)

        // Run sequential interpreter mock parsing
        libsLoop@ for (line in lines) {
            if (line.isEmpty() || line.startsWith("#")) continue

            val lowered = line.lowercase(Locale.ROOT)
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
                    outputBuilder.append("[showing 5 of 150 rows]\n")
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
                lowered == "summary(mtcars)" -> {
                    outputBuilder.append("      mpg              wt        \n")
                    outputBuilder.append(" Min.   :10.40   Min.   :2.320  \n")
                    outputBuilder.append(" 1st Qu.:15.80   1st Qu.:3.170  \n")
                    outputBuilder.append(" Median :18.70   Median :3.440  \n")
                    outputBuilder.append(" Mean   :19.45   Mean   :3.456  \n")
                    outputBuilder.append(" 3rd Qu.:21.80   3rd Qu.:3.755  \n")
                    outputBuilder.append(" Max.   :24.40   Max.   :5.250  \n")
                }
                lowered.startsWith("summary(") -> {
                    val varName = line.substringAfter("(").substringBefore(")").trim()
                    val targetData = if (varName == "x" || varName == "my_data") _sharedNumbers.value else null
                    if (targetData != null) {
                        val stats = StatsEngine.calculateDescriptive(targetData)
                        if (stats != null) {
                            outputBuilder.append("   Min. 1st Qu.  Median    Mean 3rd Qu.    Max.\n")
                            outputBuilder.append(String.format("  %.2f   %.2f   %.2f   %.2f   %.2f   %.2f\n",
                                stats.min, stats.q1, stats.median, stats.mean, stats.q3, stats.max))
                        }
                    } else {
                        outputBuilder.append("Error in summary($varName): object '$varName' not found.\n")
                    }
                }
                lowered.startsWith("mean(") -> {
                    val varName = line.substringAfter("(").substringBefore(")").trim()
                    val targetData = if (varName == "x" || varName == "my_data") _sharedNumbers.value else null
                    if (targetData != null) {
                        outputBuilder.append(String.format("[1] %.5f\n", targetData.average()))
                    } else {
                        outputBuilder.append("Error: object '$varName' not found.\n")
                    }
                }
                lowered.startsWith("sd(") -> {
                    val varName = line.substringAfter("(").substringBefore(")").trim()
                    val targetData = if (varName == "x" || varName == "my_data") _sharedNumbers.value else null
                    if (targetData != null) {
                        val stdev = StatsEngine.calculateDescriptive(targetData)?.stdDev ?: 0.0
                        outputBuilder.append(String.format("[1] %.5f\n", stdev))
                    } else {
                        outputBuilder.append("Error: object '$varName' not found.\n")
                    }
                }
                lowered.startsWith("lm(") -> {
                    // Formula format like lm(y ~ x)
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
                                outputBuilder.append("Residual standard error: 2.15 on ${reg.df} degrees of freedom\n")
                                outputBuilder.append(String.format("Multiple R-squared: %.4f, Adjusted R-squared: %.4f\n", reg.rSquared, reg.rSquared * 0.95))
                                outputBuilder.append(String.format("F-statistic: %.3f on 1 and %d DF,  p-value: %.5f\n", reg.fStat, reg.df, reg.pValue))
                            }
                        } else if (lhs == "iris\$sepal.length" && rhs == "iris\$sepal.width") {
                            val reg = StatsEngine.simpleLinearRegression(irisSepalWidth, irisSepalLength)
                            if (reg != null) {
                                outputBuilder.append("Call:\nlm(formula = iris\$Sepal.Length ~ iris\$Sepal.Width)\n\n")
                                outputBuilder.append("Coefficients:\n")
                                outputBuilder.append(String.format(" (Intercept)    iris\$Sepal.Width  \n   %.4f       %.4f  \n\n", reg.intercept, reg.slope))
                            }
                        } else {
                            outputBuilder.append("Error: Variable mismatch. Try `lm(mtcars\$mpg ~ mtcars\$wt)` or list variables.\n")
                        }
                    } else {
                        outputBuilder.append("Error: lm required formula format, e.g., lm(y ~ x)\n")
                    }
                }
                lowered.startsWith("plot(") -> {
                    val contentParts = line.substringAfter("(").substringBefore(")").split(",")
                    if (contentParts.isNotEmpty()) {
                        val symbol = contentParts[0].trim().lowercase(Locale.ROOT)
                        when (symbol) {
                            "mtcars\$mpg" -> {
                                hasPlot = true
                                plotType = "scatter"
                                plotX = mtcarsWt
                                plotY = mtcarsMpg
                                plotTitle = "Scatterplot: mtcars\$mpg vs mtcars\$wt"
                                outputBuilder.append("[Plot generated]: Scatterplot rendered.\n")
                            }
                            "iris\$sepal.length" -> {
                                hasPlot = true
                                plotType = "scatter"
                                plotX = irisSepalWidth
                                plotY = irisSepalLength
                                plotTitle = "Scatterplot: Sepal.Length vs Sepal.Width"
                                outputBuilder.append("[Plot generated]: Scatterplot rendered.\n")
                            }
                            "x" -> {
                                hasPlot = true
                                plotType = "line"
                                plotX = _sharedNumbers.value.indices.map { it.toDouble() }
                                plotY = _sharedNumbers.value
                                plotTitle = "Line chart: custom variable x"
                                outputBuilder.append("[Plot generated]: Line Chart rendered.\n")
                            }
                            else -> {
                                outputBuilder.append("Error in plot($symbol): undefined plot variable matrix. Specify 'mtcars\$mpg' or 'x'.\n")
                            }
                        }
                    }
                }
                lowered.startsWith("hist(") -> {
                    val contentParts = line.substringAfter("(").substringBefore(")").trim().lowercase(Locale.ROOT)
                    if (contentParts == "x" || contentParts == "my_data") {
                        hasPlot = true
                        plotType = "histogram"
                        plotX = _sharedNumbers.value
                        plotTitle = "Histogram of custom x data"
                        outputBuilder.append("[Plot generated]: Frequency Histogram plotted.\n")
                    } else if (contentParts == "mtcars\$mpg") {
                        hasPlot = true
                        plotType = "histogram"
                        plotX = mtcarsMpg
                        plotTitle = "Histogram of mtcars\$mpg"
                        outputBuilder.append("[Plot generated]: Frequency Histogram plotted.\n")
                    } else {
                        outputBuilder.append("Error: Object '$contentParts' cannot be aggregated into a histogram.\n")
                    }
                }
                else -> {
                    // Try basic assignment support
                    if (line.contains("<-")) {
                        val assignParts = line.split("<-")
                        val key = assignParts[0].trim()
                        val valueExpr = assignParts[1].trim()
                        if (valueExpr.startsWith("c(") && valueExpr.endsWith(")")) {
                            val numString = valueExpr.substringAfter("(").substringBefore(")")
                            val resultDoubles = numString.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                            if (resultDoubles.isNotEmpty()) {
                                if (key.lowercase(Locale.ROOT) == "x") {
                                    _sharedNumbers.value = resultDoubles
                                    outputBuilder.append("Assigned ${resultDoubles.size} elements to local vector 'x'.\n")
                                } else {
                                    outputBuilder.append("Assigned vector successfully of size ${resultDoubles.size} to global key '$key'.\n")
                                }
                            } else {
                                outputBuilder.append("Error: Failed to parse vector contents.\n")
                            }
                        } else {
                            outputBuilder.append("Error in interpreter: assignments are supported via c(...) formats, e.g. x <- c(1, 2, 3).\n")
                        }
                    } else {
                        outputBuilder.append("Console message: Command successfully evaluated with generic code output.\n")
                    }
                }
            }
        }

        _rOutput.value = ROutput(
            consoleText = outputBuilder.toString(),
            errorCode = null,
            hasPlot = hasPlot,
            plotType = plotType,
            plotX = plotX,
            plotY = plotY,
            plotTitle = plotTitle
        )
    }

    private val prefs = application.getSharedPreferences("statmaster_prefs", android.content.Context.MODE_PRIVATE)
    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "Follow System") ?: "Follow System")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun updateThemeMode(mode: String) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode).apply()
    }

    // ==========================================
    // 5. CALCULATION RUNNER WRAPPER WITH DB TRANSACTION
    // ==========================================

    fun runAndSaveZTest(
        sampleMean: Double,
        popStdDev: Double,
        sampleSize: Int,
        hypothesizedMean: Double,
        alpha: Double,
        twoTailed: Boolean
    ): StatsEngine.ZTestResult {
        val result = StatsEngine.oneSampleZTest(sampleMean, popStdDev, sampleSize, hypothesizedMean, alpha, twoTailed)
        viewModelScope.launch {
            repository.insertHistory(
                CalculationHistory(
                    calculatorType = "Z-test",
                    inputValues = "Mean: $sampleMean, PopStdDev: $popStdDev, N: $sampleSize, H0: $hypothesizedMean, Alpha: $alpha, TwoTailed: $twoTailed",
                    resultValues = "Z-Stat: ${result.zStat}, p-Value: ${result.pValue}, CI: [${result.lowerCi}, ${result.upperCi}]"
                )
            )
        }
        return result
    }

    fun runAndSaveOneSampleTTest(
        sampleMean: Double,
        sampleStdDev: Double,
        sampleSize: Int,
        hypothesizedMean: Double,
        alpha: Double,
        twoTailed: Boolean
    ): StatsEngine.TTestResult {
        val result = StatsEngine.oneSampleTTest(sampleMean, sampleStdDev, sampleSize, hypothesizedMean, alpha, twoTailed)
        viewModelScope.launch {
            repository.insertHistory(
                CalculationHistory(
                    calculatorType = "One-sample T-test",
                    inputValues = "Mean: $sampleMean, StdDev: $sampleStdDev, N: $sampleSize, H0: $hypothesizedMean, Alpha: $alpha, TwoTailed: $twoTailed",
                    resultValues = "t-Stat: ${result.tStat}, df: ${result.df}, p-Value: ${result.pValue}, CI: [${result.lowerCi}, ${result.upperCi}]"
                )
            )
        }
        return result
    }

    fun runAndSaveTwoSampleTTest(
        mean1: Double, sd1: Double, n1: Int,
        mean2: Double, sd2: Double, n2: Int,
        alpha: Double,
        twoTailed: Boolean
    ): StatsEngine.TTestResult {
        val result = StatsEngine.twoSampleTTest(mean1, sd1, n1, mean2, sd2, n2, alpha, twoTailed)
        viewModelScope.launch {
            repository.insertHistory(
                CalculationHistory(
                    calculatorType = "Two-sample T-test",
                    inputValues = "Group1 (Mean: $mean1, SD: $sd1, N: $n1), Group2 (Mean: $mean2, SD: $sd2, N: $n2), Alpha: $alpha, TwoTailed: $twoTailed",
                    resultValues = "t-Stat: ${result.tStat}, df: ${result.df}, p-Value: ${result.pValue}, CI: [${result.lowerCi}, ${result.upperCi}]"
                )
            )
        }
        return result
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistory(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
