package com.example.calculatorapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.*

data class CalculatorUiState(
    val displayText: String = "0",
    val isScientificMode: Boolean = false
)

class CalculatorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var operand1: Double? = null
    private var pendingOperator: String? = null
    private var isResetOnNextDigit: Boolean = false

    fun toggleMode() {
        _uiState.update { it.copy(isScientificMode = !it.isScientificMode) }
    }

    fun onDigitPressed(digit: String) {
        _uiState.update { state ->
            val newText = if (state.displayText == "0" || isResetOnNextDigit) {
                digit
            } else {
                state.displayText + digit
            }
            isResetOnNextDigit = false
            state.copy(displayText = newText)
        }
    }

    fun onOperatorPressed(operator: String) {
        val currentVal = _uiState.value.displayText.toDoubleOrNull() ?: return
        operand1 = currentVal
        pendingOperator = operator
        isResetOnNextDigit = true
    }

    fun onCalculatePressed() {
        val val1 = operand1 ?: return
        val op = pendingOperator ?: return
        val val2 = _uiState.value.displayText.toDoubleOrNull() ?: return

        val result = when (op) {
            "+" -> val1 + val2
            "-" -> val1 - val2
            "*" -> val1 * val2
            "/" -> if (val2 != 0.0) val1 / val2 else Double.NaN
            else -> 0.0
        }

        _uiState.update { it.copy(displayText = result.toString()) }
        operand1 = null
        pendingOperator = null
        isResetOnNextDigit = true
    }

    fun onScientificOperatorPressed(operator: String) {
        val currentVal = _uiState.value.displayText.toDoubleOrNull() ?: return
        val result = when (operator) {
            "sin" -> sin(Math.toRadians(currentVal))
            "cos" -> cos(Math.toRadians(currentVal))
            "tan" -> tan(Math.toRadians(currentVal))
            "log" -> if (currentVal > 0) log10(currentVal) else Double.NaN
            else -> 0.0
        }
        _uiState.update { it.copy(displayText = result.toString()) }
        isResetOnNextDigit = true
    }

    fun onClearPressed() {
        operand1 = null
        pendingOperator = null
        isResetOnNextDigit = false
        _uiState.update { it.copy(displayText = "0") }
    }
}
