package com.edwin.controltarjetas.domain

import com.edwin.controltarjetas.domain.model.CardMonthStatus
import com.edwin.controltarjetas.domain.model.CardOverview
import com.edwin.controltarjetas.domain.model.CreditCard
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CardOverviewTest {

    private val card = CreditCard(
        id = "card-1",
        alias = "Visa",
        bank = "BCP",
        lastDigits = "1234",
        creditLimit = 1000.0,
        statementDay = 20,
        paymentDueDay = 5,
        requiresMonthlyUse = true,
        reminderDaysBefore = 3,
    )

    private fun overview(markedAsUsed: Boolean, spent: Double) = CardOverview(
        card = card,
        status = CardMonthStatus(card.id, YearMonth.of(2026, 12), markedAsUsed = markedAsUsed),
        spentThisMonth = spent,
        nextStatementDate = LocalDate.of(2026, 12, 20),
        nextPaymentDate = LocalDate.of(2027, 1, 5),
    )

    @Test
    fun registeringExpensesDoesNotMarkCardAsUsed() {
        assertFalse(overview(markedAsUsed = false, spent = 250.0).usedThisMonth)
    }

    @Test
    fun onlyTheUserMarksCardAsUsed() {
        assertTrue(overview(markedAsUsed = true, spent = 0.0).usedThisMonth)
    }
}
