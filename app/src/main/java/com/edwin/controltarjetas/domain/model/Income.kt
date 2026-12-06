package com.edwin.controltarjetas.domain.model

import java.time.LocalDate

data class Income(
    val id: Long = 0,
    val amount: Double,
    val source: String,
    val date: LocalDate,
)
