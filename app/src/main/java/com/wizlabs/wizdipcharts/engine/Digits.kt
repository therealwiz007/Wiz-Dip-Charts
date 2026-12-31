package com.wizlabs.wizdipcharts.engine

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** Bengali, Marathi and Urdu locales format with their own digits, which toDouble() cannot read: the app shows 0-9 everywhere. */
fun String.latinDigits(): String {
    if (all { it.code < 128 }) return this
    val s = this
    return buildString(s.length) {
        for (c in s) append(
            when {
                c == '\u066B' -> '.'
                c.isDigit() -> '0' + Character.digit(c, 10)
                else -> c
            },
        )
    }
}

fun numberFormat(pattern: String): DecimalFormat = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
