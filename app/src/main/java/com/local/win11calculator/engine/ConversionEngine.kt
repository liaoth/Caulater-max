package com.local.win11calculator.engine

import com.local.win11calculator.model.ConverterState
import com.local.win11calculator.model.UnitCategory
import com.local.win11calculator.model.UnitOption
import kotlin.math.abs

class ConversionEngine {
    private val calculatorEngine = CalculatorEngine()

    private val units: Map<UnitCategory, List<UnitOption>> = mapOf(
        UnitCategory.Length to listOf(
            UnitOption("米", "m", 1.0),
            UnitOption("厘米", "cm", 0.01),
            UnitOption("毫米", "mm", 0.001),
            UnitOption("千米", "km", 1000.0),
            UnitOption("英寸", "in", 0.0254),
            UnitOption("英尺", "ft", 0.3048),
            UnitOption("英里", "mi", 1609.344)
        ),
        UnitCategory.Mass to listOf(
            UnitOption("千克", "kg", 1.0),
            UnitOption("克", "g", 0.001),
            UnitOption("毫克", "mg", 0.000001),
            UnitOption("吨", "t", 1000.0),
            UnitOption("磅", "lb", 0.45359237),
            UnitOption("盎司", "oz", 0.028349523125)
        ),
        UnitCategory.Temperature to listOf(
            UnitOption("摄氏度", "C", 1.0),
            UnitOption("华氏度", "F", 1.0),
            UnitOption("开尔文", "K", 1.0)
        ),
        UnitCategory.Area to listOf(
            UnitOption("平方米", "m2", 1.0),
            UnitOption("平方厘米", "cm2", 0.0001),
            UnitOption("平方千米", "km2", 1_000_000.0),
            UnitOption("公顷", "ha", 10_000.0),
            UnitOption("英亩", "acre", 4046.8564224)
        ),
        UnitCategory.Volume to listOf(
            UnitOption("升", "L", 1.0),
            UnitOption("毫升", "mL", 0.001),
            UnitOption("立方米", "m3", 1000.0),
            UnitOption("加仑", "gal", 3.785411784)
        ),
        UnitCategory.Speed to listOf(
            UnitOption("米/秒", "m/s", 1.0),
            UnitOption("千米/时", "km/h", 1.0 / 3.6),
            UnitOption("英里/时", "mph", 0.44704),
            UnitOption("节", "kn", 0.514444)
        ),
        UnitCategory.Time to listOf(
            UnitOption("秒", "s", 1.0),
            UnitOption("分钟", "min", 60.0),
            UnitOption("小时", "h", 3600.0),
            UnitOption("天", "d", 86400.0),
            UnitOption("周", "wk", 604800.0)
        ),
        UnitCategory.Power to listOf(
            UnitOption("瓦", "W", 1.0),
            UnitOption("千瓦", "kW", 1000.0),
            UnitOption("马力", "hp", 745.699872)
        ),
        UnitCategory.Energy to listOf(
            UnitOption("焦耳", "J", 1.0),
            UnitOption("千焦", "kJ", 1000.0),
            UnitOption("千瓦时", "kWh", 3_600_000.0),
            UnitOption("卡路里", "cal", 4.184)
        ),
        UnitCategory.Data to listOf(
            UnitOption("字节", "B", 1.0),
            UnitOption("KB", "KB", 1024.0),
            UnitOption("MB", "MB", 1024.0 * 1024.0),
            UnitOption("GB", "GB", 1024.0 * 1024.0 * 1024.0),
            UnitOption("TB", "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0)
        ),
        UnitCategory.Pressure to listOf(
            UnitOption("帕", "Pa", 1.0),
            UnitOption("千帕", "kPa", 1000.0),
            UnitOption("巴", "bar", 100_000.0),
            UnitOption("标准大气压", "atm", 101_325.0),
            UnitOption("psi", "psi", 6894.757293)
        ),
        UnitCategory.Angle to listOf(
            UnitOption("度", "deg", 1.0),
            UnitOption("弧度", "rad", 180.0 / Math.PI),
            UnitOption("圈", "turn", 360.0)
        ),
        UnitCategory.Currency to listOf(
            UnitOption("人民币", "CNY", 1.0),
            UnitOption("美元", "USD", 7.2)
        )
    )

    fun unitsFor(category: UnitCategory, currencyRate: String = "7.2"): List<UnitOption> {
        if (category != UnitCategory.Currency) return units.getValue(category)
        val rate = currencyRate.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 7.2
        return listOf(UnitOption("人民币", "CNY", 1.0), UnitOption("美元", "USD", rate))
    }

    fun withCategory(state: ConverterState, category: UnitCategory): ConverterState {
        val options = unitsFor(category, state.currencyRate)
        return calculate(
            state.copy(
                category = category,
                fromUnit = options.first().name,
                toUnit = options.getOrElse(1) { options.first() }.name
            )
        )
    }

    fun calculate(state: ConverterState): ConverterState {
        val input = state.input.toDoubleOrNull()
        if (input == null) return state.copy(result = "输入无效")

        val result = if (state.category == UnitCategory.Temperature) {
            convertTemperature(input, state.fromUnit, state.toUnit)
        } else {
            val options = unitsFor(state.category, state.currencyRate)
            val from = options.firstOrNull { it.name == state.fromUnit } ?: options.first()
            val to = options.firstOrNull { it.name == state.toUnit } ?: options.getOrElse(1) { options.first() }
            input * from.factorToBase / to.factorToBase
        }
        return state.copy(result = format(result))
    }

    private fun convertTemperature(input: Double, from: String, to: String): Double {
        val celsius = when (from) {
            "华氏度" -> (input - 32.0) * 5.0 / 9.0
            "开尔文" -> input - 273.15
            else -> input
        }
        return when (to) {
            "华氏度" -> celsius * 9.0 / 5.0 + 32.0
            "开尔文" -> celsius + 273.15
            else -> celsius
        }
    }

    private fun format(value: Double): String {
        if (abs(value) < 1e-12) return "0"
        return calculatorEngine.format(value)
    }
}
