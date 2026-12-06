package com.edwin.controltarjetas.domain.usecase

import com.edwin.controltarjetas.domain.model.CardAlert
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.repository.CardStatusRepository
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

class GetPendingAlertsUseCase(
    private val cards: CardRepository,
    private val expenses: ExpenseRepository,
    private val statuses: CardStatusRepository,
) {
    suspend operator fun invoke(today: LocalDate = LocalDate.now()): List<CardAlert> {
        val month = YearMonth.from(today)
        val overviews = buildCardOverviews(
            cards.getCards(),
            expenses.getInMonth(month),
            statuses.getMonth(month),
            today,
        )
        return overviews.flatMap { overview ->
            val card = overview.card
            val daysToStatement = ChronoUnit.DAYS.between(today, overview.nextStatementDate)
            val daysToPayment = ChronoUnit.DAYS.between(today, overview.nextPaymentDate)
            buildList {
                if (card.requiresMonthlyUse && !overview.usedThisMonth && daysToStatement <= card.reminderDaysBefore) {
                    add(CardAlert.PendingUsage(card, daysToStatement))
                }
                if (!overview.status.paid && daysToPayment <= card.reminderDaysBefore) {
                    add(CardAlert.PaymentDue(card, daysToPayment))
                }
            }
        }
    }
}
