package com.edwin.controltarjetas.ui.carddetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import com.edwin.controltarjetas.ui.common.appContainer
import com.edwin.controltarjetas.ui.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class CardDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val cardRepository: CardRepository,
    private val expenseRepository: ExpenseRepository,
) : ViewModel() {

    private val cardId: String = checkNotNull(savedStateHandle.get<String>(Routes.ARG_CARD_ID))

    val card: StateFlow<CreditCard?> = cardRepository.observeCard(cardId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val expenses: StateFlow<List<Expense>> = expenseRepository.observeByCard(cardId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addExpense(amount: Double, description: String, date: LocalDate = LocalDate.now()) = viewModelScope.launch {
        expenseRepository.save(Expense(cardId = cardId, amount = amount, description = description, date = date))
    }

    fun deleteExpense(expense: Expense) = viewModelScope.launch { expenseRepository.delete(expense) }

    fun restoreExpense(expense: Expense) = viewModelScope.launch { expenseRepository.save(expense) }

    fun deleteCard(onDeleted: () -> Unit) = viewModelScope.launch {
        card.value?.let { cardRepository.delete(it) }
        onDeleted()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                CardDetailViewModel(createSavedStateHandle(), container.cardRepository, container.expenseRepository)
            }
        }
    }
}
