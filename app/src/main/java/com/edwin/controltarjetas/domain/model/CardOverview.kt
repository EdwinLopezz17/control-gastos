package com.edwin.controltarjetas.domain.model

import java.time.LocalDate

data class CardOverview(
    val card: CreditCard,
    val status: CardMonthStatus,
    val spentThisMonth: Double,
    val nextStatementDate: LocalDate,
    val nextPaymentDate: LocalDate,
    val nextMembershipDate: LocalDate? = null,
) {
    val usedThisMonth: Boolean get() = status.markedAsUsed
    val availableCredit: Double get() = card.creditLimit - spentThisMonth
}
