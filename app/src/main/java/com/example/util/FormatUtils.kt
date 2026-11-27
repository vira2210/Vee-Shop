package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val indoLocale = Locale.forLanguageTag("id-ID")

fun formatRupiah(amount: Long): String {
    val isNegative = amount < 0
    val formatted = NumberFormat.getNumberInstance(indoLocale).format(abs(amount))
    return "${if (isNegative) "- " else ""}Rp. $formatted"
}

fun formatStockWithCarton(totalPcs: Int, packSize: Int, totalCarton: Int? = null): String {
    val pcs = totalPcs.coerceAtLeast(0)
    if (totalCarton != null && totalCarton > 0) {
        return "$pcs pcs • $totalCarton ktn"
    }
    if (packSize > 1 && pcs >= packSize) {
        val cartons = pcs / packSize
        val remPcs = pcs % packSize
        return if (remPcs > 0) "$pcs pcs ($cartons ktn + $remPcs)" else "$pcs pcs ($cartons ktn)"
    }
    return "$pcs pcs"
}

fun todayIsoDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

fun nowIsoTimestamp(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    return sdf.format(Date())
}

fun formatDateIndo(dateStr: String): String {
    if (dateStr.isBlank()) return "-"
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(dateStr.take(10)) ?: return dateStr
        SimpleDateFormat("dd MMM yyyy", indoLocale).format(parsed)
    }.getOrDefault(dateStr)
}

fun formatDateTimeIndo(isoStr: String): String {
    if (isoStr.isBlank()) return "-"
    return runCatching {
        val clean = isoStr.replace("Z", "").take(19)
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        val parsed = parser.parse(clean) ?: return isoStr
        SimpleDateFormat("dd/MM/yyyy, HH:mm", indoLocale).format(parsed)
    }.getOrDefault(isoStr)
}

fun normalizeWaLocal(phone: String): String {
    val digits = phone.replace(Regex("[^0-9]"), "")
    return if (digits.startsWith("62")) "0" + digits.drop(2) else digits
}

fun normalizeWaInternational(phone: String): String {
    val digits = phone.replace(Regex("[^0-9]"), "")
    return when {
        digits.startsWith("0") -> "62" + digits.drop(1)
        digits.startsWith("62") -> digits
        else -> digits
    }
}

fun isDateInPeriod(dateStr: String, period: com.example.model.FinancePeriod): Boolean {
    if (period == com.example.model.FinancePeriod.ALL) return true
    val cleanDate = dateStr.take(10)
    val today = todayIsoDate()
    if (period == com.example.model.FinancePeriod.TODAY) {
        return cleanDate == today
    }
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val logDate = parser.parse(cleanDate) ?: return true
        val logCal = Calendar.getInstance().apply { time = logDate }
        val nowCal = Calendar.getInstance()
        when (period) {
            com.example.model.FinancePeriod.WEEK -> {
                val weekAgo = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -7)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                !logCal.before(weekAgo)
            }
            com.example.model.FinancePeriod.MONTH -> {
                logCal.get(Calendar.MONTH) == nowCal.get(Calendar.MONTH) &&
                    logCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
            }
            com.example.model.FinancePeriod.YEAR -> {
                logCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
            }
            else -> true
        }
    }.getOrDefault(true)
}
