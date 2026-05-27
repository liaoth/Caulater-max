package com.local.win11calculator.engine

import com.local.win11calculator.model.AngleUnit
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

class CalculatorEngine {
    fun evaluate(expression: String, angleUnit: AngleUnit = AngleUnit.Degree): CalculationResult {
        val normalized = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .trim()

        if (normalized.isBlank()) {
            return CalculationResult("0", "0")
        }

        val value = ExpressionParser(normalized, angleUnit).parse()
        if (!value.isFinite()) error("结果超出范围")
        return CalculationResult(format(value), normalized)
    }

    fun applyUnary(function: String, display: String, angleUnit: AngleUnit): CalculationResult {
        val value = display.toDoubleOrNull() ?: error("当前值无效")
        val result = when (function) {
            "square" -> value * value
            "sqrt" -> {
                require(value >= 0.0) { "负数不能开方" }
                sqrt(value)
            }
            "reciprocal" -> {
                require(value != 0.0) { "不能除以零" }
                1.0 / value
            }
            "sin" -> sin(toRadiansIfNeeded(value, angleUnit))
            "cos" -> cos(toRadiansIfNeeded(value, angleUnit))
            "tan" -> tan(toRadiansIfNeeded(value, angleUnit))
            "log" -> {
                require(value > 0.0) { "对数输入必须大于零" }
                log10(value)
            }
            "ln" -> {
                require(value > 0.0) { "对数输入必须大于零" }
                ln(value)
            }
            "factorial" -> factorial(value)
            else -> error("不支持的函数")
        }
        if (!result.isFinite()) error("结果超出范围")
        return CalculationResult(format(result), "$function($display)")
    }

    fun format(value: Double): String {
        if (abs(value) < 1e-12) return "0"
        if (abs(value - value.toLong()) < 1e-10 && abs(value) < Long.MAX_VALUE) {
            return value.toLong().toString()
        }
        return "%.${12}g".format(java.util.Locale.US, value)
            .replace(Regex("0+$"), "")
            .replace(Regex("\\.$"), "")
    }

    private fun toRadiansIfNeeded(value: Double, angleUnit: AngleUnit): Double {
        return if (angleUnit == AngleUnit.Degree) value * PI / 180.0 else value
    }

    private fun factorial(value: Double): Double {
        require(value >= 0.0 && value % 1.0 == 0.0 && value <= 170.0) { "阶乘只支持 0 到 170 的整数" }
        var result = 1.0
        for (i in 2..value.toInt()) result *= i
        return result
    }

    private inner class ExpressionParser(
        private val source: String,
        private val angleUnit: AngleUnit
    ) {
        private var index = 0

        fun parse(): Double {
            val value = parseExpression()
            skipSpaces()
            require(index == source.length) { "表达式无效" }
            return value
        }

        private fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                skipSpaces()
                value = when {
                    match('+') -> value + parseTerm()
                    match('-') -> value - parseTerm()
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parsePower()
            while (true) {
                skipSpaces()
                value = when {
                    match('*') -> value * parsePower()
                    match('/') -> {
                        val divisor = parsePower()
                        require(divisor != 0.0) { "不能除以零" }
                        value / divisor
                    }
                    else -> return value
                }
            }
        }

        private fun parsePower(): Double {
            var value = parseUnary()
            skipSpaces()
            if (match('^')) {
                value = value.pow(parsePower())
            }
            return value
        }

        private fun parseUnary(): Double {
            skipSpaces()
            return when {
                match('+') -> parseUnary()
                match('-') -> -parseUnary()
                else -> parsePostfix()
            }
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                skipSpaces()
                value = if (match('!')) factorial(value) else return value
            }
        }

        private fun parsePrimary(): Double {
            skipSpaces()
            if (match('(')) {
                val value = parseExpression()
                require(match(')')) { "缺少右括号" }
                return value
            }
            if (peek()?.isLetter() == true || peek() == 'π') {
                val name = parseIdentifier()
                return when (name.lowercase()) {
                    "pi", "π" -> PI
                    "e" -> E
                    "sin" -> sin(toRadiansIfNeeded(parseFunctionArgument(), angleUnit))
                    "cos" -> cos(toRadiansIfNeeded(parseFunctionArgument(), angleUnit))
                    "tan" -> tan(toRadiansIfNeeded(parseFunctionArgument(), angleUnit))
                    "sqrt" -> {
                        val value = parseFunctionArgument()
                        require(value >= 0.0) { "负数不能开方" }
                        sqrt(value)
                    }
                    "log" -> {
                        val value = parseFunctionArgument()
                        require(value > 0.0) { "对数输入必须大于零" }
                        log10(value)
                    }
                    "ln" -> {
                        val value = parseFunctionArgument()
                        require(value > 0.0) { "对数输入必须大于零" }
                        ln(value)
                    }
                    else -> error("未知标识符 $name")
                }
            }
            return parseNumber()
        }

        private fun parseFunctionArgument(): Double {
            skipSpaces()
            require(match('(')) { "函数缺少左括号" }
            val value = parseExpression()
            require(match(')')) { "函数缺少右括号" }
            return value
        }

        private fun parseNumber(): Double {
            skipSpaces()
            val start = index
            var hasDot = false
            while (index < source.length) {
                val char = source[index]
                when {
                    char.isDigit() -> index++
                    char == '.' && !hasDot -> {
                        hasDot = true
                        index++
                    }
                    else -> break
                }
            }
            require(index > start) { "需要数字" }
            return source.substring(start, index).toDouble()
        }

        private fun parseIdentifier(): String {
            val start = index
            while (index < source.length && (source[index].isLetter() || source[index] == 'π')) {
                index++
            }
            return source.substring(start, index)
        }

        private fun skipSpaces() {
            while (index < source.length && source[index].isWhitespace()) index++
        }

        private fun match(char: Char): Boolean {
            skipSpaces()
            return if (index < source.length && source[index] == char) {
                index++
                true
            } else {
                false
            }
        }

        private fun peek(): Char? {
            skipSpaces()
            return source.getOrNull(index)
        }
    }
}

data class CalculationResult(
    val display: String,
    val normalizedExpression: String
)
