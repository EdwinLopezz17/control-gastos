package com.edwin.controltarjetas.domain.model

import java.time.LocalDate

data class Expense(
    val id: String = newId(),
    val cardId: String? = null,
    val amount: Double,
    val description: String,
    val date: LocalDate,
    val kind: ExpenseKind = ExpenseKind.OTRO,
    val category: String = "",
    val subcategory: String = "",
)
