package com.edwin.controltarjetas.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import com.edwin.controltarjetas.domain.repository.IncomeRepository
import com.edwin.controltarjetas.domain.usecase.CategoryTotal
import com.edwin.controltarjetas.domain.usecase.MonthSummary
import com.edwin.controltarjetas.domain.usecase.MonthlyAnalytics
import com.edwin.controltarjetas.ui.common.MonthNavigation
import com.edwin.controltarjetas.ui.common.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

private const val CATEGORY_LIMIT = 6
private const val TREND_MONTHS = 6

data class AnalyticsUiState(
    val month: YearMonth = YearMonth.now(),
    val summary: MonthSummary? = null,
    val byKind: Map<ExpenseKind, Double> = emptyMap(),
    val byCategory: List<CategoryTotal> = emptyList(),
    val daily: List<Double> = emptyList(),
    val trend: List<MonthSummary> = emptyList(),
) {
    val hasExpenses: Boolean get() = (summary?.totalSpent ?: 0.0) > 0
    val topDay: Pair<Int, Double>? get() = daily.withIndex().maxByOrNull { it.value }?.takeIf { it.value > 0 }?.let { it.index + 1 to it.value }
}

class AnalyticsViewModel(
    expenseRepository: ExpenseRepository,
    incomeRepository: IncomeRepository,
) : ViewModel() {

    private val months = MonthNavigation()

    val uiState: StateFlow<AnalyticsUiState> = combine(
        expenseRepository.observeAll(),
        incomeRepository.observeAll(),
        months.month,
    ) { expenses, incomes, month ->
        val today = LocalDate.now()
        val monthExpenses = expenses.filter { YearMonth.from(it.date) == month }
        AnalyticsUiState(
            month = month,
            summary = MonthlyAnalytics.summarize(month, expenses, incomes, today),
            byKind = MonthlyAnalytics.byKind(monthExpenses),
            byCategory = MonthlyAnalytics.byCategory(monthExpenses, CATEGORY_LIMIT),
            daily = MonthlyAnalytics.daily(month, expenses),
            trend = MonthlyAnalytics.trailingMonths(month, TREND_MONTHS, expenses, incomes, today),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsUiState())

    fun previousMonth() = months.previous()
    fun nextMonth() = months.next()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                AnalyticsViewModel(container.expenseRepository, container.incomeRepository)
            }
        }
    }
}
