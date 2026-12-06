package com.edwin.controltarjetas.ui.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.time.YearMonth

class MonthNavigation(initial: YearMonth = YearMonth.now()) {
    val month = MutableStateFlow(initial)

    fun previous() = month.update { it.minusMonths(1) }

    fun next() = month.update { current -> current.plusMonths(1).takeIf { !it.isAfter(YearMonth.now()) } ?: current }

    fun select(target: YearMonth) {
        month.value = target
    }
}
