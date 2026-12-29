package com.minevra.physics.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private val subMap = mapOf(
    '₀' to "0", '₁' to "1", '₂' to "2", '₃' to "3", '₄' to "4",
    '₅' to "5", '₆' to "6", '₇' to "7", '₈' to "8", '₉' to "9"
)

private val supMap = mapOf(
    '⁰' to "0", '¹' to "1", '²' to "2", '³' to "3", '⁴' to "4",
    '⁵' to "5", '⁶' to "6", '⁷' to "7", '⁸' to "8", '⁹' to "9",
    '⁻' to "-"
)

/**
 * Replaces rare Unicode math glyphs that often render as tofu squares on Android
 * system fonts, while keeping universally supported Greek and standard operators.
 */
fun sanitizeCanvasText(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        when (ch) {
            '₀' -> sb.append('0')
            '₁' -> sb.append('1')
            '₂' -> sb.append('2')
            '₃' -> sb.append('3')
            '⁴' -> sb.append("^4")
            '⁵' -> sb.append("^5")
            '⁶' -> sb.append("^6")
            '⁸' -> sb.append("^8")
            '⁻' -> sb.append('-')
            'ℏ' -> sb.append("h̄")
            '∮' -> sb.append("∫")
            '∓' -> sb.append("±")
            '⟨' -> sb.append('<')
            '⟩' -> sb.append('>')
            '⊥' -> sb.append("⊥")
            'ŷ' -> sb.append("y")
            'ẑ' -> sb.append("z")
            '\u0302' -> {} // combining circumflex
            '∝' -> sb.append("~")
            '∇' -> sb.append("div/grad")
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

/**
 * Builds a crisp Compose AnnotatedString with native BaselineShift subscripts and superscripts
 * so mathematical formulas and labels never show missing-glyph boxes on any Android font.
 */
fun formatMath(raw: String, baseFontSize: TextUnit = 14.sp): AnnotatedString {
    val scriptSize = (baseFontSize.value * 0.72f).sp
    val subStyle = SpanStyle(fontSize = scriptSize, baselineShift = BaselineShift.Subscript)
    val supStyle = SpanStyle(fontSize = scriptSize, baselineShift = BaselineShift.Superscript)

    return buildAnnotatedString {
        var i = 0
        while (i < raw.length) {
            val ch = raw[i]
            when {
                ch in subMap -> withStyle(subStyle) { append(subMap.getValue(ch)) }
                ch in supMap -> withStyle(supStyle) { append(supMap.getValue(ch)) }
                ch == 'ℏ' -> append("ħ")
                ch == '∮' -> append("∫")
                ch == '∓' -> append("±")
                ch == '⟨' -> append("<")
                ch == '⟩' -> append(">")
                ch == '⊥' -> withStyle(subStyle) { append("T") }
                ch == 'ŷ' -> append("y")
                ch == 'ẑ' -> append("z")
                ch == '\u0302' -> {} // strip combining hat
                ch == '∝' -> append(" ~ ")
                ch == '∇' -> append("Δ")
                else -> append(ch)
            }
            i++
        }
    }
}
