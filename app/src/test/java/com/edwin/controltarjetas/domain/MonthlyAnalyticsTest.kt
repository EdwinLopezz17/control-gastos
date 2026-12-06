package com.edwin.controltarjetas.domain

import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.domain.model.Income
import com.edwin.controltarjetas.domain.usecase.MonthlyAnalytics
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthlyAnalyticsTest {

    private val today = LocalDate.of(2026, 12, 10)
    private val december = YearMonth.of(2026, 12)
    private val november = YearMonth.of(2026, 11)

    private fun expense(amount: Double, date: LocalDate, kind: ExpenseKind = ExpenseKind.OTRO, category: String = "") =
        Expense(amount = amount, description = "", date = date, kind = kind, category = category)

    private val expenses = listOf(
        expense(100.0, LocalDate.of(2026, 12, 1), ExpenseKind.NECESIDAD, "Alimentación"),
        expense(50.0, LocalDate.of(2026, 12, 1), ExpenseKind.GUSTO, "Entretenimiento"),
        expense(30.0, LocalDate.of(2026, 12, 5), ExpenseKind.NECESIDAD, "Alimentación"),
        expense(300.0, LocalDate.of(2026, 11, 20), ExpenseKind.NECESIDAD, "Vivienda"),
    )
    private val incomes = listOf(
        Income(amount = 1000.0, source = "Sueldo", date = LocalDate.of(2026, 12, 1)),
        Income(amount = 200.0, source = "Sueldo", date = LocalDate.of(2026, 11, 1)),
    )

    @Test
    fun currentMonthAveragesOverAllDaysOfTheMonth() {
        val summary = MonthlyAnalytics.summarize(december, expenses, incomes)
        assertEquals(180.0, summary.totalSpent, 0.001)
        assertEquals(31, summary.daysCounted)
        assertEquals(180.0 / 31, summary.dailyAverage, 0.001)
        assertEquals(820.0, summary.saved, 0.001)
        assertEquals(0.82, summary.savingsRate!!, 0.001)
    }

    @Test
    fun pastMonthAveragesOverAllDaysAndCanBeNegative() {
        val summary = MonthlyAnalytics.summarize(november, expenses, incomes)
        assertEquals(10.0, summary.dailyAverage, 0.001)
        assertEquals(-100.0, summary.saved, 0.001)
    }

    @Test
    fun groupsByKindAndCategory() {
        val december = expenses.take(3)
        assertEquals(130.0, MonthlyAnalytics.byKind(december).getValue(ExpenseKind.NECESIDAD), 0.001)
        assertEquals("Alimentación", MonthlyAnalytics.byCategory(december, 5).first().category)
    }

    @Test
    fun foldsSmallCategoriesIntoRest() {
        val many = (1..6).map { expense(it.toDouble(), today, category = "C$it") }
        val result = MonthlyAnalytics.byCategory(many, 3)
        assertEquals(3, result.size)
        assertEquals(10.0, result.last().amount, 0.001)
    }

    @Test
    fun dailyTotalsCoverEveryDay() {
        val daily = MonthlyAnalytics.daily(december, expenses)
        assertEquals(31, daily.size)
        assertEquals(150.0, daily[0], 0.001)
    }

    @Test
    fun historyRunsFromCurrentMonthBackToFirstRecord() {
        val history = MonthlyAnalytics.history(expenses, incomes, today)
        assertEquals(listOf(december, november), history.map { it.month })
    }
}
