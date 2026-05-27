package com.local.win11calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.local.win11calculator.data.AppPreferences
import com.local.win11calculator.engine.CalculatorEngine
import com.local.win11calculator.engine.ConversionEngine
import com.local.win11calculator.engine.DateCalculationEngine
import com.local.win11calculator.engine.ProgrammerEngine
import com.local.win11calculator.model.AngleUnit
import com.local.win11calculator.model.BinaryOperator
import com.local.win11calculator.model.CalculatorAction
import com.local.win11calculator.model.CalculatorMode
import com.local.win11calculator.model.CalculatorState
import com.local.win11calculator.model.ConverterState
import com.local.win11calculator.model.DateCalculationState
import com.local.win11calculator.model.HistoryEntry
import com.local.win11calculator.model.ProgrammerBase
import com.local.win11calculator.model.ProgrammerWordSize
import com.local.win11calculator.model.ThemePreference
import com.local.win11calculator.model.UnitCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = AppPreferences(application)
    private val calculatorEngine = CalculatorEngine()
    private val programmerEngine = ProgrammerEngine()
    private val conversionEngine = ConversionEngine()
    private val dateCalculationEngine = DateCalculationEngine()

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val persisted = preferences.settings.first()
            _state.update {
                val converter = conversionEngine.calculate(
                    it.converterState.copy(currencyRate = persisted.currencyRate)
                )
                it.copy(
                    mode = persisted.lastMode,
                    themePreference = persisted.themePreference,
                    memory = persisted.memory,
                    history = persisted.history,
                    converterState = converter
                )
            }
        }
    }

    fun setMode(mode: CalculatorMode) {
        _state.update { it.copy(mode = mode, error = null) }
        viewModelScope.launch { preferences.saveLastMode(mode) }
    }

    fun setTheme(themePreference: ThemePreference) {
        _state.update { it.copy(themePreference = themePreference) }
        viewModelScope.launch { preferences.saveTheme(themePreference) }
    }

    fun dispatch(action: CalculatorAction) {
        when (action) {
            CalculatorAction.Backspace -> backspace()
            CalculatorAction.Clear -> clear()
            CalculatorAction.ClearEntry -> clearEntry()
            CalculatorAction.Evaluate -> evaluate()
            is CalculatorAction.Input -> input(action.value)
            CalculatorAction.Percent -> percent()
            is CalculatorAction.SetAngleUnit -> setAngleUnit(action.angleUnit)
            CalculatorAction.ToggleSign -> toggleSign()
            is CalculatorAction.Unary -> applyUnary(action.function)
        }
    }

    fun memoryClear() = updateMemory(BigDecimal.ZERO)

    fun memoryRecall() {
        val recalled = _state.value.memory.stripTrailingZeros().toPlainString()
        _state.update { it.copy(display = recalled, expression = recalled, error = null) }
    }

    fun memoryAdd() {
        val value = _state.value.display.toBigDecimalOrNull() ?: return
        updateMemory(_state.value.memory + value)
    }

    fun memorySubtract() {
        val value = _state.value.display.toBigDecimalOrNull() ?: return
        updateMemory(_state.value.memory - value)
    }

    fun programmerDigit(digit: Char) {
        _state.update { it.copy(programmerState = programmerEngine.appendDigit(it.programmerState, digit), error = null) }
    }

    fun programmerBackspace() {
        _state.update { it.copy(programmerState = programmerEngine.backspace(it.programmerState), error = null) }
    }

    fun programmerClear() {
        _state.update { it.copy(programmerState = programmerEngine.clear(it.programmerState), error = null) }
    }

    fun programmerBase(base: ProgrammerBase) {
        _state.update { it.copy(programmerState = programmerEngine.setBase(it.programmerState, base), error = null) }
    }

    fun programmerWordSize(wordSize: ProgrammerWordSize) {
        _state.update { it.copy(programmerState = programmerEngine.setWordSize(it.programmerState, wordSize), error = null) }
    }

    fun programmerOperation(operator: BinaryOperator) {
        _state.update { it.copy(programmerState = programmerEngine.beginOperation(it.programmerState, operator), error = null) }
    }

    fun programmerEvaluate() {
        _state.update { it.copy(programmerState = programmerEngine.evaluate(it.programmerState), error = null) }
    }

    fun programmerBaseValues(): Map<ProgrammerBase, String> {
        val programmer = _state.value.programmerState
        return programmerEngine.formatAllBases(programmer.value, programmer.wordSize)
    }

    fun programmerBits(): List<String> {
        val programmer = _state.value.programmerState
        return programmerEngine.bitGroups(programmer.value, programmer.wordSize)
    }

    fun setConverterCategory(category: UnitCategory) {
        _state.update { it.copy(converterState = conversionEngine.withCategory(it.converterState, category)) }
    }

    fun setConverterInput(input: String) {
        _state.update { it.copy(converterState = conversionEngine.calculate(it.converterState.copy(input = input))) }
    }

    fun setConverterFrom(unit: String) {
        _state.update { it.copy(converterState = conversionEngine.calculate(it.converterState.copy(fromUnit = unit))) }
    }

    fun setConverterTo(unit: String) {
        _state.update { it.copy(converterState = conversionEngine.calculate(it.converterState.copy(toUnit = unit))) }
    }

    fun setCurrencyRate(rate: String) {
        _state.update { it.copy(converterState = conversionEngine.calculate(it.converterState.copy(currencyRate = rate))) }
        viewModelScope.launch { preferences.saveCurrencyRate(rate) }
    }

    fun unitsFor(category: UnitCategory, currencyRate: String = _state.value.converterState.currencyRate) =
        conversionEngine.unitsFor(category, currencyRate)

    fun setStartDate(date: LocalDate) {
        updateDateState { it.copy(startDate = date) }
    }

    fun setEndDate(date: LocalDate) {
        updateDateState { it.copy(endDate = date) }
    }

    fun setOffsetDays(days: String) {
        updateDateState { it.copy(offsetDays = days) }
    }

    private fun input(value: String) {
        _state.update { state ->
            val nextExpression = when {
                state.error != null -> value
                state.expression == "0" && value.matches(Regex("[0-9.]")) -> value
                else -> state.expression + value
            }
            state.copy(expression = nextExpression, display = nextExpression.ifBlank { "0" }, error = null)
        }
    }

    private fun evaluate() {
        val current = _state.value
        runCatching { calculatorEngine.evaluate(current.expression, current.angleUnit) }
            .onSuccess { result ->
                val history = listOf(HistoryEntry(current.expression, result.display)) + current.history
                _state.update {
                    it.copy(
                        display = result.display,
                        expression = result.display,
                        history = history.take(30),
                        error = null
                    )
                }
                viewModelScope.launch { preferences.saveHistory(history) }
            }
            .onFailure { throwable -> showError(throwable.message ?: "无法计算") }
    }

    private fun clear() {
        _state.update { it.copy(expression = "", display = "0", error = null) }
    }

    private fun clearEntry() = clear()

    private fun backspace() {
        _state.update {
            val next = it.expression.dropLast(1)
            it.copy(expression = next, display = next.ifBlank { "0" }, error = null)
        }
    }

    private fun toggleSign() {
        _state.update { state ->
            val value = state.display.toDoubleOrNull()
            if (value != null) {
                val next = calculatorEngine.format(-value)
                state.copy(display = next, expression = next, error = null)
            } else {
                state.copy(expression = state.expression + "(-", display = state.expression + "(-", error = null)
            }
        }
    }

    private fun percent() {
        val value = _state.value.display.toDoubleOrNull()
        if (value == null) {
            showError("当前值无效")
            return
        }
        val result = calculatorEngine.format(value / 100.0)
        _state.update { it.copy(display = result, expression = result, error = null) }
    }

    private fun applyUnary(function: String) {
        val current = _state.value
        runCatching { calculatorEngine.applyUnary(function, current.display, current.angleUnit) }
            .onSuccess { result ->
                val history = listOf(HistoryEntry(result.normalizedExpression, result.display)) + current.history
                _state.update {
                    it.copy(display = result.display, expression = result.display, history = history.take(30), error = null)
                }
                viewModelScope.launch { preferences.saveHistory(history) }
            }
            .onFailure { throwable -> showError(throwable.message ?: "无法计算") }
    }

    private fun setAngleUnit(angleUnit: AngleUnit) {
        _state.update { it.copy(angleUnit = angleUnit, error = null) }
    }

    private fun updateMemory(memory: BigDecimal) {
        _state.update { it.copy(memory = memory) }
        viewModelScope.launch { preferences.saveMemory(memory) }
    }

    private fun updateDateState(change: (DateCalculationState) -> DateCalculationState) {
        _state.update { state ->
            val changed = change(state.dateState)
            state.copy(dateState = dateCalculationEngine.calculate(changed))
        }
    }

    private fun showError(message: String) {
        _state.update { it.copy(error = message, display = message) }
    }
}
