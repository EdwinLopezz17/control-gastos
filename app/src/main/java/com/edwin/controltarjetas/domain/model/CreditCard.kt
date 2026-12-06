package com.edwin.controltarjetas.domain.model

data class CreditCard(
    val id: Long = 0,
    val alias: String,
    val bank: String,
    val lastDigits: String,
    val creditLimit: Double,
    val statementDay: Int,
    val paymentDueDay: Int,
    val requiresMonthlyUse: Boolean,
    val reminderDaysBefore: Int,
)
