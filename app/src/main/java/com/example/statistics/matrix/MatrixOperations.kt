package com.example.statistics.matrix

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

object MatrixOperations {

    fun transpose(matrix: Array<DoubleArray>): Array<DoubleArray> {
        val rows = matrix.size
        val cols = matrix[0].size
        val result = Array(cols) { DoubleArray(rows) }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result[j][i] = matrix[i][j]
            }
        }
        return result
    }

    fun trace(matrix: Array<DoubleArray>): Double? {
        val rows = matrix.size
        val cols = matrix[0].size
        if (rows != cols) return null
        var sum = 0.0
        for (i in 0 until rows) {
            sum += matrix[i][i]
        }
        return sum
    }

    fun determinant(matrix: Array<DoubleArray>): Double? {
        val n = matrix.size
        if (n != matrix[0].size) return null
        
        // Copy matrix for destructive modification
        val a = Array(n) { i -> matrix[i].clone() }
        var det = 1.0
        for (i in 0 until n) {
            // Pivoting
            var pivotRow = i
            for (j in i + 1 until n) {
                if (abs(a[j][i]) > abs(a[pivotRow][i])) {
                    pivotRow = j
                }
            }
            if (pivotRow != i) {
                val temp = a[i]
                a[i] = a[pivotRow]
                a[pivotRow] = temp
                det *= -1.0
            }
            if (abs(a[i][i]) < 1e-9) {
                return 0.0
            }
            det *= a[i][i]
            for (j in i + 1 until n) {
                val factor = a[j][i] / a[i][i]
                for (k in i until n) {
                    a[j][k] -= factor * a[i][k]
                }
            }
        }
        return det
    }

    fun inverse(matrix: Array<DoubleArray>): Array<DoubleArray>? {
        val n = matrix.size
        if (n != matrix[0].size) return null
        val det = determinant(matrix) ?: return null
        if (abs(det) < 1e-9) return null

        // Augmented matrix [A | I]
        val a = Array(n) { i -> DoubleArray(2 * n) }
        for (i in 0 until n) {
            for (j in 0 until n) {
                a[i][j] = matrix[i][j]
            }
            a[i][n + i] = 1.0
        }

        // Gauss-Jordan
        for (i in 0 until n) {
            var pivotRow = i
            for (j in i + 1 until n) {
                if (abs(a[j][i]) > abs(a[pivotRow][i])) {
                    pivotRow = j
                }
            }
            if (pivotRow != i) {
                val temp = a[i]
                a[i] = a[pivotRow]
                a[pivotRow] = temp
            }

            val pivot = a[i][i]
            if (abs(pivot) < 1e-9) return null

            for (k in 0 until 2 * n) {
                a[i][k] /= pivot
            }

            for (j in 0 until n) {
                if (j != i) {
                    val factor = a[j][i]
                    for (k in i until 2 * n) {
                        a[j][k] -= factor * a[i][k]
                    }
                }
            }
        }

        // Extract inverse
        val inv = Array(n) { DoubleArray(n) }
        for (i in 0 until n) {
            for (j in 0 until n) {
                inv[i][j] = a[i][n + j]
            }
        }
        return inv
    }

    fun rref(matrix: Array<DoubleArray>): Array<DoubleArray> {
        val rows = matrix.size
        val cols = matrix[0].size
        val a = Array(rows) { i -> matrix[i].clone() }

        var lead = 0
        for (r in 0 until rows) {
            if (cols <= lead) break
            var i = r
            while (abs(a[i][lead]) < 1e-9) {
                i++
                if (rows == i) {
                    i = r
                    lead++
                    if (cols == lead) return a
                }
            }
            val temp = a[i]
            a[i] = a[r]
            a[r] = temp

            val lv = a[r][lead]
            if (abs(lv) > 1e-9) {
                for (j in 0 until cols) {
                    a[r][j] /= lv
                }
            }
            for (row in 0 until rows) {
                if (row != r) {
                    val factor = a[row][lead]
                    for (j in 0 until cols) {
                        a[row][j] -= factor * a[r][j]
                    }
                }
            }
            lead++
        }
        return a
    }

    fun ref(matrix: Array<DoubleArray>): Array<DoubleArray> {
        val rows = matrix.size
        val cols = matrix[0].size
        val a = Array(rows) { i -> matrix[i].clone() }

        var h = 0
        var k = 0
        while (h < rows && k < cols) {
            var iMax = h
            for (i in h + 1 until rows) {
                if (abs(a[i][k]) > abs(a[iMax][k])) {
                    iMax = i
                }
            }
            if (abs(a[iMax][k]) < 1e-9) {
                k++
            } else {
                val temp = a[h]
                a[h] = a[iMax]
                a[iMax] = temp

                for (i in h + 1 until rows) {
                    val f = a[i][k] / a[h][k]
                    a[i][k] = 0.0
                    for (j in k + 1 until cols) {
                        a[i][j] -= a[h][j] * f
                    }
                }
                h++
                k++
            }
        }
        return a
    }

    fun rank(matrix: Array<DoubleArray>): Int {
        val refMat = ref(matrix)
        var nonZeroRows = 0
        for (row in refMat) {
            var isZero = true
            for (value in row) {
                if (abs(value) > 1e-9) {
                    isZero = false
                    break
                }
            }
            if (!isZero) nonZeroRows++
        }
        return nonZeroRows
    }

    fun add(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray>? {
        if (a.size != b.size || a[0].size != b[0].size) return null
        val rows = a.size
        val cols = a[0].size
        val res = Array(rows) { DoubleArray(cols) }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                res[i][j] = a[i][j] + b[i][j]
            }
        }
        return res
    }

    fun subtract(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray>? {
        if (a.size != b.size || a[0].size != b[0].size) return null
        val rows = a.size
        val cols = a[0].size
        val res = Array(rows) { DoubleArray(cols) }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                res[i][j] = a[i][j] - b[i][j]
            }
        }
        return res
    }

    fun multiply(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray>? {
        if (a[0].size != b.size) return null
        val rows = a.size
        val cols = b[0].size
        val common = b.size
        val res = Array(rows) { DoubleArray(cols) }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                var sum = 0.0
                for (k in 0 until common) {
                    sum += a[i][k] * b[k][j]
                }
                res[i][j] = sum
            }
        }
        return res
    }

    fun elementWiseMultiply(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray>? {
        if (a.size != b.size || a[0].size != b[0].size) return null
        val rows = a.size
        val cols = a[0].size
        val res = Array(rows) { DoubleArray(cols) }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                res[i][j] = a[i][j] * b[i][j]
            }
        }
        return res
    }

    fun scalarMultiply(matrix: Array<DoubleArray>, scalar: Double): Array<DoubleArray> {
        val rows = matrix.size
        val cols = matrix[0].size
        val res = Array(rows) { DoubleArray(cols) }
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                res[i][j] = matrix[i][j] * scalar
            }
        }
        return res
    }

    fun power(matrix: Array<DoubleArray>, power: Int): Array<DoubleArray>? {
        val n = matrix.size
        if (n != matrix[0].size) return null
        if (power < 0) return null
        if (power == 0) {
            val identity = Array(n) { DoubleArray(n) }
            for (i in 0 until n) identity[i][i] = 1.0
            return identity
        }
        var result = Array(n) { i -> matrix[i].clone() }
        for (p in 1 until power) {
            result = multiply(result, matrix) ?: return null
        }
        return result
    }

    fun solve(a: Array<DoubleArray>, b: DoubleArray): DoubleArray? {
        val n = a.size
        if (n != a[0].size || b.size != n) return null

        // Using Gaussian elimination with partial pivoting
        val aug = Array(n) { i -> DoubleArray(n + 1) }
        for (i in 0 until n) {
            for (j in 0 until n) {
                aug[i][j] = a[i][j]
            }
            aug[i][n] = b[i]
        }

        for (i in 0 until n) {
            var maxRow = i
            for (j in i + 1 until n) {
                if (abs(aug[j][i]) > abs(aug[maxRow][i])) {
                    maxRow = j
                }
            }
            if (maxRow != i) {
                val temp = aug[i]
                aug[i] = aug[maxRow]
                aug[maxRow] = temp
            }

            if (abs(aug[i][i]) < 1e-9) return null // Singular or no unique solution

            for (j in i + 1 until n) {
                val factor = aug[j][i] / aug[i][i]
                for (k in i..n) {
                    aug[j][k] -= factor * aug[i][k]
                }
            }
        }

        // Back substitution
        val solution = DoubleArray(n)
        for (i in n - 1 downTo 0) {
            var sum = 0.0
            for (j in i + 1 until n) {
                sum += aug[i][j] * solution[j]
            }
            solution[i] = (aug[i][n] - sum) / aug[i][i]
        }
        return solution
    }

    /**
     * QR Algorithm with shift for real eigenvalues.
     * Iterates up to 100 times to find converged diagonal elements of eigenvalues.
     */
    fun findEigenvalues(matrix: Array<DoubleArray>): DoubleArray? {
        val n = matrix.size
        if (n != matrix[0].size) return null
        val a = Array(n) { i -> matrix[i].clone() }

        // Solve QR reduction iteratively
        for (iter in 0..120) {
            // Compute QR decomposition
            val q = Array(n) { DoubleArray(n) }
            val r = Array(n) { DoubleArray(n) }
            
            // Gram-Schmidt process
            val u = Array(n) { DoubleArray(n) }
            for (j in 0 until n) {
                val v = DoubleArray(n) { i -> a[i][j] }
                for (i in 0 until n) {
                    u[i][j] = v[i]
                }
                for (i in 0 until j) {
                    var dot = 0.0
                    var normU = 0.0
                    for (k in 0 until n) {
                        dot += v[k] * q[k][i]
                    }
                    for (k in 0 until n) {
                        u[k][j] -= dot * q[k][i]
                    }
                }
                var norm = 0.0
                for (k in 0 until n) norm += u[k][j] * u[k][j]
                norm = sqrt(norm)
                if (norm < 1e-9) norm = 1.0
                for (k in 0 until n) {
                    q[k][j] = u[k][j] / norm
                }
            }

            // Compute R = Qᵀ * A
            for (i in 0 until n) {
                for (j in 0 until n) {
                    var sum = 0.0
                    for (k in 0 until n) {
                        sum += q[k][i] * a[k][j]
                    }
                    r[i][j] = sum
                }
            }

            // Reconstruct A_next = R * Q
            for (i in 0 until n) {
                for (j in 0 until n) {
                    var sum = 0.0
                    for (k in 0 until n) {
                        sum += r[i][k] * q[k][j]
                    }
                    a[i][j] = sum
                }
            }
        }

        // Return diagonal elements
        val eigenvalues = DoubleArray(n)
        for (i in 0 until n) {
            eigenvalues[i] = a[i][i]
        }
        return eigenvalues
    }

    /**
     * Finds eigenvectors using Inverse Power Iteration for each real eigenvalue.
     */
    fun findEigenvectors(matrix: Array<DoubleArray>, eigenvalues: DoubleArray): Array<DoubleArray>? {
        val n = matrix.size
        val eigenvectors = Array(n) { DoubleArray(n) }

        for (k in 0 until n) {
            val ev = eigenvalues[k]
            // Solve (A - λI) x_next = x
            val shifted = Array(n) { i ->
                DoubleArray(n) { j ->
                    if (i == j) matrix[i][j] - ev + 1e-4 else matrix[i][j]
                }
            }

            var x = DoubleArray(n) { 1.0 }
            for (iter in 0..12) {
                val nextX = solve(shifted, x) ?: break
                var norm = 0.0
                for (valX in nextX) norm += valX * valX
                norm = sqrt(norm)
                if (norm < 1e-9) norm = 1.0
                for (i in 0 until n) {
                    x[i] = nextX[i] / norm
                }
            }
            eigenvectors[k] = x
        }
        return transpose(eigenvectors) // Columns are eigenvectors
    }
}
