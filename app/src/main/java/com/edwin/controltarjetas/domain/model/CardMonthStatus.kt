package com.edwin.controltarjetas.domain.model

import java.time.YearMonth

data class CardMonthStatus(
    val cardId: Long,
    val month: YearMonth,
    val markedAsUsed: Boolean = false,
    val paid: Boolean = false,
)
