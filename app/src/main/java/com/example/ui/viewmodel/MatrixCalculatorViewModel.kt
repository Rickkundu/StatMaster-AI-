package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.statistics.matrix.MatrixOperations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class MatrixCalculatorViewModel : ViewModel() {

    private val _rowsA = MutableStateFlow(3)
    val rowsA: StateFlow<Int> = _rowsA.asStateFlow()

    private val _colsA = MutableStateFlow(3)
    val colsA: StateFlow<Int> = _colsA.asStateFlow()

    private val _rowsB = MutableStateFlow(3)
    val rowsB: StateFlow<Int> = _rowsB.asStateFlow()

    private val _colsB = MutableStateFlow(3)
    val colsB: StateFlow<Int> = _colsB.asStateFlow()

    // 2D Array values as String representation so editing in TextFields is natural and seamless
    private val _gridA = MutableStateFlow(Array(5) { Array(5) { "" } })
    val gridA: StateFlow<Array<Array<String>>> = _gridA.asStateFlow()

    private val _gridB = MutableStateFlow(Array(5) { Array(5) { "" } })
    val gridB: StateFlow<Array<Array<String>>> = _gridB.asStateFlow()

    private val _vectorB = MutableStateFlow(Array(5) { "" })
    val vectorB: StateFlow<Array<String>> = _vectorB.asStateFlow()

    private val _scalarValue = MutableStateFlow("2.0")
    val scalarValue: StateFlow<String> = _scalarValue.asStateFlow()

    private val _powerValue = MutableStateFlow("2")
    val powerValue: StateFlow<String> = _powerValue.asStateFlow()

    private val _selectedOperation = MutableStateFlow("transpose") // default
    val selectedOperation: StateFlow<String> = _selectedOperation.asStateFlow()

    private val _resultMatrix = MutableStateFlow<Array<DoubleArray>?>(null)
    val resultMatrix: StateFlow<Array<DoubleArray>?> = _resultMatrix.asStateFlow()

    private val _resultText = MutableStateFlow<String?>(null)
    val resultText: StateFlow<String?> = _resultText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun updateRowsA(value: Int) {
        _rowsA.value = value.coerceIn(1, 5)
        clearResult()
    }

    fun updateColsA(value: Int) {
        _colsA.value = value.coerceIn(1, 5)
        clearResult()
    }

    fun updateRowsB(value: Int) {
        _rowsB.value = value.coerceIn(1, 5)
        clearResult()
    }

    fun updateColsB(value: Int) {
        _colsB.value = value.coerceIn(1, 5)
        clearResult()
    }

    fun updateCellA(row: Int, col: Int, text: String) {
        val current = _gridA.value.map { it.clone() }.toTypedArray()
        current[row][col] = text
        _gridA.value = current
    }

    fun updateCellB(row: Int, col: Int, text: String) {
        val current = _gridB.value.map { it.clone() }.toTypedArray()
        current[row][col] = text
        _gridB.value = current
    }

    fun updateVectorBElement(index: Int, text: String) {
        val current = _vectorB.value.clone()
        current[index] = text
        _vectorB.value = current
    }

    fun updateScalar(text: String) {
        _scalarValue.value = text
    }

    fun updatePower(text: String) {
        _powerValue.value = text
    }

    fun updateSelectedOperation(op: String) {
        _selectedOperation.value = op
        clearResult()
    }

    fun clearResult() {
        _resultMatrix.value = null
        _resultText.value = null
        _errorMessage.value = null
    }

    fun calculate() {
        clearResult()
        val op = _selectedOperation.value

        // Helper to parse Grid to DoubleArray
        val matrixA = parseGrid(_gridA.value, _rowsA.value, _colsA.value)
        if (matrixA == null) {
            _errorMessage.value = "Invalid Matrix A. Please make sure all cells contain real numbers."
            return
        }

        when (op) {
            "transpose" -> {
                _resultMatrix.value = MatrixOperations.transpose(matrixA)
            }
            "trace" -> {
                val tr = MatrixOperations.trace(matrixA)
                if (tr == null) {
                    _errorMessage.value = "Trace exists only for square matrices (n × n)."
                } else {
                    _resultText.value = String.format("Trace = %.5f\n\nExplanation:\nThe trace of a matrix is the sum of elements along its main diagonal.", tr)
                }
            }
            "determinant" -> {
                val det = MatrixOperations.determinant(matrixA)
                if (det == null) {
                    _errorMessage.value = "Determinant exists only for square matrices (n × n)."
                } else {
                    _resultText.value = String.format("Determinant (det A) = %.5f\n\nExplanation:\nIf the determinant is non-zero, the matrix is non-singular and has a unique inverse.", det)
                }
            }
            "inverse" -> {
                val inv = MatrixOperations.inverse(matrixA)
                if (matrixA.size != matrixA[0].size) {
                    _errorMessage.value = "Inverse not possible.\nReason: The inverse exists only for square matrices (n × n)."
                } else if (inv == null) {
                    _errorMessage.value = "Matrix is singular (det A = 0).\nReason: The determinant is 0, so the inverse does not exist."
                } else {
                    _resultMatrix.value = inv
                }
            }
            "rank" -> {
                val r = MatrixOperations.rank(matrixA)
                _resultText.value = String.format("Rank = %d\n\nExplanation:\nThe rank is the maximum number of linearly independent row vectors.", r)
            }
            "ref" -> {
                _resultMatrix.value = MatrixOperations.ref(matrixA)
            }
            "rref" -> {
                _resultMatrix.value = MatrixOperations.rref(matrixA)
            }
            "eigenvalues" -> {
                val n = _rowsA.value
                if (_colsA.value != n) {
                    _errorMessage.value = "Eigenvalues exist only for square matrices (n × n)."
                    return
                }
                val evs = MatrixOperations.findEigenvalues(matrixA)
                if (evs == null) {
                    _errorMessage.value = "Could not compute eigenvalues."
                } else {
                    _resultText.value = buildString {
                        append("Eigenvalues (λ):\n")
                        evs.forEachIndexed { idx, ev ->
                            append(String.format(" λ%d = %.4f\n", idx + 1, ev))
                        }
                        append("\nDisclaimer: Results are approximate computed using iterative QR reduction.")
                    }
                }
            }
            "eigenvectors" -> {
                val n = _rowsA.value
                if (_colsA.value != n) {
                    _errorMessage.value = "Eigenvectors exist only for square matrices (n × n)."
                    return
                }
                val evs = MatrixOperations.findEigenvalues(matrixA)
                val evecs = evs?.let { MatrixOperations.findEigenvectors(matrixA, it) }
                if (evecs == null || evs == null) {
                    _errorMessage.value = "Could not compute eigenvectors."
                } else {
                    _resultMatrix.value = evecs
                    _resultText.value = buildString {
                        append("Computed Eigenvalues (λ):\n")
                        evs.forEachIndexed { i, ev ->
                            append(String.format(" λ%d = %.4f\n", i + 1, ev))
                        }
                        append("\nColumns of the result matrix correspond to the orthogonal eigenvectors for each λ above respectively.")
                    }
                }
            }
            "addition", "subtraction", "multiplication", "element_wise" -> {
                val matrixB = parseGrid(_gridB.value, _rowsB.value, _colsB.value)
                if (matrixB == null) {
                    _errorMessage.value = "Invalid Matrix B. Please fill all active cells with numbers."
                    return
                }
                when (op) {
                    "addition" -> {
                        val res = MatrixOperations.add(matrixA, matrixB)
                        if (res == null) {
                            _errorMessage.value = "Addition requires matches in both dimensions:\nMatrix A ( ${_rowsA.value} × ${_colsA.value} ) vs Matrix B ( ${_rowsB.value} × ${_colsB.value} )."
                        } else {
                            _resultMatrix.value = res
                        }
                    }
                    "subtraction" -> {
                        val res = MatrixOperations.subtract(matrixA, matrixB)
                        if (res == null) {
                            _errorMessage.value = "Subtraction requires matches in both dimensions:\nMatrix A ( ${_rowsA.value} × ${_colsA.value} ) vs Matrix B ( ${_rowsB.value} × ${_colsB.value} )."
                        } else {
                            _resultMatrix.value = res
                        }
                    }
                    "multiplication" -> {
                        val res = MatrixOperations.multiply(matrixA, matrixB)
                        if (res == null) {
                            _errorMessage.value = "Matrix multiplication requires:\nColumns of A ( ${_colsA.value} ) must equal Rows of B ( ${_rowsB.value} )."
                        } else {
                            _resultMatrix.value = res
                        }
                    }
                    "element_wise" -> {
                        val res = MatrixOperations.elementWiseMultiply(matrixA, matrixB)
                        if (res == null) {
                            _errorMessage.value = "Element-wise multiplication requires identical row and column dimensions."
                        } else {
                            _resultMatrix.value = res
                        }
                    }
                }
            }
            "scalar" -> {
                val sc = _scalarValue.value.toDoubleOrNull()
                if (sc == null) {
                    _errorMessage.value = "Please enter a valid scalar Double factor."
                } else {
                    _resultMatrix.value = MatrixOperations.scalarMultiply(matrixA, sc)
                }
            }
            "power" -> {
                val pow = _powerValue.value.toIntOrNull()
                if (pow == null || pow < 0) {
                    _errorMessage.value = "Power must be a non-negative integer."
                } else if (_rowsA.value != _colsA.value) {
                    _errorMessage.value = "Matrix power is only applicable to square matrices (n × n)."
                } else {
                    _resultMatrix.value = MatrixOperations.power(matrixA, pow)
                }
            }
            "solve" -> {
                val bVector = DoubleArray(_rowsA.value)
                for (i in 0 until _rowsA.value) {
                    val elem = _vectorB.value[i].toDoubleOrNull()
                    if (elem == null) {
                        _errorMessage.value = "Invalid vector elements. Make sure all b vector fields are real numbers."
                        return
                    }
                    bVector[i] = elem
                }
                val sol = MatrixOperations.solve(matrixA, bVector)
                if (sol == null) {
                    _errorMessage.value = "No unique solution exists.\nThe system of linear equations Ax = b has no unique solution (either infinite solutions or inconsistent, determinant is likely 0)."
                } else {
                    _resultText.value = buildString {
                        append("Solution Vector (x):\n")
                        sol.forEachIndexed { i, xi ->
                            append(String.format(" x%d = %.5f\n", i + 1, xi))
                        }
                        append("\nSolving equation system:\nAx = b using partial pivoted Gaussian reductions.")
                    }
                }
            }
        }
    }

    private fun parseGrid(grid: Array<Array<String>>, r: Int, c: Int): Array<DoubleArray>? {
        val res = Array(r) { DoubleArray(c) }
        for (i in 0 until r) {
            for (j in 0 until c) {
                val text = grid[i][j]
                if (text.isBlank()) return null
                val value = text.toDoubleOrNull() ?: return null
                res[i][j] = value
            }
        }
        return res
    }
}
