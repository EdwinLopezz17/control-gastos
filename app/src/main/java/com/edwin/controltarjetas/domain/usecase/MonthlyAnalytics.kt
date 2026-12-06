package com.edwin.controltarjetas.domain.usecase

import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.model.ExpenseCatalog
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.domain.model.Income
import java.time.LocalDate
import java.time.YearMonth

data class MonthSummary(
    val month: YearMonth,
    val totalSpent: Double,
    val totalIncome: Double,
    val daysCounted: Int,
    val expenseCount: Int,
) {
    val saved: Double get() = totalIncome - totalSpent
    val dailyAverage: Double get() = if (daysCounted == 0) 0.0 else totalSpent / daysCounted
    val savingsRate: Double? get() = if (totalIncome > 0) saved / totalIncome else null
}

data class CategoryTotal(val category: String, val amount: Double)

object MonthlyAnalytics {

    fun daysCounted(month: YearMonth, today: LocalDate): Int {
        val current = YearMonth.from(today)
        return when {
            month.isAfter(current) -> 0
            month == current -> today.dayOfMonth
            else -> month.lengthOfMonth()
        }
    }

    fun summarize(month: YearMonth, expenses: List<Expense>, incomes: List<Income>, today: LocalDate): MonthSummary {
        val monthExpenses = expenses.inMonth(month)
        return MonthSummary(
            month = month,
            totalSpent = monthExpenses.sumOf { it.amount },
            totalIncome = incomes.filter { YearMonth.from(it.date) == month }.sumOf { it.amount },
            daysCounted = daysCounted(month, today),
            expenseCount = monthExpenses.size,
        )
    }

    fun byKind(expenses: List<Expense>): Map<ExpenseKind, Double> =
        ExpenseKind.entries.associateWith { kind -> expenses.filter { it.kind == kind }.sumOf { it.amount } }

    fun byCategory(expenses: List<Expense>, limit: Int): List<CategoryTotal> {
        val sorted = expenses
            .groupBy { it.category.ifBlank { ExpenseCatalog.UNCATEGORIZED } }
            .map { (category, list) -> CategoryTotal(category, list.sumOf { it.amount }) }
            .sortedByDescending { it.amount }
        if (sorted.size <= limit) return sorted
        val rest = sorted.drop(limit - 1).sumOf { it.amount }
        return sorted.take(limit - 1) + CategoryTotal("Resto", rest)
    }

    fun daily(month: YearMonth, expenses: List<Expense>): List<Double> {
        val totals = DoubleArray(month.lengthOfMonth())
        expenses.inMonth(month).forEach { totals[it.date.dayOfMonth - 1] += it.amount }
        return totals.toList()
    }

    fun trailingMonths(endMonth: YearMonth, count: Int, expenses: List<Expense>, incomes: List<Income>, today: LocalDate): List<MonthSummary> =
        (count - 1 downTo 0).map { summarize(endMonth.minusMonths(it.toLong()), expenses, incomes, today) }

    fun history(expenses: List<Expense>, incomes: List<Income>, today: LocalDate): List<MonthSummary> {
        val current = YearMonth.from(today)
        val earliest = (expenses.map { it.date } + incomes.map { it.date }).minOrNull()?.let(YearMonth::from) ?: current
        val months = generateSequence(current) { it.minusMonths(1) }.takeWhile { !it.isBefore(earliest) }
        return months.map { summarize(it, expenses, incomes, today) }.toList()
    }

    private fun List<Expense>.inMonth(month: YearMonth) = filter { YearMonth.from(it.date) == month }
}
