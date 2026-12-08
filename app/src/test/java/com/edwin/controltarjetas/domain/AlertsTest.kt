package com.edwin.controltarjetas.domain

import com.edwin.controltarjetas.domain.model.CardAlert
import com.edwin.controltarjetas.domain.model.CardMonthStatus
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.usecase.PaymentSchedule
import com.edwin.controltarjetas.domain.usecase.buildAlerts
import com.edwin.controltarjetas.domain.usecase.buildCardOverviews
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class AlertsTest {

    private val today = LocalDate.of(2026, 12, 7)

    private fun card(membershipMonth: Int? = 12, membershipDay: Int? = 10, membershipReminderDays: Int = 5) = CreditCard(
        id = "card-1",
        alias = "Visa",
        bank = "BCP",
        lastDigits = "1234",
        creditLimit = 1000.0,
        statementDay = 9,
        paymentDueDay = 28,
        requiresMonthlyUse = true,
        reminderDaysBefore = 3,
        membershipMonth = membershipMonth,
        membershipDay = membershipDay,
        membershipReminderDays = membershipReminderDays,
    )

    private fun alertsFor(card: CreditCard, used: Boolean = false, paid: Boolean = false, on: LocalDate = today) =
        buildAlerts(
            buildCardOverviews(
                listOf(card),
                emptyList(),
                listOf(CardMonthStatus(card.id, YearMonth.from(on), markedAsUsed = used, paid = paid)),
                on,
            ),
            on,
        )

    @Test
    fun membershipAlertsEvenWhenCardIsUsedAndPaid() {
        val alerts = alertsFor(card(), used = true, paid = true)
        assertEquals(listOf(CardAlert.MembershipFee::class), alerts.map { it::class })
        assertEquals(3L, alerts.single().daysLeft)
    }

    @Test
    fun membershipAlertsOnTheChargeDayItself() {
        val alerts = alertsFor(card(), used = true, paid = true, on = LocalDate.of(2026, 12, 10))
        assertEquals(0L, alerts.single { it is CardAlert.MembershipFee }.daysLeft)
    }

    @Test
    fun noMembershipAlertOutsideTheWindow() {
        assertTrue(alertsFor(card(membershipMonth = 12, membershipDay = 20), used = true, paid = true).isEmpty())
    }

    @Test
    fun usageAlertKeepsComingUntilMarkedAsUsed() {
        assertTrue(alertsFor(card(membershipMonth = null, membershipDay = null)).any { it is CardAlert.PendingUsage })
        assertTrue(alertsFor(card(membershipMonth = null, membershipDay = null), used = true).none { it is CardAlert.PendingUsage })
    }

    @Test
    fun membershipDateRollsToNextYearOnceItPassed() {
        assertEquals(LocalDate.of(2027, 3, 15), PaymentSchedule.nextAnnualOccurrence(3, 15, today))
        assertEquals(LocalDate.of(2026, 12, 7), PaymentSchedule.nextAnnualOccurrence(12, 7, today))
    }

    @Test
    fun leapDayMembershipFallsBackToEndOfFebruary() {
        assertEquals(LocalDate.of(2027, 2, 28), PaymentSchedule.nextAnnualOccurrence(2, 29, today))
    }
}
