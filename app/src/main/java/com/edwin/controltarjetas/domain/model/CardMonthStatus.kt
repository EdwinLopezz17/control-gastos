package com.edwin.controltarjetas.domain.model

import java.time.YearMonth

data class CardMonthStatus(
    val cardId: String,
    val month: YearMonth,
    val markedAsUsed: Boolean = false,
    val paid: Boolean = false,
)
