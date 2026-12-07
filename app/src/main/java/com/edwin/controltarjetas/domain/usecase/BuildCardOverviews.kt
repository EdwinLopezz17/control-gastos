package com.edwin.controltarjetas.domain.usecase

import com.edwin.controltarjetas.domain.model.CardMonthStatus
import com.edwin.controltarjetas.domain.model.CardOverview
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.model.Expense
import java.time.LocalDate
import java.time.YearMonth

fun buildCardOverviews(
    cards: List<CreditCard>,
    monthExpenses: List<Expense>,
    statuses: List<CardMonthStatus>,
    today: LocalDate,
): List<CardOverview> {
    val month = YearMonth.from(today)
    val spentByCard = monthExpenses.groupBy { it.cardId }.mapValues { (_, list) -> list.sumOf { it.amount } }
    val statusByCard = statuses.associateBy { it.cardId }
    return cards.map { card ->
        CardOverview(
            card = card,
            status = statusByCard[card.id] ?: CardMonthStatus(card.id, month),
            spentThisMonth = spentByCard[card.id] ?: 0.0,
            nextStatementDate = PaymentSchedule.nextOccurrence(card.statementDay, today),
            nextPaymentDate = PaymentSchedule.nextOccurrence(card.paymentDueDay, today),
            nextMembershipDate = card.membershipDate(today),
        )
    }
}

fun CreditCard.membershipDate(today: LocalDate): LocalDate? {
    val month = membershipMonth ?: return null
    val day = membershipDay ?: return null
    return PaymentSchedule.nextAnnualOccurrence(month, day, today)
}
