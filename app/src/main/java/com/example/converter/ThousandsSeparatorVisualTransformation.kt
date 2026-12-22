package com.example.converter

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Formats plain ASCII numeric input (e.g. "15000.5") with thousands separators ("15,000.5")
 * strictly at render time so editing, cursor navigation, and decimal input stay glitch-free.
 */
class ThousandsSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formatted = CurrencyMath.formatWithThousands(original)
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, original.length)
                val dotIndex = original.indexOf('.')
                val intLength = if (dotIndex >= 0) dotIndex else original.length

                if (safeOffset <= 0) return 0
                if (dotIndex >= 0 && safeOffset > dotIndex) {
                    val totalCommas = countCommasBeforeIndex(intLength, intLength)
                    return (safeOffset + totalCommas).coerceIn(0, formatted.length)
                }

                val commasBefore = countCommasBeforeIndex(safeOffset, intLength)
                return (safeOffset + commasBefore).coerceIn(0, formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, formatted.length)
                var commasSeen = 0
                for (i in 0 until safeOffset) {
                    if (formatted[i] == ',') {
                        commasSeen++
                    }
                }
                return (safeOffset - commasSeen).coerceIn(0, original.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }

    private fun countCommasBeforeIndex(originalIndex: Int, intLength: Int): Int {
        if (intLength <= 3 || originalIndex <= 0) return 0
        var commas = 0
        for (i in 0 until originalIndex) {
            val remaining = intLength - i - 1
            if (remaining > 0 && remaining % 3 == 0) {
                commas++
            }
        }
        return commas
    }
}
