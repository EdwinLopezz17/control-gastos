package com.edwin.controltarjetas.domain.model

sealed interface CardAlert {
    val card: CreditCard
    val daysLeft: Long

    data class PendingUsage(override val card: CreditCard, override val daysLeft: Long) : CardAlert
    data class PaymentDue(override val card: CreditCard, override val daysLeft: Long) : CardAlert
}
