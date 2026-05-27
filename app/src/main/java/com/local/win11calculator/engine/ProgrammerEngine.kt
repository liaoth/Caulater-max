package com.local.win11calculator.engine

import com.local.win11calculator.model.BinaryOperator
import com.local.win11calculator.model.ProgrammerBase
import com.local.win11calculator.model.ProgrammerState
import com.local.win11calculator.model.ProgrammerWordSize
import java.util.Locale

class ProgrammerEngine {
    fun digitAllowed(digit: Char, base: ProgrammerBase): Boolean {
        val value = digit.uppercaseChar().digitToIntOrNull(16) ?: return false
        return value < base.radix
    }

    fun appendDigit(state: ProgrammerState, digit: Char): ProgrammerState {
        if (!digitAllowed(digit, state.base)) return state
        val text = if (state.inputText == "0") digit.uppercaseChar().toString() else state.inputText + digit.uppercaseChar()
        val parsed = parse(text, state.base)
        return state.copy(
            inputText = formatValue(parsed, state.base, state.wordSize),
            value = normalize(parsed, state.wordSize)
        )
    }

    fun backspace(state: ProgrammerState): ProgrammerState {
        val text = state.inputText.dropLast(1).ifBlank { "0" }
        val parsed = parse(text, state.base)
        return state.copy(inputText = text, value = normalize(parsed, state.wordSize))
    }

    fun setBase(state: ProgrammerState, base: ProgrammerBase): ProgrammerState {
        val normalized = normalize(state.value, state.wordSize)
        return state.copy(base = base, inputText = formatValue(normalized, base, state.wordSize), value = normalized)
    }

    fun setWordSize(state: ProgrammerState, wordSize: ProgrammerWordSize): ProgrammerState {
        val normalized = normalize(state.value, wordSize)
        return state.copy(
            wordSize = wordSize,
            value = normalized,
            inputText = formatValue(normalized, state.base, wordSize)
        )
    }

    fun beginOperation(state: ProgrammerState, operator: BinaryOperator): ProgrammerState {
        return state.copy(
            accumulator = normalize(state.value, state.wordSize),
            pendingOperator = operator,
            inputText = "0",
            value = 0
        )
    }

    fun evaluate(state: ProgrammerState): ProgrammerState {
        val left = state.accumulator ?: return state
        val operator = state.pendingOperator ?: return state
        val right = normalize(state.value, state.wordSize)
        val result = when (operator) {
            BinaryOperator.And -> left and right
            BinaryOperator.Or -> left or right
            BinaryOperator.Xor -> left xor right
            BinaryOperator.Lsh -> left shl shiftCount(right, state.wordSize)
            BinaryOperator.Rsh -> left ushr shiftCount(right, state.wordSize)
        }
        val normalized = normalize(result, state.wordSize)
        return state.copy(
            value = normalized,
            inputText = formatValue(normalized, state.base, state.wordSize),
            accumulator = null,
            pendingOperator = null
        )
    }

    fun clear(state: ProgrammerState): ProgrammerState = ProgrammerState(base = state.base, wordSize = state.wordSize)

    fun formatAllBases(value: Long, wordSize: ProgrammerWordSize): Map<ProgrammerBase, String> {
        val normalized = normalize(value, wordSize)
        return ProgrammerBase.entries.associateWith { formatValue(normalized, it, wordSize) }
    }

    fun bitGroups(value: Long, wordSize: ProgrammerWordSize): List<String> {
        val binary = formatValue(value, ProgrammerBase.Bin, wordSize).padStart(wordSize.bits, '0')
        return binary.chunked(4)
    }

    fun parse(text: String, base: ProgrammerBase): Long {
        val clean = text.ifBlank { "0" }.replace("_", "")
        return java.lang.Long.parseUnsignedLong(clean, base.radix)
    }

    fun formatValue(value: Long, base: ProgrammerBase, wordSize: ProgrammerWordSize): String {
        val normalized = normalize(value, wordSize)
        val raw = java.lang.Long.toUnsignedString(normalized, base.radix)
            .uppercase(Locale.US)
        return when (base) {
            ProgrammerBase.Hex -> raw.padStart(wordSize.bits / 4, '0').trimStart('0').ifBlank { "0" }
            ProgrammerBase.Bin -> raw.padStart(wordSize.bits, '0').trimStart('0').ifBlank { "0" }
            else -> raw
        }
    }

    fun normalize(value: Long, wordSize: ProgrammerWordSize): Long {
        if (wordSize.bits == 64) return value
        val mask = (1L shl wordSize.bits) - 1L
        return value and mask
    }

    private fun shiftCount(value: Long, wordSize: ProgrammerWordSize): Int {
        return (value and 0x3f).toInt().coerceAtMost(wordSize.bits - 1)
    }
}
