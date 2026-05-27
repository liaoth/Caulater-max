package com.local.win11calculator.engine

import com.local.win11calculator.model.DateCalculationState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

class DateCalculationEngine {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun calculateDifference(start: LocalDate, end: LocalDate): String {
        val days = ChronoUnit.DAYS.between(start, end)
        val weeks = abs(days) / 7
        val remainder = abs(days) % 7
        val direction = if (days >= 0) "相差" else "早于"
        return if (weeks > 0) {
            "$direction ${abs(days)} 天（$weeks 周 $remainder 天）"
        } else {
            "$direction ${abs(days)} 天"
        }
    }

    fun calculateOffset(start: LocalDate, daysText: String): String {
        val days = daysText.toLongOrNull() ?: return "天数无效"
        val target = start.plusDays(days)
        val label = if (days >= 0) "${days} 天后" else "${abs(days)} 天前"
        return "$label：${target.format(formatter)}"
    }

    fun calculate(state: DateCalculationState): DateCalculationState {
        return state.copy(
            differenceText = calculateDifference(state.startDate, state.endDate),
            offsetResultText = calculateOffset(state.startDate, state.offsetDays)
        )
    }
}
