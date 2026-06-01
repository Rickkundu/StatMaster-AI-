package com.example.data.quiz

object QuizQuestionBank {
    val questions = listOf(
        // DESCRIPTIVE STATS QUESTIONS (12 questions)
        QuizQuestion(
            "q1", "A", "Descriptive", "Basic",
            "Which formula correctly calculates sample variance?",
            listOf("s² = Σ(xᵢ-x̄)² / n", "s² = Σ(xᵢ-x̄)² / (n - 1)", "s = √[Σ(xᵢ-x̄)² / n]", "s² = Σ|xᵢ-x̄| / (n - 1)"),
            1, "Sample variance uses Bessel's correction (n-1 in denominator) to ensure it serves as an unbiased estimator for population variance σ²."
        ),
        QuizQuestion(
            "q2", "B", "Descriptive", "Intermediate",
            "What is the Coefficient of Variation (CV) used for?",
            listOf("Comparing standard deviations of datasets with different units or scales", "Measuring the absolute spread of a population", "Calculating the standard error of a sample mean", "Determining the correlation of group averages"),
            0, "The CV standardizes dispersion by dividing standard deviation by the mean, producing a unitless percentage that allows direct comparison of variability across variables measured in different units."
        ),
        QuizQuestion(
            "q3", "B", "Descriptive", "Basic",
            "When n is odd, how is the median of a sorted dataset of size n determined?",
            listOf("The mean of the two middle values", "The value at index (n + 1)/2", "The value at index n / 2", "The value at index (n - 1)/2"),
            1, "For an odd number of sorted elements, the median is exactly the single middle element, located at index position (n + 1) / 2."
        ),
        QuizQuestion(
            "q4", "B", "Descriptive", "Basic",
            "A skewness value of exactly 0 indicates that the distribution is:",
            listOf("Positively skewed", "Negatively skewed", "Symmetric", "Highly peaked"),
            2, "A skewness coefficient of 0 indicates that the distribution's left and right tails are perfectly balanced, i.e., it is symmetric."
        ),
        QuizQuestion(
            "q5", "A", "Descriptive", "Intermediate",
            "What is the standard formula for the Standard Error of the Mean (SE)?",
            listOf("SE = s / √n", "SE = s / n", "SE = s² / √n", "SE = σ / n²"),
            0, "The Standard Error of the Mean represents the standard deviation of its sampling distribution, calculated as sample standard deviation (s) divided by the square root of sample size (n)."
        ),
        QuizQuestion(
            "q6", "B", "Descriptive", "Basic",
            "How is the Interquartile Range (IQR) defined?",
            listOf("IQR = Q2 - Q1", "IQR = Q3 - Q1", "IQR = Max - Min", "IQR = Q3 - Q2"),
            1, "The IQR is the difference between the third quartile (75th percentile) and the first quartile (25th percentile), covering the middle 50% of the observations."
        ),
        QuizQuestion(
            "q7", "A", "Descriptive", "Basic",
            "What is the formula representing the Z-score transformation?",
            listOf("z = (x - μ) / σ", "z = (x - σ) / μ", "z = σ / (x - μ)", "z = (x - μ) * σ"),
            0, "The Z-score standardizes any raw score by subtracting the mean and dividing by the standard deviation, measuring distances in units of standard deviations."
        ),
        QuizQuestion(
            "q8", "C", "Descriptive", "Intermediate",
            "By Chebyshev's Inequality, what minimum proportion of data must lie within k = 2 standard deviations of the mean for any distribution?",
            listOf("At least 50%", "At least 68%", "At least 75%", "At least 95%"),
            2, "Chebyshev's inequality guarantees that at least (1 - 1/k²) of the data lies within k standard deviations. For k = 2, this is 1 - 1/4 = 75%."
        ),
        QuizQuestion(
            "q9", "A", "Descriptive", "Intermediate",
            "What is the mathematical formulation of the geometric mean (G) of n positive values?",
            listOf("G = (x1 + x2 + ... + xn) / n", "G = (x1 * x2 * ... * xn) ^ (1/n)", "G = n / Σ(1/xi)", "G = √(Σxi² / n)"),
            1, "The geometric mean represents the nth root of the product of n elements, ideal for compounding growth rates."
        ),
        QuizQuestion(
            "q10", "B", "Descriptive", "Advanced",
            "A leptokurtic distribution (excess kurtosis > 0) is characterized by:",
            listOf("A flat top and thin tails", "A normal-height top and normal tails", "A sharp peak and thick, heavy tails", "Double peaks"),
            2, "Leptokurtic distributions have heavier tails and a sharper, more focused peak than normal distributions (excess kurtosis of 0)."
        ),
        QuizQuestion(
            "q11", "B", "Descriptive", "Basic",
            "Which of the following measures of central tendency is highly resistant to extreme outliers?",
            listOf("Arithmetic Mean", "Median", "Weighted Mean", "Geometric Mean"),
            1, "The median uses rank position rather than raw metric values, meaning a single extreme outlier has virtually no impact on its final coordinate."
        ),
        QuizQuestion(
            "q12", "E", "Descriptive", "Intermediate",
            "The population variance denominator is N, while the sample variance denominator is n-1. True or False?",
            listOf("True", "False"),
            0, "True. Dividing by n-1 (Bessel's correction) adjusts for the bias in using the sample mean instead of the true population mean."
        ),

        // PROBABILITY QUESTIONS (12 questions)
        QuizQuestion(
            "q13", "A", "Probability", "Intermediate",
            "What is the correct formula for the conditional probability P(A|B)?",
            listOf("P(A|B) = P(A) * P(B)", "P(A|B) = P(A ∩ B) / P(B)", "P(A|B) = P(A ∪ B) / P(B)", "P(A|B) = P(B|A)P(B) / P(A)"),
            1, "P(A|B) is the probability of event A occurring given that event B has occurred, calculated as joint probability P(A ∩ B) divided by conditional anchor P(B)."
        ),
        QuizQuestion(
            "q14", "B", "Probability", "Basic",
            "If events A and B are mutually exclusive, what is their joint probability P(A ∩ B)?",
            listOf("P(A) * P(B)", "P(A) + P(B)", "0", "1"),
            2, "Mutually exclusive events cannot occur simultaneously, meaning their joint intersection probability P(A ∩ B) is exactly 0."
        ),
        QuizQuestion(
            "q15", "C", "Probability", "Intermediate",
            "Under what formula are prior beliefs formally combined with new empirical observations to compute updated posteriors?",
            listOf("Chebyshev's Theorem", "Law of Large Numbers", "Bayes' Theorem", "Poisson Formula"),
            2, "Bayes' Theorem updates the probability of a hypothesis (prior) as new evidence is incorporated, yielding the posterior probability."
        ),
        QuizQuestion(
            "q16", "B", "Probability", "Intermediate",
            "Which of the following is NOT a core requirement of a Binomial distribution?",
            listOf("Each trial has exactly two possible outcomes", "The trials are dependent on each other", "The success probability p is constant", "There is a fixed number of trials n"),
            1, "Binomial trials must be fully independent. If they depend on preceding outcomes, the binomial distribution is violated."
        ),
        QuizQuestion(
            "q17", "E", "Probability", "Intermediate",
            "The Poisson distribution has the unique characteristic that its mean is always equal to its variance. True or False?",
            listOf("True", "False"),
            0, "True. For a Poisson distribution with rate parameter λ, both the expected value (mean) and variance are mathematically equal to λ."
        ),
        QuizQuestion(
            "q18", "B", "Probability", "Basic",
            "To apply the Central Limit Theorem safely to non-normal populations, what minimum sample size n is typically required?",
            listOf("n ≥ 5", "n ≥ 10", "n ≥ 30", "n ≥ 100"),
            2, "An empirical sample size of at least n = 30 is generally recognized as sufficient for the sampling distribution of the mean to approximate a normal curve."
        ),
        QuizQuestion(
            "q19", "A", "Probability", "Intermediate",
            "If events A and B are independent, how is the joint probability of their union P(A ∪ B) calculated?",
            listOf("P(A) + P(B)", "P(A) + P(B) - P(A)*P(B)", "P(A) * P(B)", "P(A) + P(B) - P(A|B)"),
            1, "For independent events, P(A ∩ B) = P(A) * P(B). Thus, the general addition rule P(A) + P(B) - P(A ∩ B) becomes P(A) + P(B) - P(A)*P(B)."
        ),
        QuizQuestion(
            "q20", "A", "Probability", "Advanced",
            "Which of the following represents the variance of a random variable X in terms of its moments?",
            listOf("Var(X) = E(X) - [E(X)]²", "Var(X) = E(X²) - [E(X)]²", "Var(X) = E(X²) - E(X)", "Var(X) = [E(X²)]² - E(X)"),
            1, "Variance is defined as the second central moment, mathematically matching the expected value of the square minus the square of the expected value: E(X²) - [E(X)]²."
        ),
        QuizQuestion(
            "q21", "B", "Probability", "Intermediate",
            "What is the principal difference between a permutation and a combination?",
            listOf("Permutations require continuous variables", "Order matters in permutations, but not in combinations", "Combinations are always larger than permutations", "Combinations apply to events, permutations to sets"),
            1, "Permutations calculate the number of ways to arrange objects where order matters. Combinations select subsets where order does not matter."
        ),
        QuizQuestion(
            "q22", "E", "Probability", "Basic",
            "The normal distribution curve is perfectly symmetric around its mean. True or False?",
            listOf("True", "False"),
            0, "True. A normal distribution is bell-shaped and symmetric, meaning the mean, median, and mode are all perfectly aligned at the center."
        ),
        QuizQuestion(
            "q23", "B", "Probability", "Basic",
            "What are the mean and variance of the standard normal distribution?",
            listOf("Mean = 1, Variance = 0", "Mean = 0, Variance = 1", "Mean = 1, Variance = 1", "Mean = 0, Variance = σ²"),
            1, "The standard normal distribution (Z) is normalized to have a mean of exactly 0 and a standard deviation (and variance) of exactly 1."
        ),
        QuizQuestion(
            "q24", "B", "Probability", "Advanced",
            "Which probability distribution is characterized by a complete memoryless property for continuous intervals?",
            listOf("Normal Distribution", "Binomial Distribution", "Poisson Distribution", "Exponential Distribution"),
            3, "The exponential distribution is memoryless: the probability of an event occurring in the next interval depends only on the length of the interval, not on how much time has already passed."
        ),

        // HYPOTHESIS TESTING QUESTIONS (15 questions)
        QuizQuestion(
            "q25", "B", "Hypothesis", "Intermediate",
            "What is the formal definition of a Type I error in statistical inference?",
            listOf("Rejecting the null hypothesis when it is actually true", "Failing to reject the null hypothesis when it is actually false", "Setting alpha to be larger than 0.05", "Selecting a sample size that is too small"),
            0, "A Type I error (false positive) occurs when a researcher rejects a true null hypothesis, with the probability bounded by the significance level alpha (α)."
        ),
        QuizQuestion(
            "q26", "B", "Hypothesis", "Intermediate",
            "What does a Type II error (β) represent?",
            listOf("Rejecting a true null hypothesis", "Failing to reject a false null hypothesis", "Calculating an incorrect degrees of freedom", "Assuming equal variances when they differ"),
            1, "A Type II error (false negative) occurs when a researcher fails to reject a false null hypothesis, missing a real effect."
        ),
        QuizQuestion(
            "q27", "B", "Hypothesis", "Basic",
            "Which of the following is the correct definition of a p-value?",
            listOf("The probability that the null hypothesis is true", "The probability of obtaining sample results as extreme as observed, assuming the null hypothesis is true", "The probability that the alternative hypothesis is true", "The significance level chosen by the researcher"),
            1, "A p-value measures the compatibility of data with the null hypothesis. It is the probability of observing results at least as extreme as yours, assuming H₀ is true."
        ),
        QuizQuestion(
            "q28", "C", "Hypothesis", "Intermediate",
            "When should a t-test be used instead of a z-test for comparing a sample mean to a population mean?",
            listOf("When the population standard deviation is unknown", "When the sample size is larger than 100", "When the data scale is entirely binary", "When the population variance is known"),
            0, "A t-test is used when the population standard deviation σ is unknown and must be estimated using the sample standard deviation s."
        ),
        QuizQuestion(
            "q29", "B", "Hypothesis", "Basic",
            "Compared to a two-tailed test, a one-tailed test of the same alpha level:",
            listOf("Has critical values on both tails", "Concentrates all alpha risk on a single direction", "Bypasses assumptions of normality", "Doubles the p-value requirement"),
            1, "A one-tailed test places the entire critical region on one end of the distribution, which increases power in that direction but cannot detect deviations in the opposite direction."
        ),
        QuizQuestion(
            "q30", "B", "Hypothesis", "Intermediate",
            "Which statistical assumption is evaluated by tests of homogeneity of variance, such as Levene's test?",
            listOf("Normal distribution of the residuals", "Independence of sample observations", "Equal variances across compared groups", "Multicollinearity between predictors"),
            2, "Homogeneity of variance (homoscedasticity) means that different groups have approximately equal variances, a core assumption of standard t-tests and ANOVA."
        ),
        QuizQuestion(
            "q31", "C", "Hypothesis", "Intermediate",
            "What is the principal purpose of a Chi-Square goodness-of-fit test?",
            listOf("Comparing means of two matched groups", "Testing whether observed categorical frequencies align with expected probabilities", "Modeling continuous linear associations", "Evaluating the significance of slopes"),
            1, "The Chi-Square goodness-of-fit test evaluates whether the observed distribution of categorical data matches an expected theoretical distribution."
        ),
        QuizQuestion(
            "q32", "C", "Hypothesis", "Basic",
            "Under what design scenario is a Paired T-test preferred over an Independent Two-Sample T-test?",
            listOf("When comparing two completely distinct groups of volunteers", "When comparing index measures on the same subjects before and after treatment", "When the outcome variables are categorical scale metrics", "When comparing the averages of three separate populations"),
            1, "A paired (or dependent) t-test evaluates matched observations, such as pre-and-post-treatment measurements on the same people."
        ),
        QuizQuestion(
            "q33", "B", "Hypothesis", "Intermediate",
            "What does Cohen's d quantify?",
            listOf("The probability of a Type I error", "The physical magnitude of a difference in units of standard deviations", "The ratio of between-group to within-group variance", "The degree of skewness in log-normal samples"),
            1, "Cohen's d is an effect size metric that measures the distance between two means in terms of pooled standard deviations, providing context beyond statistical significance alone."
        ),
        QuizQuestion(
            "q34", "A", "Hypothesis", "Intermediate",
            "What is the correct mathematical representation for the statistical power of a hypothesis test?",
            listOf("Power = α", "Power = 1 - β", "Power = 1 - α", "Power = β - α"),
            1, "Statistical power is the probability of correctly rejecting a false null hypothesis, calculated as 1 minus the Type II error probability (β)."
        ),
        QuizQuestion(
            "q35", "B", "Hypothesis", "Basic",
            "Under standard decision rules with alpha set to 0.05, we reject the null hypothesis when the p-value is:",
            listOf("Equal to or greater than 0.05", "Less than 0.05", "Exactly 1.0", "Greater than 0.10"),
            1, "We reject the null hypothesis if the p-value is less than the significance level α (typically 0.05), indicating the observed effect is unlikely to be due to chance."
        ),
        QuizQuestion(
            "q36", "A", "Hypothesis", "Basic",
            "What are the degrees of freedom for a standard One-Sample T-test with sample size n?",
            listOf("n - 1", "n - 2", "n", "2n - 2"),
            0, "In a one-sample t-test, we lose exactly one degree of freedom because the sample mean is used to estimate the population mean, leaving df = n - 1."
        ),
        QuizQuestion(
            "q37", "E", "Hypothesis", "Basic",
            "The F-statistic in an ANOVA can occasionally be negative if group variances are extremely small. True or False?",
            listOf("True", "False"),
            1, "False. The F-statistic is a ratio of variances (MS_Between / MS_Within). Since variances are sums of squared values, they are always positive, meaning F must be positive."
        ),
        QuizQuestion(
            "q38", "C", "Hypothesis", "Intermediate",
            "When should the Welch t-test be used instead of the Student's pooled t-test?",
            listOf("When compared sample groups have unequal variances and/or sizes", "When sample variables are purely nominal categories", "When datasets exceed 100,000 rows", "When evaluating more than three group averages"),
            0, "Welch's t-test adapts the calculation of degrees of freedom and standard error to compare two means without assuming equal variances."
        ),
        QuizQuestion(
            "q39", "B", "Hypothesis", "Basic",
            "Choosing an alpha level of 0.05 means that:",
            listOf("There is a 5% chance of failing to reject a false null", "There is a 5% risk of rejecting the null when it is true", "The alternative hypothesis is guaranteed to be 95% correct", "The calculated test statistics will exceed 5.0"),
            1, "Alpha is the probability of a Type I error (rejecting a true null hypothesis). An alpha of 0.05 means setting a 5% risk threshold."
        ),

        // REGRESSION QUESTIONS (12 questions)
        QuizQuestion(
            "q40", "B", "Regression", "Basic",
            "How is the coefficient of determination (R²) interpreted in a regression model?",
            listOf("The slope of the line of best fit", "The proportion of the variance in the dependent variable explained by the predictors", "The probability that the regression coefficients are zero", "The standard deviation of model residuals"),
            1, "R² measures the proportion of total variation in the outcome variable that is explained by the regression model (varying from 0 to 1)."
        ),
        QuizQuestion(
            "q41", "A", "Regression", "Intermediate",
            "What is the standard OLS formula for the slope parameter β₁ in simple linear regression?",
            listOf("β₁ = Cov(X,Y) / Var(X)", "β₁ = Var(X) / Cov(X,Y)", "β₁ = cov(X,Y) * Var(X)", "β₁ = r²"),
            0, "The OLS slope is calculated as the covariance of X and Y divided by the variance of X, reflecting the unit change in Y per unit change in X."
        ),
        QuizQuestion(
            "q42", "B", "Regression", "Basic",
            "What optimization objective is minimized by Ordinary Least Squares (OLS) regression?",
            listOf("The sum of absolute residual errors", "The sum of squared residual errors", "The product of prediction errors", "The maximum distance between points"),
            1, "OLS regression fits a line that minimizes the sum of squared residuals (differences between observed and predicted values)."
        ),
        QuizQuestion(
            "q43", "B", "Regression", "Basic",
            "In regression analysis, what is a residual?",
            listOf("The estimated slope", "The difference between an observed value and its predicted value", "The variance inflation factor", "A point deleted due to outlier status"),
            1, "A residual is the vertical distance from an observed data point to the regression line: e_i = y_i - ŷ_i."
        ),
        QuizQuestion(
            "q44", "B", "Regression", "Intermediate",
            "A Variance Inflation Factor (VIF) exceeding which threshold is generally considered evidence of problematic multicollinearity?",
            listOf("VIF > 1", "VIF > 2", "VIF > 10", "VIF > 0.05"),
            2, "A VIF of 1 indicates no correlation. A VIF greater than 5 or 10 suggests severe multicollinearity that can destabilize regression estimates."
        ),
        QuizQuestion(
            "q45", "C", "Regression", "Intermediate",
            "What diagnostic test is used to evaluate the assumption of independent residuals in regression?",
            listOf("Levene's Test", "Durbin-Watson Test", "F-test", "Shapiro-Wilk Test"),
            1, "The Durbin-Watson statistic tests for autocorrelation in the residuals from a regression analysis (values close to 2 indicate no autocorrelation)."
        ),
        QuizQuestion(
            "q46", "B", "Regression", "Intermediate",
            "What is the main benefit of Adjusted R² over standard R² in multiple regression?",
            listOf("Adjusted R² is always larger than R²", "Adjusted R² penalizes the score for adding predictors that do not improve the model fit", "Adjusted R² accounts for heteroscedasticity", "Adjusted R² handles non-normal residuals"),
            1, "Standard R² always increases when variables are added. Adjusted R² adjusts for the number of predictors, increasing only if new variables improve the model's predictive power."
        ),
        QuizQuestion(
            "q47", "B", "Regression", "Advanced",
            "What is the main difference between Ridge and LASSO regularization in linear models?",
            listOf("Ridge can shrink coefficients to exactly zero, but LASSO cannot", "LASSO can shrink coefficients to exactly zero, performing feature selection, while Ridge cannot", "Ridge uses L1 regularization, LASSO uses L2", "LASSO is only for small samples"),
            1, "LASSO uses L1 penalty (absolute weights), which can force coefficients to exactly 0 to perform feature selection. Ridge uses L2 penalty (squared weights), which shrinks coefficients but keeps them non-zero."
        ),
        QuizQuestion(
            "q48", "B", "Regression", "Basic",
            "What is the output range of predictions generated by a logistic regression model?",
            listOf("[-Inf, +Inf]", "[0, +Inf]", "[-1, 1]", "[0, 1]"),
            3, "Logistic regression models categorical probabilities using a sigmoid link function, which maps inputs to predicted probabilities between 0 and 1."
        ),
        QuizQuestion(
            "q49", "B", "Regression", "Basic",
            "In the linear equation y = β₀ + β₁x, what does β₀ represent?",
            listOf("The slope of the line", "The intercept, indicating the value of y when x is 0", "The correlation coefficient", "The error variance"),
            1, "The intercept β₀ is the point where the regression line crosses the y-axis, representing the predicted value of y when x = 0."
        ),
        QuizQuestion(
            "q50", "B", "Regression", "Intermediate",
            "What does the term 'heteroscedasticity' mean in regression analysis?",
            listOf("Residuals are not normally distributed", "The variance of residuals is constant across all levels of the predictors", "The variance of residuals is non-constant across levels of the predictors", "Predictors are highly correlated with each other"),
            2, "Heteroscedasticity occurs when the spread of residuals changes across the range of predictor values, violating the assumption of constant variance."
        ),
        QuizQuestion(
            "q51", "B", "Regression", "Advanced",
            "What defines an 'influential point' in regression diagnostics?",
            listOf("A point with a large residual", "A point that significantly shifts the regression line when removed", "A point with low leverage", "Any extreme outlier"),
            1, "An influential point is an outlier with high leverage that substantially alters the slope or intercept of the regression line."
        ),

        // CORRELATION QUESTIONS (8 questions)
        QuizQuestion(
            "q52", "B", "Correlation", "Basic",
            "What is the valid numerical range of the Pearson correlation coefficient (r)?",
            listOf("[0, 1]", "[-1, 1]", "[-Inf, +Inf]", "[-1, 0]"),
            1, "Correlation coefficients vary from -1 (perfect negative linear relationship) to +1 (perfect positive linear relationship), with 0 indicating no linear relationship."
        ),
        QuizQuestion(
            "q53", "C", "Correlation", "Intermediate",
            "Under what condition is Spearman rank correlation preferred over Pearson correlation?",
            listOf("When variables are continuous and normal", "When the relationship is non-linear but monotonic, or when data is ordinal", "When sample size is extremely small", "When the independent variable is binary"),
            1, "Spearman correlation uses ranks rather than raw values, making it robust to outliers and ideal for non-linear monotonic relationships or ordinal data."
        ),
        QuizQuestion(
            "q54", "E", "Correlation", "Basic",
            "A correlation of exactly r = 0 guarantees that there is absolutely no relationship of any kind between two variables. True or False?",
            listOf("True", "False"),
            1, "False. A Pearson r of 0 indicates there is no linear relationship, but the variables can still have a strong non-linear relationship (e.g., quadratic or sinusoidal)."
        ),
        QuizQuestion(
            "q55", "B", "Correlation", "Basic",
            "The statement 'correlation does not imply causation' is a warning that:",
            listOf("Statistical associations cannot occur by chance", "Two correlated variables may be influenced by a third, confounding variable (spurious correlation)", "Calculations are always prone to errors", "Causation can never be proved in science"),
            1, "A correlation can be observed between two variables without one causing the other, often due to a shared association with a confounding variable."
        ),
        QuizQuestion(
            "q56", "B", "Correlation", "Intermediate",
            "If the correlation between height and weight is r = 0.50, what percent of the variance in weight is explained by height?",
            listOf("5%", "25%", "50%", "75%"),
            1, "The proportion of variance explained is r² (coefficient of determination). For r = 0.50, r² = 0.25 (or 25%)."
        ),
        QuizQuestion(
            "q57", "B", "Correlation", "Basic",
            "Which of the following is a classic example of a negative correlation?",
            listOf("Studying hours and exam scores", "Car speed and travel time to cover a fixed distance", "Height and shoe size", "Income and educational attainment"),
            1, "As car speed increases, travel time decreases. This inverse relationship is a negative correlation."
        ),
        QuizQuestion(
            "q58", "C", "Correlation", "Advanced",
            "Point-Biserial correlation is a specialized case of Pearson's correlation designed for:",
            listOf("Two ordinal variables", "One continuous and one binary variable", "Two binary variables", "Non-linear time series profiles"),
            1, "Point-Biserial correlation measures the linear relationship between a continuous variable and a binary variable."
        ),
        QuizQuestion(
            "q59", "C", "Correlation", "Advanced",
            "Compared to Spearman's rs, Kendall's Tau is often preferred because of:",
            listOf("Simpler computations", "Better handling of small datasets with many tied ranks", "Applicability to three dimensions", "No dependence on rankings"),
            1, "Kendall's Tau has better statistical properties for small samples with ties, representing the probability of concordant concordances directly."
        ),

        // NONPARAMETRIC QUESTIONS (8 questions)
        QuizQuestion(
            "q60", "C", "Nonparametric", "Basic",
            "Which nonparametric test serves as an alternative to the independent two-sample t-test?",
            listOf("Wilcoxon Signed-Rank Test", "Mann-Whitney U Test", "Kruskal-Wallis Test", "Friedman Test"),
            1, "The Mann-Whitney U test (or Wilcoxon rank-sum test) is a nonparametric test used to compare differences between two independent groups without assuming normally distributed data."
        ),
        QuizQuestion(
            "q61", "C", "Nonparametric", "Basic",
            "Which nonparametric test serves as an alternative to the One-Way ANOVA for comparing three or more groups?",
            listOf("Mann-Whitney U Test", "Kruskal-Wallis Test", "Wilcoxon Signed-Rank Test", "Friedman Test"),
            1, "The Kruskal-Wallis test is the nonparametric equivalent to a one-way ANOVA, used when comparing more than two independent groups where normality assumptions are violated."
        ),
        QuizQuestion(
            "q62", "B", "Nonparametric", "Basic",
            "When should nonparametric tests be utilized instead of parametric alternatives?",
            listOf("When sample sizes are extremely large", "When data strongly violates normality assumptions, has ordinal scale, or contains heavy outliers", "When compared variances are perfectly equal", "When compiling fast OLS estimations"),
            1, "Nonparametric tests relax assumptions about the distribution shape, making them appropriate for skewed, ordinal, or small datasets."
        ),
        QuizQuestion(
            "q63", "C", "Nonparametric", "Basic",
            "Which statistical test is designed to verify the assumption of normality for a sample distribution?",
            listOf("Levene's Test", "Durbin-Watson Test", "Shapiro-Wilk Test", "Runs Test"),
            2, "The Shapiro-Wilk test evaluates whether a sample distribution deviates significantly from a normal distribution."
        ),
        QuizQuestion(
            "q64", "C", "Nonparametric", "Basic",
            "The Mann-Whitney U test evaluates differences between:",
            listOf("Two related or matched groups", "Two independent groups", "Three or more independent groups", "A single sample against a point goal"),
            1, "The Mann-Whitney U test compares two independent groups."
        ),
        QuizQuestion(
            "q65", "C", "Nonparametric", "Basic",
            "The Wilcoxon signed-rank test is the nonparametric alternative to which parametric test?",
            listOf("Independent two-sample t-test", "Paired-Samples t-test", "One-Way ANOVA", "Pearson correlation"),
            1, "The Wilcoxon signed-rank test evaluates differences within matched pairs (or pre-and-post measurements on same subjects)."
        ),
        QuizQuestion(
            "q66", "C", "Nonparametric", "Intermediate",
            "Which of the following nonparametric tests is used to analyze repeated-measures designs with three or more conditions?",
            listOf("Kruskal-Wallis Test", "Friedman Test", "Mann-Whitney U Test", "Sign Test"),
            1, "The Friedman test compares three or more related groups (repeated measures) when assumptions of sphericity or normality are violated."
        ),
        QuizQuestion(
            "q67", "C", "Nonparametric", "Intermediate",
            "What is a main advantage of the Anderson-Darling (AD) normality test compared to the Kolmogorov-Smirnov (KS) test?",
            listOf("The AD test is faster to compute", "The AD test places more weight on the tails of the distribution", "The AD test does not require ranked inputs", "The AD test is only for discrete data"),
            1, "The Anderson-Darling test is a more sensitive goodness-of-fit test that applies different weights across the distribution, prioritizing tail deviations."
        ),

        // ML QUESTIONS (15 questions)
        QuizQuestion(
            "q68", "C", "ML", "Basic",
            "Which of the following is a classic solution to address overfitting in a machine learning model?",
            listOf("Increasing the size of neural network weights", "Applying regularization (L1/L2) or increasing training data size", "Dropping validation fold sets", "Setting the learning rate to exceed 10.0"),
            1, "Overfitting (high variance) can be mitigated by regularization, dropout, pruning trees, or simply acquiring more training examples to improve generalization."
        ),
        QuizQuestion(
            "q69", "B", "ML", "Intermediate",
            "The Bias-Variance tradeoff states that:",
            listOf("As bias decreases, variance decreases", "Supervised models must balance simple descriptive fit (bias) with responsiveness to sample noise (variance)", "Highly complex models have high bias and low variance", "Bayesian frameworks ignore model errors"),
            1, "Simple models have high bias (underfitting) and low variance. Highly complex models have low bias but high variance (overfitting). Balancing them minimizes total model error."
        ),
        QuizQuestion(
            "q70", "B", "ML", "Basic",
            "What is the main purpose of K-Fold Cross-Validation?",
            listOf("Fitting multiple OLS lines", "Evaluating model generalization performance and reducing evaluation bias", "Avoiding L1/L2 weight penalties", "Speeding up training epoch batches"),
            1, "Cross-validation splits the data into multiple train-test folds, ensuring every sample points are validated and providing a more reliable estimate of how the model performs on unseen data."
        ),
        QuizQuestion(
            "q71", "B", "ML", "Intermediate",
            "The trade-off between Precision and Recall means that:",
            listOf("Improving precision always improves recall", "Setting search boundaries to capture more positives increases false negatives", "Lowering thresholds to capture more true positives (increasing Recall) typically increases false positives (decreasing Precision)", "Precision is only for binary systems"),
            2, "Lowering classification thresholds increases true positives (Recall) but also captures more false positives, reducing Precision. These metrics must be balanced depending on context."
        ),
        QuizQuestion(
            "q72", "D", "ML", "Intermediate",
            "If a model has Precision = 1.0 (No False Positives) and Recall = 1.0 (No False Negatives), what is its computed F1-Score?",
            listOf("0.0", "0.50", "1.00", "2.00"),
            2, "F1-Score is 2 * (Precision * Recall) / (Precision + Recall). For P = 1 and R = 1, F1 is 2 * 1 / 2 = 1.0."
        ),
        QuizQuestion(
            "q73", "B", "ML", "Intermediate",
            "When plotting a Receiver Operating Characteristic (ROC) curve, what metrics are mapped to the X and Y axes?",
            listOf("X: False Positive Rate (1-Selectivity), Y: True Positive Rate (Recall/Sensitivity)", "X: True Positive Rate, Y: Precision", "X: False Negative Rate, Y: True Negative Rate", "X: Error, Y: Epochs"),
            0, "The ROC curve is created by plotting the True Positive Rate (Sensitivity) on the Y axis against the False Positive Rate (1 - Specificity) on the X axis across a range of threshold values."
        ),
        QuizQuestion(
            "q74", "B", "ML", "Basic",
            "A high Area Under the ROC Curve (AUC close to 1.0) indicates that the classification model has:",
            listOf("High overfitting rate", "Excellent capability to separate positive and negative classes", "Low structural bias in clustering", "A linear OLS slope"),
            1, "An AUC close to 1.0 means the model is highly capable of distinguishing between positive and negative classes."
        ),
        QuizQuestion(
            "q75", "B", "ML", "Basic",
            "What sequence of events typically happens during gradient descent if the learning rate (η) is configured too large?",
            listOf("The updates will stall completely", "The optimization loss will oscillate violently and might diverge, failing to converge", "The weights will shrink to exactly zero", "The validation fold steps will skip"),
            1, "If the learning rate is too high, the updates may overshoot target minimums, leading to oscillatory divergence."
        ),
        QuizQuestion(
            "q76", "B", "ML", "Advanced",
            "Compared to sigmoid activation, the Rectified Linear Unit (ReLU) has the computational benefit of:",
            listOf("Compressing values between -1 and 1", "Bypassing heavy exponentials and mitigating the vanishing gradient of deep layers", "Enforcing L1 weight decay", "No structural breaks"),
            1, "ReLU is f(x) = max(0, x). It has a constant gradient of 1 for positive values, avoiding exponential saturation and the vanishing gradient problem encountered with sigmoid or tanh activations."
        ),
        QuizQuestion(
            "q77", "B", "ML", "Basic",
            "What is the main function of 'Dropout' in training deep neural networks?",
            listOf("Ignoring redundant features during data loading", "Deactivating random units during training epochs to force robust generalized weights", "Converting real numbers to categorical variables", "Solving neural matrix solutions directly"),
            1, "Dropout randomly breaks connections during training, preventing nodes from co-adapting and forcing the network to learn redundant representations."
        ),
        QuizQuestion(
            "q78", "B", "ML", "Intermediate",
            "What is a main benefit of Batch Normalization?",
            listOf("Optimizing L1 weight regularizers", "Stabilizing training speeds, smoothing optimization landscapes, and reducing internal covariate shift", "Excluding outliers", "Normalizing weights to match Poisson distributions"),
            1, "Batch normalization normalizes layer activations across batches, reducing coordinate shifts and smoothing the optimization landscape."
        ),
        QuizQuestion(
            "q79", "B", "ML", "Basic",
            "What is the main conceptual structural shift from a single Decision Tree to a Random Forest?",
            listOf("Fitting a generalized OLS regression line", "Combining predictions from an ensemble of diverse decision trees fitted on bootstrap replicates (bagging)", "Enforcing continuous normality constraints", "Applying L2 regularization directly on leaves"),
            1, "A Random Forest is an ensemble of decision trees trained on random bootstrap samples (bagging), combining their votes to reduce predictive variance."
        ),
        QuizQuestion(
            "q80", "B", "ML", "Advanced",
            "Compared to Random Forest, modern Gradient Boosting models such as XGBoost operate by:",
            listOf("Averaging separate large bootstrap trees", "Training weak estimators sequentially, correcting residual errors left by preceding trees", "Normalizing latent vectors", "Strictly using logistic regression links"),
            1, "Boosting algorithms grow trees sequentially, focusing on correcting the residual errors made by existing trees."
        ),
        QuizQuestion(
            "q81", "B", "ML", "Advanced",
            "In Support Vector Machines (SVM), what is the purpose of the 'kernel trick'?",
            listOf("Normalizing row variances", "Mapping inputs to a higher-dimensional space implicitly to resolve non-linear datasets", "Converting classification tasks to regression", "Applying lasso penalty directly to model intercepts"),
            1, "The kernel trick computes inner products of data mapped to higher-dimensional spaces, allowing SVMs to learn non-linear boundaries without explicitly computing coordinates in those spaces."
        ),
        QuizQuestion(
            "q82", "E", "ML", "Basic",
            "The K-Means clustering algorithm is an unsupervised model which requires researchers to define the number of clusters (k) beforehand. True or False?",
            listOf("True", "False"),
            0, "True. K-Means group samples around k centroid nodes, meaning k must be determined before starting the optimization process."
        ),

        // ADVANCED STATISTICAL & COMPREHENSION QUESTIONS (10 questions)
        QuizQuestion(
            "q83", "A", "Advanced", "Intermediate",
            "How does the Akaike Information Criterion (AIC) penalize model complexity?",
            listOf("AIC = 2k - 2 ln(L̂)", "AIC = k ln(n) - 2 ln(L̂)", "AIC = SS_res / SS_tot", "AIC = n log(error) + 2k"),
            0, "AIC penalizes complexity with a term of 2k (where k is the number of parameters), balancing fit against over-parameterization."
        ),
        QuizQuestion(
            "q84", "B", "Advanced", "Advanced",
            "What is the key difference between Bayesian Information Criterion (BIC) and AIC?",
            listOf("AIC lacks likelihood estimates", "BIC penalizes parameters more heavily than AIC as sample size n increases", "AIC is only for continuous variables", "BIC has no mathematical penalty term"),
            1, "BIC uses a parameter penalty of k * ln(n), which is larger than the 2k penalty of AIC as long as ln(n) represents a sample size n > 7. This makes BIC more conservative."
        ),
        QuizQuestion(
            "q85", "B", "Advanced", "Advanced",
            "Under Maximum Likelihood Estimation (MLE), model parameters are selected to:",
            listOf("Minimize Bayesian posteriors", "Maximize the probability of observing the active sample data under the model distribution", "Keep parameters exactly at zero", "Achieve equal variance proportions"),
            1, "MLE estimates parameters of a probability distribution by maximizing its likelihood function, finding the values that are most compatible with the observed data."
        ),
        QuizQuestion(
            "q86", "B", "Advanced", "Intermediate",
            "In Bayesian statistics, what does the 'prior distribution' represent?",
            listOf("The probability of the data", "Beliefs or evidence about a parameter's distribution before the current data is incorporated", "The probability of rejecting the null hypothesis", "A uniform distribution bounds"),
            1, "The prior probability distribution represents existing beliefs about parameter coordinates before analyzing the current experimental dataset."
        ),
        QuizQuestion(
            "q87", "B", "Advanced", "Advanced",
            "What is a main difference between bootstrapping and jackknife resampling techniques?",
            listOf("Bootstrapping is only for regression", "Bootstrapping samples with replacement, whereas Jackknife systematically leaves one observation out at a time", "Jackknife uses random replacement loops", "Bootstrapping cannot compute variance"),
            1, "Bootstrapping draws n samples from the dataset with replacement. Jackknife systematically evaluates the estimator leaving out single observations sequentially."
        ),
        QuizQuestion(
            "q88", "C", "Advanced", "Basic",
            "What is the purpose of the Bonferroni correction in multiple hypothesis testing?",
            listOf("Normality testing", "Adjusting the significance level alpha to control the family-wise error rate", "Determining optimal sample sizes", "Averaging ANOVA residual variances"),
            1, "The Bonferroni correction controls the probability of committing at least one Type I error when performing multiple comparisons, dividing alpha by the number of tests."
        ),
        QuizQuestion(
            "q89", "B", "Advanced", "Advanced",
            "What does Fisher Information measure?",
            listOf("The probability of a Type Type I error", "The amount of information that an observable random variable carries about an unknown parameter", "The correlation of residuals", "The entropy of a binary system"),
            1, "Fisher Information measures the curvature of the log-likelihood function, reflecting the variance of estimations for unknown parameters."
        ),
        QuizQuestion(
            "q90", "C", "Advanced", "Advanced",
            "When is a Likelihood Ratio Test (LRT) applicable?",
            listOf("To compare any two distinct datasets", "To compare the fit of two nested models on the same dataset", "To compare normality metrics", "To evaluate binary categorization scores"),
            1, "The Likelihood Ratio Test evaluates whether the log-likelihood of a complex model is significantly higher than that of a nested, simpler model."
        ),
        QuizQuestion(
            "q91", "B", "Advanced", "Advanced",
            "The Expectation-Maximization (EM) algorithm is primarily used to:",
            listOf("Optimize linear regression coefficients", "Find maximum likelihood estimates in models with latent (hidden) variables or missing data", "Solve neural backpropagation steps", "Draw random bootstrap samples"),
            1, "EM is an iterative optimization framework that alternates between calculating expected values of latent variables (E-step) and maximizing parameters (M-step)."
        ),
        QuizQuestion(
            "q92", "A", "Advanced", "Intermediate",
            "How is Information Gain calculated for splitting features in decision trees?",
            listOf("IG = H(parent) - H(children)", "IG = H(parent) - Σ (|Sᵥ|/|S|)H(Sᵥ)", "IG = Gini - Entropy", "IG = Var(parent) / Var(children)"),
            1, "Information Gain is the reduction in entropy (uncertainty) achieved by partitioning a dataset according to a specific feature."
        ),

        // NEURAL NETWORK QUESTIONS (8 questions)
        QuizQuestion(
            "q93", "B", "Neural Networks", "Intermediate",
            "What does backpropagation compute in neural network training?",
            listOf("Direct matrix inverses", "Gradients of the loss function with respect to the network weights and biases via the chain rule", "The activation of output layers", "Dimensionality reduction eigenvalues"),
            1, "Backpropagation calculates gradients of the loss function across network layers sequentially from output to input, enabling learning via gradient descent."
        ),
        QuizQuestion(
            "q94", "B", "Neural Networks", "Intermediate",
            "Which of the following is a classic remedy for the vanishing gradient problem in deep networks?",
            listOf("Enforcing L1 weight penalties", "Using non-saturating activations like ReLU, or utilizing residual helper connections", "Excluding biases from neural connections", "Decreasing total datasets size counts"),
            1, "Vanishing gradients can be addressed using ReLU activations, skip connections (Residual Networks), batch normalization, or He initialization."
        ),
        QuizQuestion(
            "q95", "C", "Neural Networks", "Basic",
            "Why are Convolutional layers (CNNs) preferred over fully-connected dense layers for image processing?",
            listOf("CNNs use fewer matrix calculations", "CNNs retain spatial structures and relationships by sharing weights locally", "CNNs don't require activations", "Dense layers ignore color values"),
            1, "Convolutional layers share weights and apply local receptive fields, preserving spatial patterns while reducing parameter counts."
        ),
        QuizQuestion(
            "q96", "C", "Neural Networks", "Intermediate",
            "What problem in standard recurrent neural networks (RNNs) was the LSTM architecture specifically designed to solve?",
            listOf("Batch normalizations stalling", "Vanishing gradients over long-term sequence dependencies", "Slow initial weight loading", "High multicollinearity"),
            1, "LSTMs introduce continuous cell states and gating mechanisms (forget, input, output gates) to preserve gradient flow over long time horizons."
        ),
        QuizQuestion(
            "q97", "C", "Neural Networks", "Intermediate",
            "What is the main purpose of the Attention mechanism in modern sequence-to-sequence models?",
            listOf("Reducing parametrical weights sizes", "Allowing models to dynamically focus on specific parts of the input sequence regardless of their distance", "Normalizing training loss rates", "Enforcing L1 sparsity bounds"),
            1, "Attention mechanisms compute similarity weights between query and key vectors, allowing direct representations of dependencies regardless of distance."
        ),
        QuizQuestion(
            "q98", "C", "Neural Networks", "Advanced",
            "What is a main structural advantage of the Transformer architecture over classic RNNs?",
            listOf("Complete removal of all hidden layers and biases", "Parallel processing of entire input sequences, bypassing sequential loop dependencies", "Exclusive dependency on continuous normal variables", "Built-in K-Means clustering"),
            1, "Transformers process sequences in parallel using self-attention, eliminating sequential RNN dependencies to optimize GPU training."
        ),
        QuizQuestion(
            "q99", "C", "Neural Networks", "Advanced",
            "Xavier initialization is typically used for networks with sigmoid/tanh activations, while He initialization is preferred for:",
            listOf("Softmax output layers", "Rectified Linear Unit (ReLU) activations", "Logistic regressions", "Linear decay models"),
            1, "He initialization uses a variance scaling factor of 2/n_in, adjusting weight limits for ReLU activations."
        ),
        QuizQuestion(
            "q100", "E", "Neural Networks", "Intermediate",
            "Residual connections (skip connections) prevent vanishing gradients by bypassing layers with identity routes. True or False?",
            listOf("True", "False"),
            0, "True. Skip connections let gradients flow backward through the network without being multiplied or attenuated by layer weights."
        )
    )
}
