package com.edwin.controltarjetas.domain.model

import java.time.LocalDate

data class Income(
    val id: String = newId(),
    val amount: Double,
    val source: String,
    val date: LocalDate,
)
