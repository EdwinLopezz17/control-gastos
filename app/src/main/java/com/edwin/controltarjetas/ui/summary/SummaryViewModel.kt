package com.edwin.controltarjetas.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.domain.model.Income
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import com.edwin.controltarjetas.domain.repository.IncomeRepository
import com.edwin.controltarjetas.domain.usecase.MonthSummary
import com.edwin.controltarjetas.domain.usecase.MonthlyAnalytics
import com.edwin.controltarjetas.ui.common.MonthNavigation
import com.edwin.controltarjetas.ui.common.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class SummaryUiState(
    val month: YearMonth = YearMonth.now(),
    val summary: MonthSummary? = null,
    val incomes: List<Income> = emptyList(),
    val history: List<MonthSummary> = emptyList(),
)

class SummaryViewModel(
    expenseRepository: ExpenseRepository,
    private val incomeRepository: IncomeRepository,
) : ViewModel() {

    private val months = MonthNavigation()

    val uiState: StateFlow<SummaryUiState> = combine(
        expenseRepository.observeAll(),
        incomeRepository.observeAll(),
        months.month,
    ) { expenses, incomes, month ->
        val today = LocalDate.now()
        SummaryUiState(
            month = month,
            summary = MonthlyAnalytics.summarize(month, expenses, incomes, today),
            incomes = incomes.filter { YearMonth.from(it.date) == month },
            history = MonthlyAnalytics.history(expenses, incomes, today),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SummaryUiState())

    fun previousMonth() = months.previous()
    fun nextMonth() = months.next()
    fun selectMonth(month: YearMonth) = months.select(month)

    fun addIncome(amount: Double, source: String, date: LocalDate) = viewModelScope.launch {
        incomeRepository.add(Income(amount = amount, source = source, date = date))
    }

    fun deleteIncome(income: Income) = viewModelScope.launch { incomeRepository.delete(income) }

    fun restoreIncome(income: Income) = viewModelScope.launch { incomeRepository.add(income) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                SummaryViewModel(container.expenseRepository, container.incomeRepository)
            }
        }
    }
}
