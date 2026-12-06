package com.edwin.controltarjetas.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import com.edwin.controltarjetas.ui.common.MonthNavigation
import com.edwin.controltarjetas.ui.common.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class ExpenseItem(val expense: Expense, val paymentLabel: String)

data class DayGroup(val date: LocalDate, val items: List<ExpenseItem>) {
    val total: Double get() = items.sumOf { it.expense.amount }
}

data class ExpensesUiState(
    val month: YearMonth = YearMonth.now(),
    val filter: ExpenseKind? = null,
    val days: List<DayGroup> = emptyList(),
    val monthTotal: Double = 0.0,
    val count: Int = 0,
    val isLoading: Boolean = true,
)

class ExpensesViewModel(
    expenseRepository: ExpenseRepository,
    cardRepository: CardRepository,
) : ViewModel() {

    private val months = MonthNavigation()
    private val filter = MutableStateFlow<ExpenseKind?>(null)

    val uiState: StateFlow<ExpensesUiState> = combine(
        expenseRepository.observeAll(),
        cardRepository.observeCards(),
        months.month,
        filter,
    ) { expenses, cards, month, kind ->
        val cardNames = cards.associate { it.id to it.alias }
        val inMonth = expenses.filter { YearMonth.from(it.date) == month }
        val visible = inMonth.filter { kind == null || it.kind == kind }
        ExpensesUiState(
            month = month,
            filter = kind,
            days = visible
                .groupBy { it.date }
                .toSortedMap(compareByDescending { it })
                .map { (date, list) ->
                    DayGroup(date, list.map { ExpenseItem(it, it.cardId?.let(cardNames::get) ?: "Efectivo / débito") })
                },
            monthTotal = visible.sumOf { it.amount },
            count = visible.size,
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpensesUiState())

    fun previousMonth() = months.previous()
    fun nextMonth() = months.next()
    fun setFilter(kind: ExpenseKind?) {
        filter.value = kind
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ExpensesViewModel(container.expenseRepository, container.cardRepository)
            }
        }
    }
}
