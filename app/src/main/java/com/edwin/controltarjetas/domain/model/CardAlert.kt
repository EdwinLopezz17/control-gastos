package com.edwin.controltarjetas.domain.model

import java.time.LocalDate

sealed interface CardAlert {
    val card: CreditCard
    val date: LocalDate
    val daysLeft: Long

    data class PendingUsage(override val card: CreditCard, override val date: LocalDate, override val daysLeft: Long) : CardAlert
    data class PaymentDue(override val card: CreditCard, override val date: LocalDate, override val daysLeft: Long) : CardAlert
    data class MembershipFee(override val card: CreditCard, override val date: LocalDate, override val daysLeft: Long) : CardAlert
}
