package com.example.ui.components

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {

    fun format(amount: Double, symbol: String = "₹"): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        val formatter = DecimalFormat("#,##0.00", symbols)
        return "$symbol ${formatter.format(amount)}"
    }

    fun formatCompact(amount: Double, symbol: String = "₹"): String {
        return when {
            amount >= 10000000 -> "$symbol ${(amount / 10000000).formatDec(2)} Cr"
            amount >= 100000 -> "$symbol ${(amount / 100000).formatDec(2)} L"
            amount >= 1000 -> "$symbol ${(amount / 1000).formatDec(1)} k"
            else -> format(amount, symbol)
        }
    }

    private fun Double.formatDec(digits: Int): String {
        return String.format(Locale.US, "%.${digits}f", this)
    }
}
