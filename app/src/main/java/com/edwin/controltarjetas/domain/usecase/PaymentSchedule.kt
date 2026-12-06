package com.edwin.controltarjetas.domain.usecase

import java.time.LocalDate
import java.time.YearMonth

object PaymentSchedule {

    fun nextOccurrence(dayOfMonth: Int, from: LocalDate): LocalDate {
        val thisMonth = dateInMonth(YearMonth.from(from), dayOfMonth)
        return if (!thisMonth.isBefore(from)) thisMonth
        else dateInMonth(YearMonth.from(from).plusMonths(1), dayOfMonth)
    }

    private fun dateInMonth(month: YearMonth, dayOfMonth: Int): LocalDate =
        month.atDay(dayOfMonth.coerceIn(1, month.lengthOfMonth()))
}
