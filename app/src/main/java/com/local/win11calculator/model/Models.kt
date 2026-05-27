package com.local.win11calculator.model

import java.math.BigDecimal
import java.time.LocalDate

enum class CalculatorMode(val title: String) {
    Standard("标准"),
    Scientific("科学"),
    Programmer("程序员"),
    Date("日期计算"),
    Converter("单位换算")
}

enum class AngleUnit(val title: String) {
    Degree("DEG"),
    Radian("RAD")
}

enum class ProgrammerBase(val title: String, val radix: Int) {
    Hex("HEX", 16),
    Dec("DEC", 10),
    Oct("OCT", 8),
    Bin("BIN", 2)
}

enum class ProgrammerWordSize(val title: String, val bits: Int) {
    Qword("QWORD", 64),
    Dword("DWORD", 32),
    Word("WORD", 16),
    Byte("BYTE", 8)
}

enum class BinaryOperator(val symbol: String) {
    And("AND"),
    Or("OR"),
    Xor("XOR"),
    Lsh("LSH"),
    Rsh("RSH")
}

enum class ThemePreference(val title: String) {
    System("跟随系统"),
    Light("浅色"),
    Dark("深色")
}

enum class UnitCategory(val title: String) {
    Length("长度"),
    Mass("质量"),
    Temperature("温度"),
    Area("面积"),
    Volume("体积"),
    Speed("速度"),
    Time("时间"),
    Power("功率"),
    Energy("能量"),
    Data("数据"),
    Pressure("压力"),
    Angle("角度"),
    Currency("货币")
}

sealed interface CalculatorAction {
    data class Input(val value: String) : CalculatorAction
    data object Evaluate : CalculatorAction
    data object Clear : CalculatorAction
    data object ClearEntry : CalculatorAction
    data object Backspace : CalculatorAction
    data object ToggleSign : CalculatorAction
    data object Percent : CalculatorAction
    data class Unary(val function: String) : CalculatorAction
    data class SetAngleUnit(val angleUnit: AngleUnit) : CalculatorAction
}

data class HistoryEntry(
    val expression: String,
    val result: String
)

data class CalculatorState(
    val mode: CalculatorMode = CalculatorMode.Standard,
    val expression: String = "",
    val display: String = "0",
    val angleUnit: AngleUnit = AngleUnit.Degree,
    val memory: BigDecimal = BigDecimal.ZERO,
    val history: List<HistoryEntry> = emptyList(),
    val error: String? = null,
    val themePreference: ThemePreference = ThemePreference.System,
    val programmerState: ProgrammerState = ProgrammerState(),
    val converterState: ConverterState = ConverterState(),
    val dateState: DateCalculationState = DateCalculationState()
)

data class ProgrammerState(
    val value: Long = 0,
    val inputText: String = "0",
    val base: ProgrammerBase = ProgrammerBase.Dec,
    val wordSize: ProgrammerWordSize = ProgrammerWordSize.Qword,
    val pendingOperator: BinaryOperator? = null,
    val accumulator: Long? = null
)

data class UnitOption(
    val name: String,
    val symbol: String,
    val factorToBase: Double
)

data class ConverterState(
    val category: UnitCategory = UnitCategory.Length,
    val input: String = "1",
    val fromUnit: String = "米",
    val toUnit: String = "厘米",
    val result: String = "100",
    val currencyRate: String = "7.2"
)

data class DateCalculationState(
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate = LocalDate.now().plusDays(1),
    val offsetDays: String = "7",
    val differenceText: String = "相差 1 天",
    val offsetResultText: String = "7 天后"
)
