package com.example.mybitcoinproject.ui.formatting

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val decimalSymbols = DecimalFormatSymbols(Locale.US).apply {
    decimalSeparator = '.'
    groupingSeparator = ' '
}

private val priceFormat = DecimalFormat("#,##0.00", decimalSymbols)
private val amountFormat = DecimalFormat("#,##0.########", decimalSymbols)

fun formatMoney(value: Double): String = priceFormat.format(value)

fun parseBtcAmount(input: String): Double? =
    input.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()

fun formatBtc(value: Double): String = amountFormat.format(value)

