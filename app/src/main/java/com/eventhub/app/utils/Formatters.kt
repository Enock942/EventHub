package com.eventhub.app.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {

    fun formatCurrency(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "KE"))
        formatter.minimumFractionDigits = 0
        formatter.maximumFractionDigits = 2
        return "KES ${formatter.format(amount)}"
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy • hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatPhoneNumber(phone: String): String {
        var clean = phone.replace("\\s+".toRegex(), "").replace("+", "")
        if (clean.startsWith("0")) {
            clean = "254" + clean.substring(1)
        }
        return if (clean.startsWith("254")) "+$clean" else clean
    }

    fun isValidKenyanPhone(phone: String): Boolean {
        val clean = phone.replace("\\s+".toRegex(), "").replace("+", "")
        return clean.matches(Regex("^(254|0)(7|1)[0-9]{8}$"))
    }
}
