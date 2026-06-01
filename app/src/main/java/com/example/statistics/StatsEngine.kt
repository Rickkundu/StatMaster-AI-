package com.example.statistics

import kotlin.math.*

object StatsEngine {

    // ==========================================
    // 1. DESCRIPTIVE STATISTICS
    // ==========================================

    data class DescriptiveResult(
        val mean: Double,
        val median: Double,
        val mode: List<Double>,
        val variance: Double,
        val stdDev: Double,
        val range: Double,
        val min: Double,
        val max: Double,
        val q1: Double,
        val q3: Double,
        val iqr: Double,
        val skewness: Double,
        val kurtosis: Double,
        val cv: Double, // Coefficient of Variation
        val count: Int
    )

    fun calculateDescriptive(data: List<Double>): DescriptiveResult? {
        if (data.isEmpty()) return null
        val n = data.size
        val sorted = data.sorted()
        val min = sorted.first()
        val max = sorted.last()
        val range = max - min

        val mean = data.mean()
        val median = sorted.median()
        val mode = data.mode()

        val variance = if (n > 1) {
            data.map { (it - mean).pow(2) }.sum() / (n - 1)
        } else {
            0.0
        }
        val stdDev = sqrt(variance)
        val cv = if (mean != 0.0) (stdDev / mean) * 100.0 else 0.0

        val q1 = sorted.percentile(25.0)
        val q3 = sorted.percentile(75.0)
        val iqr = q3 - q1

        // Skewness & Kurtosis (Sample adjusted)
        var sum3 = 0.0
        var sum4 = 0.0
        for (x in data) {
            val dev = x - mean
            sum3 += dev.pow(3)
            sum4 += dev.pow(4)
        }

        val skewness = if (n > 2 && stdDev > 0.0) {
            val m3 = sum3 / n
            val m2 = variance * (n - 1) / n
            (m3 / m2.pow(1.5)) * sqrt((n * (n - 1).toDouble())) / (n - 2)
        } else {
            0.0
        }

        val kurtosis = if (n > 3 && variance > 0) {
            val m4 = sum4 / n
            val m2 = variance * (n - 1) / n
            val excessKurt = m4 / m2.pow(2) - 3.0
            // Sample excess kurtosis adjustment
            ((n - 1).toDouble() / ((n - 2) * (n - 3))) * ((n + 1) * excessKurt + 6)
        } else {
            0.0
        }

        return DescriptiveResult(
            mean = mean,
            median = median,
            mode = mode,
            variance = variance,
            stdDev = stdDev,
            range = range,
            min = min,
            max = max,
            q1 = q1,
            q3 = q3,
            iqr = iqr,
            skewness = skewness,
            kurtosis = kurtosis,
            cv = cv,
            count = n
        )
    }

    private fun List<Double>.mean(): Double = sum() / size

    private fun List<Double>.median(): Double {
        val n = size
        if (n == 0) return 0.0
        return if (n % 2 == 1) {
            this[n / 2]
        } else {
            (this[n / 2 - 1] + this[n / 2]) / 2.0
        }
    }

    private fun List<Double>.mode(): List<Double> {
        if (isEmpty()) return emptyList()
        val freqs = groupBy { it }.mapValues { it.value.size }
        val maxFreq = freqs.values.maxOrNull() ?: 0
        if (maxFreq <= 1 && size > 1) return emptyList() // No clear mode
        return freqs.filter { it.value == maxFreq }.keys.toList()
    }

    private fun List<Double>.percentile(p: Double): Double {
        if (isEmpty()) return 0.0
        val idx = (p / 100.0) * (size - 1)
        val low = floor(idx).toInt()
        val high = ceil(idx).toInt()
        if (low == high) return this[low]
        val weight = idx - low
        return this[low] * (1.0 - weight) + this[high] * weight
    }

    // ==========================================
    // 2. PROBABILITY DISTRIBUTIONS & MATH FUNCTIONS
    // ==========================================

    // Cumulative Standard Normal (Z) CDF
    // Abramowitz & Stegun formula 26.2.17 (approximation error < 7.5e-8)
    fun normalCdf(x: Double): Double {
        val p = 0.2316419
        val b1 = 0.319381530
        val b2 = -0.356563782
        val b3 = 1.781477937
        val b4 = -1.821255978
        val b5 = 1.330274429

        val absX = abs(x)
        val t = 1.0 / (1.0 + p * absX)
        val poly = t * (b1 + t * (b2 + t * (b3 + t * (b4 + t * b5))))
        val cdfAbs = 1.0 - (1.0 / sqrt(2.0 * PI)) * exp(-x * x / 2.0) * poly
        return if (x >= 0.0) cdfAbs else 1.0 - cdfAbs
    }

    // Inverse Normal CDF (using Moro's algorithm for high accuracy)
    fun inverseNormalCdf(p: Double): Double {
        if (p <= 0.0 || p >= 1.0) return Double.NaN
        val x = p - 0.5
        if (abs(x) < 0.42) {
            val r = x * x
            val a0 = 2.50662823884
            val a1 = -18.61500062529
            val a2 = 41.39119773534
            val a3 = -28.44120363366
            val b1 = -8.47351082853
            val b2 = 23.08336743743
            val b3 = -21.06224101826
            val b4 = 3.13082909833
            return x * (((a3 * r + a2) * r + a1) * r + a0) / ((((b4 * r + b3) * r + b2) * r + b1) * r + 1.0)
        } else {
            var r = if (x < 0.0) p else 1.0 - p
            r = sqrt(-2.0 * ln(r))
            val c0 = 2.515517
            val c1 = 0.802853
            val c2 = 0.010328
            val d1 = 1.432788
            val d2 = 0.189269
            val d3 = 0.001308
            var z = r - (c0 + r * (c1 + r * c2)) / (1.0 + r * (d1 + r * (d2 + r * d3)))
            if (x < 0.0) z = -z
            return z
        }
    }

    // Gamma function approximation (Lanczos approximation)
    fun logGamma(x: Double): Double {
        if (x < 0.5) {
            return ln(PI / sin(PI * x)) - logGamma(1.0 - x)
        }
        val p = doubleArrayOf(
            676.5203681218851,
            -1259.1392167224028,
            771.3234287776531,
            -176.6150291621406,
            12.507343278686905,
            -0.13857109526572012,
            9.984369578019572e-6,
            1.5056327351493116e-7
        )
        val y = x - 1.0
        var s = 0.99999999999980993
        for (i in p.indices) {
            s += p[i] / (y + i + 1)
        }
        val t = y + p.size - 0.5
        return 0.5 * ln(2.0 * PI) + (y + 0.5) * ln(t) - t + ln(s)
    }

    fun gamma(x: Double): Double = exp(logGamma(x))

    // Regularized Incomplete Beta function (needed for Student's T & F)
    fun betaCdf(x: Double, a: Double, b: Double): Double {
        if (x < 0.0 || x > 1.0) return Double.NaN
        if (x == 0.0) return 0.0
        if (x == 1.0) return 1.0

        val lbeta = logGamma(a) + logGamma(b) - logGamma(a + b)
        val front = exp(a * ln(x) + b * ln(1.0 - x) - lbeta) / a

        // Continued fraction approximation
        return if (x < (a + 1.0) / (a + b + 2.0)) {
            front * betaFraction(x, a, b)
        } else {
            1.0 - exp(b * ln(1.0 - x) + a * ln(x) - lbeta) / b * betaFraction(1.0 - x, b, a)
        }
    }

    private fun betaFraction(x: Double, a: Double, b: Double): Double {
        val maxIter = 100
        val eps = 3.0e-7
        var m = 1
        var valCurrent = 1.0
        var d = 0.0
        var c = 1.0
        var h = 1.0 / (1.0 - (a + b) * x / (a + 1.0))

        var dPrev = 1.0 - (a + b) * x / (a + 1.0)
        if (abs(dPrev) < 1e-30) dPrev = 1e-30
        d = 1.0 / dPrev
        c = 1.0

        for (i in 1..maxIter) {
            val m2 = 2 * i
            // Numerator coeffs
            var aa = i * (b - i) * x / ((a + m2 - 1) * (a + m2))
            d = 1.0 + aa * d
            if (abs(d) < 1e-30) d = 1e-30
            d = 1.0 / d
            c = 1.0 + aa / c
            if (abs(c) < 1e-30) c = 1e-30
            var delta = d * c
            h *= delta

            aa = -(a + i) * (a + b + i) * x / ((a + m2) * (a + m2 + 1))
            d = 1.0 + aa * d
            if (abs(d) < 1e-30) d = 1e-30
            d = 1.0 / d
            c = 1.0 + aa / c
            if (abs(c) < 1e-30) c = 1e-30
            delta = d * c
            h *= delta

            if (abs(delta - 1.0) < eps) break
        }
        return h
    }

    // Student's T-Distribution cumulative distribution function
    fun tCdf(t: Double, df: Double): Double {
        if (df <= 0.0) return Double.NaN
        val x = df / (df + t * t)
        val pBeta = betaCdf(x, df / 2.0, 0.5)
        return if (t > 0.0) 1.0 - 0.5 * pBeta else 0.5 * pBeta
    }

    fun inverseTCdf(p: Double, df: Double): Double {
        if (p <= 0.0 || p >= 1.0 || df <= 0.0) return Double.NaN
        // Use numerical root finding (Halley method or bisection) since direct formula isn't trivial
        var low = -20.0
        var high = 20.0
        var guess = 0.0
        for (i in 0..40) {
            guess = (low + high) / 2.0
            val pGuess = tCdf(guess, df)
            if (pGuess < p) {
                low = guess
            } else {
                high = guess
            }
        }
        return guess
    }

    // Incomplete Gamma functions (regularized) needed for Chi-Square and Poisson
    fun gammaCdf(x: Double, a: Double): Double {
        if (x <= 0.0) return 0.0
        if (a <= 0.0) return Double.NaN

        val lgamma = logGamma(a)
        if (x < a + 1.0) {
            // Series expansion
            var sum = 1.0 / a
            var term = sum
            var n = 1.0
            while (abs(term) > 1e-15) {
                term = term * x / (a + n)
                sum += term
                n += 1.0
            }
            return sum * exp(-x + a * ln(x) - lgamma)
        } else {
            // Continued fraction
            var f = x + 1.0 - a
            var c = 1.0 / 1e-30
            var d = 1.0 / f
            var h = d
            var i = 1
            while (i < 100) {
                val an = -i * (i - a)
                f += 2.0
                d = an * d + f
                if (abs(d) < 1e-30) d = 1e-30
                c = f + an / c
                if (abs(c) < 1e-30) c = 1e-30
                d = 1.0 / d
                val delta = d * c
                h *= delta
                if (abs(delta - 1.0) < 1e-15) break
                i++
            }
            return 1.0 - exp(-x + a * ln(x) - lgamma) * h
        }
    }

    // Chi-Square distribution CDF
    fun chiSquareCdf(x: Double, df: Double): Double {
        if (x < 0.0 || df <= 0.0) return 0.0
        return gammaCdf(x / 2.0, df / 2.0)
    }

    fun inverseChiSquareCdf(p: Double, df: Double): Double {
        if (p <= 0.0 || p >= 1.0 || df <= 0.0) return Double.NaN
        var low = 0.0
        var high = df * 10.0 + 100.0
        var guess = 0.0
        for (i in 0..40) {
            guess = (low + high) / 2.0
            val pGuess = chiSquareCdf(guess, df)
            if (pGuess < p) {
                low = guess
            } else {
                high = guess
            }
        }
        return guess
    }

    // F-Distribution CDF
    fun fCdf(f: Double, df1: Double, df2: Double): Double {
        if (f < 0.0 || df1 <= 0.0 || df2 <= 0.0) return 0.0
        val x = (df1 * f) / (df1 * f + df2)
        return betaCdf(x, df1 / 2.0, df2 / 2.0)
    }

    fun inverseFCdf(p: Double, df1: Double, df2: Double): Double {
        if (p <= 0.0 || p >= 1.0 || df1 <= 0.0 || df2 <= 0.0) return Double.NaN
        var low = 0.0
        var high = 1000.0
        var guess = 0.0
        for (i in 0..45) {
            guess = (low + high) / 2.0
            val pGuess = fCdf(guess, df1, df2)
            if (pGuess < p) {
                low = guess
            } else {
                high = guess
            }
        }
        return guess
    }

    // Combinations (nCr) using double to handle larger values without overflow
    fun combinations(n: Int, k: Int): Double {
        if (k < 0 || k > n) return 0.0
        if (k == 0 || k == n) return 1.0
        var res = 1.0
        val limit = min(k, n - k)
        for (i in 1..limit) {
            res *= (n - limit + i).toDouble() / i.toDouble()
        }
        return res
    }

    // Permutations (nPr)
    fun permutations(n: Int, k: Int): Double {
        if (k < 0 || k > n) return 0.0
        var res = 1.0
        for (i in 0 until k) {
            res *= (n - i).toDouble()
        }
        return res
    }

    // Binomial Probability Mass Function (k successes in n trials with success rate p)
    fun binomialProbability(k: Int, n: Int, p: Double): Double {
        if (k < 0 || k > n || p < 0.0 || p > 1.0) return 0.0
        return combinations(n, k) * p.pow(k) * (1.0 - p).pow(n - k)
    }

    fun binomialCdf(k: Int, n: Int, p: Double): Double {
        var sum = 0.0
        for (i in 0..k) {
            sum += binomialProbability(i, n, p)
        }
        return sum
    }

    // Poisson Probability Mass Function
    fun poissonProbability(k: Int, lambda: Double): Double {
        if (k < 0 || lambda <= 0.0) return 0.0
        // Use logs to prevent overflow/underflow
        return exp(k * ln(lambda) - lambda - logGamma(k + 1.0))
    }

    fun poissonCdf(k: Int, lambda: Double): Double {
        var sum = 0.0
        for (i in 0..k) {
            sum += poissonProbability(i, lambda)
        }
        return sum
    }

    // ==========================================
    // 3. INFERENTIAL STATISTICS
    // ==========================================

    data class ZTestResult(
        val zStat: Double,
        val pValue: Double,
        val marginOfError: Double,
        val lowerCi: Double,
        val upperCi: Double,
         val formula: String,
        val interpretation: String
    )

    fun oneSampleZTest(
        sampleMean: Double,
        popStdDev: Double,
        sampleSize: Int,
        hypothesizedMean: Double,
        alpha: Double,
        twoTailed: Boolean
    ): ZTestResult {
        val standardError = popStdDev / sqrt(sampleSize.toDouble())
        val zStat = (sampleMean - hypothesizedMean) / standardError

        val cumulative = normalCdf(abs(zStat))
        val pValue = if (twoTailed) 2.0 * (1.0 - cumulative) else 1.0 - cumulative

        val zCritical = inverseNormalCdf(1.0 - alpha / (if (twoTailed) 2.0 else 1.0))
        val marginOfError = zCritical * standardError
        val lowerCi = sampleMean - marginOfError
        val upperCi = sampleMean + marginOfError

        val tailDesc = if (twoTailed) "two-tailed" else "one-tailed"
        val altHypothesis = if (twoTailed) "≠" else ">"
        val reject = pValue < alpha

        val interpretation = "With a $tailDesc Z-test at α = $alpha:\n" +
                "• Z-statistic = ${String.format("%.4f", zStat)}\n" +
                "• p-value = ${String.format("%.4f", pValue)}\n" +
                "• Result: ${if (reject) "REJECT the null hypothesis." else "FAIL TO REJECT the null hypothesis."}\n" +
                "• Meaning: There is ${if (reject) "sufficient" else "insufficient"} evidence to conclude that the sample mean ($sampleMean) is " +
                "${if (twoTailed) "different from" else "greater than"} the hypothesized mean ($hypothesizedMean).\n" +
                "• ${alpha * 100}% Confidence Interval: [${String.format("%.4f", lowerCi)}, ${String.format("%.4f", upperCi)}]"

        return ZTestResult(
            zStat = zStat,
            pValue = pValue,
            marginOfError = marginOfError,
            lowerCi = lowerCi,
            upperCi = upperCi,
            formula = "Z = (X̄ - μ₀) / (σ / √n)",
            interpretation = interpretation
        )
    }

    data class TTestResult(
        val tStat: Double,
        val df: Double,
        val pValue: Double,
        val lowerCi: Double,
        val upperCi: Double,
        val formula: String,
        val interpretation: String
    )

    fun oneSampleTTest(
        sampleMean: Double,
        sampleStdDev: Double,
        sampleSize: Int,
        hypothesizedMean: Double,
        alpha: Double,
        twoTailed: Boolean
    ): TTestResult {
        val df = (sampleSize - 1).toDouble()
        val standardError = sampleStdDev / sqrt(sampleSize.toDouble())
        val tStat = (sampleMean - hypothesizedMean) / standardError

        val cdf = tCdf(abs(tStat), df)
        val pValue = if (twoTailed) 2.0 * (1.0 - cdf) else 1.0 - cdf

        val tCritical = inverseTCdf(1.0 - alpha / (if (twoTailed) 2.0 else 1.0), df)
        val marginOfError = tCritical * standardError
        val lowerCi = sampleMean - marginOfError
        val upperCi = sampleMean + marginOfError

        val reject = pValue < alpha
        val interpretation = "One-Sample t-test (df = ${df.toInt()}):\n" +
                "• t-statistic = ${String.format("%.4f", tStat)}\n" +
                "• p-value = ${String.format("%.4f", pValue)}\n" +
                "• Result: ${if (reject) "REJECT H₀" else "FAIL TO REJECT H₀"} at α = $alpha.\n" +
                "• ${alpha * 100}% Confidence Interval for mean: [${String.format("%.4f", lowerCi)}, ${String.format("%.4f", upperCi)}]"

        return TTestResult(
            tStat = tStat,
            df = df,
            pValue = pValue,
            lowerCi = lowerCi,
            upperCi = upperCi,
            formula = "t = (X̄ - μ₀) / (s / √n)",
            interpretation = interpretation
        )
    }

    // Independent Two-Sample T-Test (Welch's / unequal variance)
    fun twoSampleTTest(
        mean1: Double, sd1: Double, n1: Int,
        mean2: Double, sd2: Double, n2: Int,
        alpha: Double,
        twoTailed: Boolean
    ): TTestResult {
        val var1 = sd1.pow(2)
        val var2 = sd2.pow(2)

        // Welch-Satterthwaite equation for degrees of freedom
        val se1 = var1 / n1
        val se2 = var2 / n2
        val standardError = sqrt(se1 + se2)
        val tStat = (mean1 - mean2) / standardError

        val dfNumer = (se1 + se2).pow(2)
        val dfDenom = (se1.pow(2) / (n1 - 1)) + (se2.pow(2) / (n2 - 1))
        val df = dfNumer / dfDenom

        val cdf = tCdf(abs(tStat), df)
        val pValue = if (twoTailed) 2.0 * (1.0 - cdf) else 1.0 - cdf

        val tCritical = inverseTCdf(1.0 - alpha / (if (twoTailed) 2.0 else 1.0), df)
        val marginOfError = tCritical * standardError
        val diff = mean1 - mean2
        val lowerCi = diff - marginOfError
        val upperCi = diff + marginOfError

        val reject = pValue < alpha
        val interpretation = "Independent Samples Welch's t-test (df = ${String.format("%.2f", df)}):\n" +
                "• Mean difference = ${String.format("%.4f", diff)}\n" +
                "• t-statistic = ${String.format("%.4f", tStat)}\n" +
                "• p-value = ${String.format("%.4f", pValue)}\n" +
                "• Result: ${if (reject) "REJECT H₀" else "FAIL TO REJECT H₀"}.\n" +
                "• Difference CI: [${String.format("%.4f", lowerCi)}, ${String.format("%.4f", upperCi)}]"

        return TTestResult(
            tStat = tStat,
            df = df,
            pValue = pValue,
            lowerCi = lowerCi,
            upperCi = upperCi,
            formula = "t = (X̄₁ - X̄₂) / √(s₁²/n₁ + s₂²/n₂)",
            interpretation = interpretation
        )
    }

    // Paired T-test
    fun pairedTTest(
        differences: List<Double>,
        alpha: Double,
        twoTailed: Boolean
    ): TTestResult {
        val n = differences.size
        val meanDiff = differences.mean()
        val variance = differences.map { (it - meanDiff).pow(2) }.sum() / (n - 1)
        val sdDiff = sqrt(variance)

        return oneSampleTTest(
            sampleMean = meanDiff,
            sampleStdDev = sdDiff,
            sampleSize = n,
            hypothesizedMean = 0.0,
            alpha = alpha,
            twoTailed = twoTailed
        ).copy(formula = "t = d̄ / (s_d / √n)")
    }

    // ==========================================
    // 4. REGRESSION AND CORRELATION
    // ==========================================

    data class RegressionResult(
        val r: Double, // Pearson correlation
        val rSquared: Double,
        val slope: Double,
        val intercept: Double,
        val df: Int,
        val fStat: Double,
        val pValue: Double,
        val formula: String,
        val interpretation: String
    )

    fun simpleLinearRegression(x: List<Double>, y: List<Double>): RegressionResult? {
        if (x.size != y.size || x.size < 3) return null
        val n = x.size
        val xMean = x.sum() / n
        val yMean = y.sum() / n

        var num = 0.0
        var denX = 0.0
        var denY = 0.0

        for (i in 0 until n) {
            val devX = x[i] - xMean
            val devY = y[i] - yMean
            num += devX * devY
            denX += devX * devX
            denY += devY * devY
        }

        if (denX == 0.0 || denY == 0.0) return null

        val slope = num / denX
        val intercept = yMean - slope * xMean

        val r = num / sqrt(denX * denY)
        val rSquared = r.pow(2)

        // F-statistic for regression significance
        val dfModel = 1
        val dfResidual = n - 2
        var ssTot = 0.0
        var ssRes = 0.0
        for (i in 0 until n) {
            val yPred = slope * x[i] + intercept
            ssTot += (y[i] - yMean).pow(2)
            ssRes += (y[i] - yPred).pow(2)
        }
        val ssReg = ssTot - ssRes
        val msReg = ssReg / dfModel
        val msRes = ssRes / dfResidual
        val fStat = msReg / msRes
        val pValue = 1.0 - fCdf(fStat, dfModel.toDouble(), dfResidual.toDouble())

        val formula = "Y = ${String.format("%.4f", intercept)} + ${String.format("%.4f", slope)} * X"
        val interpretation = "Regression Summary:\n" +
                "• Correlation R = ${String.format("%.4f", r)}\n" +
                "• R-Squared = ${String.format("%.4f", rSquared)} (accounts for ${String.format("%.1f", rSquared * 100)}% of variance)\n" +
                "• Model Significance: F(${dfModel}, ${dfResidual}) = ${String.format("%.3f", fStat)}, p = ${String.format("%.5f", pValue)}\n" +
                "• Equation: $formula"

        return RegressionResult(
            r = r,
            rSquared = rSquared,
            slope = slope,
            intercept = intercept,
            df = dfResidual,
            fStat = fStat,
            pValue = pValue,
            formula = formula,
            interpretation = interpretation
        )
    }

    // ==========================================
    // 5. CHI-SQUARE TESTS
    // ==========================================

    data class ChiSquareResult(
        val chiStat: Double,
        val df: Int,
        val pValue: Double,
        val interpretation: String
    )

    fun chiSquareGoodnessOfFit(
        observed: List<Double>,
        expected: List<Double>
    ): ChiSquareResult? {
        if (observed.size != expected.size || observed.isEmpty()) return null
        val df = observed.size - 1
        var chiStat = 0.0
        for (i in observed.indices) {
            if (expected[i] == 0.0) return null
            chiStat += (observed[i] - expected[i]).pow(2) / expected[i]
        }
        val pValue = 1.0 - chiSquareCdf(chiStat, df.toDouble())
        val reject = pValue < 0.05
        val interpretation = "Chi-Square Goodness-of-Fit Test (df = $df):\n" +
                "• Chi-square Statistic = ${String.format("%.4f", chiStat)}\n" +
                "• p-value = ${String.format("%.4f", pValue)}\n" +
                "• Result: ${if (reject) "REJECT H₀" else "FAIL TO REJECT H₀"} at 0.05 level.\n" +
                "• Meaning: The observed distribution is ${if (reject) "significantly different from" else "consistent with"} the expected distribution."

        return ChiSquareResult(chiStat, df, pValue, interpretation)
    }

    // Chi-Square Test of Independence (R x C table)
    fun chiSquareIndependence(
        observed: List<List<Double>> // observed[row][col]
    ): ChiSquareResult? {
        if (observed.isEmpty() || observed[0].isEmpty()) return null
        val rows = observed.size
        val cols = observed[0].size
        val df = (rows - 1) * (cols - 1)

        val rowSums = observed.map { it.sum() }
        val colSums = DoubleArray(cols) { 0.0 }
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                colSums[c] += observed[r][c]
            }
        }
        val grandTotal = rowSums.sum()
        if (grandTotal == 0.0) return null

        var chiStat = 0.0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val exp = (rowSums[r] * colSums[c]) / grandTotal
                if (exp == 0.0) return null
                chiStat += (observed[r][c] - exp).pow(2) / exp
            }
        }

        val pValue = 1.0 - chiSquareCdf(chiStat, df.toDouble())
        val reject = pValue < 0.05
        val interpretation = "Chi-Square Independence Test (df = $df):\n" +
                "• Chi-square Statistic = ${String.format("%.4f", chiStat)}\n" +
                "• p-value = ${String.format("%.4f", pValue)}\n" +
                "• Result: ${if (reject) "REJECT H₀" else "FAIL TO REJECT H₀"}.\n" +
                "• Meaning: There is ${if (reject) "a significant relationship" else "no significant relationship"} between the two categorical variables."

        return ChiSquareResult(chiStat, df, pValue, interpretation)
    }

    // ==========================================
    // 6. ONE-WAY ANOVA
    // ==========================================

    data class AnovaResult(
        val fStat: Double,
        val dfBetween: Int,
        val dfWithin: Int,
        val pValue: Double,
        val ssBetween: Double,
        val ssWithin: Double,
        val ssTotal: Double,
        val msBetween: Double,
        val msWithin: Double,
        val interpretation: String
    )

    fun oneWayAnova(groups: List<List<Double>>): AnovaResult? {
        if (groups.size < 2) return null
        val k = groups.size
        val counts = groups.map { it.size }
        if (counts.any { it == 0 }) return null

        val groupMeans = groups.map { it.mean() }
        val grandMean = groups.flatten().mean()
        val nTotal = counts.sum()

        // Sum of Squares Between
        var ssBetween = 0.0
        for (i in 0 until k) {
            ssBetween += counts[i] * (groupMeans[i] - grandMean).pow(2)
        }

        // Sum of Squares Within
        var ssWithin = 0.0
        for (i in 0 until k) {
            for (x in groups[i]) {
                ssWithin += (x - groupMeans[i]).pow(2)
            }
        }

        val ssTotal = ssBetween + ssWithin
        val dfBetween = k - 1
        val dfWithin = nTotal - k

        val msBetween = ssBetween / dfBetween
        val msWithin = ssWithin / dfWithin

        val fStat = msBetween / msWithin
        val pValue = 1.0 - fCdf(fStat, dfBetween.toDouble(), dfWithin.toDouble())

        val reject = pValue < 0.05
        val interpretation = "One-Way ANOVA (F-test):\n" +
                "• F-statistic(${dfBetween}, ${dfWithin}) = ${String.format("%.4f", fStat)}\n" +
                "• p-value = ${String.format("%.4f", pValue)}\n" +
                "• MS Between = ${String.format("%.4f", msBetween)}, MS Error = ${String.format("%.4f", msWithin)}\n" +
                "• Result: ${if (reject) "REJECT H₀" else "FAIL TO REJECT H₀"} at α = 0.05.\n" +
                "• Meaning: The means of the groups are ${if (reject) "significantly different" else "not significantly different"}."

        return AnovaResult(
            fStat = fStat,
            dfBetween = dfBetween,
            dfWithin = dfWithin,
            pValue = pValue,
            ssBetween = ssBetween,
            ssWithin = ssWithin,
            ssTotal = ssTotal,
            msBetween = msBetween,
            msWithin = msWithin,
            interpretation = interpretation
        )
    }
}
