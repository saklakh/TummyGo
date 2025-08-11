package com.shaikhaklakh.tummygo.utils

import android.icu.util.Currency
import java.text.NumberFormat

object StringUtils {
    fun formatCurrency(value: Double): String
    {
        val currencyFormatter = NumberFormat.getCurrencyInstance()
        currencyFormatter.currency = java.util.Currency.getInstance("INR")
        return currencyFormatter.format(value)
    }
}