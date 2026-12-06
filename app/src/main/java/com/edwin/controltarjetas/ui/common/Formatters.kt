package com.edwin.controltarjetas.ui.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

val AppLocale: Locale = Locale.forLanguageTag("es-PE")

const val CURRENCY_SYMBOL = "S/"

private val currencyFormat = NumberFormat.getCurrencyInstance(AppLocale)
private val dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", AppLocale)
private val dayMonthFormat = DateTimeFormatter.ofPattern("d MMM", AppLocale)
private val monthYearFormat = DateTimeFormatter.ofPattern("MMMM yyyy", AppLocale)

fun Double.asMoney(): String = currencyFormat.format(this)

fun LocalDate.asShortDate(): String = format(dateFormat)

fun LocalDate.asDayMonth(): String = format(dayMonthFormat).replace(".", "")

fun YearMonth.asMonthTitle(): String = format(monthYearFormat).replaceFirstChar { it.titlecase() }

fun LocalDate.daysFrom(today: LocalDate): Long = ChronoUnit.DAYS.between(today, this)

fun Long.asRelativeDays(): String = when (this) {
    0L -> "hoy"
    1L -> "mañana"
    else -> "en $this días"
}

private val weekdayFormat = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", AppLocale)

fun LocalDate.asDayLabel(today: LocalDate = LocalDate.now()): String = when (this) {
    today -> "Hoy"
    today.minusDays(1) -> "Ayer"
    else -> format(weekdayFormat)
}

fun Double.asPercent(): String = "${(this * 100).toInt()}%"
