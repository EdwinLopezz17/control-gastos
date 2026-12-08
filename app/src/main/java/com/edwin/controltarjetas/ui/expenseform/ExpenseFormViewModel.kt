package com.edwin.controltarjetas.ui.expenseform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.model.ExpenseCatalog
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.domain.model.newId
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.repository.CategoryRepository
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import com.edwin.controltarjetas.ui.common.appContainer
import com.edwin.controltarjetas.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ExpenseFormState(
    val amount: String = "",
    val kind: ExpenseKind = ExpenseKind.NECESIDAD,
    val category: String = "",
    val subcategory: String = "",
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val cardId: String? = null,
    val done: Boolean = false,
) {
    val parsedAmount: Double? get() = amount.replace(',', '.').toDoubleOrNull()
    val isValid: Boolean get() = (parsedAmount ?: 0.0) > 0 && category.isNotBlank()
}

class ExpenseFormViewModel(
    savedStateHandle: SavedStateHandle,
    cardRepository: CardRepository,
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val expenseId: String = savedStateHandle.get<String>(Routes.ARG_EXPENSE_ID) ?: Routes.NONE
    private val presetCardId: String? = savedStateHandle.get<String>(Routes.ARG_CARD_ID)?.takeIf { it != Routes.NONE }

    private val _state = MutableStateFlow(ExpenseFormState(cardId = presetCardId))
    val state: StateFlow<ExpenseFormState> = _state.asStateFlow()

    val cards: StateFlow<List<CreditCard>> = cardRepository.observeCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customCategories: StateFlow<List<String>> = categoryRepository.observeCustom()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val isEditing: Boolean get() = expenseId != Routes.NONE

    init {
        if (isEditing) viewModelScope.launch {
            expenseRepository.get(expenseId)?.let { expense ->
                _state.value = ExpenseFormState(
                    amount = expense.amount.toBigDecimal().stripTrailingZeros().toPlainString(),
                    kind = expense.kind,
                    category = expense.category,
                    subcategory = expense.subcategory,
                    description = expense.description,
                    date = expense.date,
                    cardId = expense.cardId,
                )
            }
        }
    }

    fun update(transform: (ExpenseFormState) -> ExpenseFormState) = _state.update(transform)

    fun selectCategory(category: String) = _state.update {
        if (it.category == category) it else it.copy(category = category, subcategory = "")
    }

    fun categoryNameError(name: String): String? {
        val trimmed = name.trim()
        val existing = ExpenseCatalog.categories.keys + customCategories.value
        return when {
            trimmed.isEmpty() -> "Escribe un nombre"
            trimmed.length > 30 -> "Máximo 30 caracteres"
            existing.any { it.equals(trimmed, ignoreCase = true) } -> "Esa categoría ya existe"
            else -> null
        }
    }

    fun addCategory(name: String) {
        val trimmed = name.trim()
        if (categoryNameError(trimmed) != null) return
        viewModelScope.launch {
            categoryRepository.add(trimmed)
            selectCategory(trimmed)
        }
    }

    fun deleteCategory(name: String) = viewModelScope.launch {
        categoryRepository.delete(name)
        _state.update { if (it.category == name) it.copy(category = "", subcategory = "") else it }
    }

    fun save() {
        val form = _state.value
        val amount = form.parsedAmount ?: return
        if (!form.isValid) return
        viewModelScope.launch {
            val expense = Expense(
                id = if (isEditing) expenseId else newId(),
                cardId = form.cardId,
                amount = amount,
                description = form.description.trim(),
                date = form.date,
                kind = form.kind,
                category = form.category.trim(),
                subcategory = form.subcategory.trim(),
            )
            expenseRepository.save(expense)
            _state.update { it.copy(done = true) }
        }
    }

    fun delete() = viewModelScope.launch {
        expenseRepository.get(expenseId)?.let { expenseRepository.delete(it) }
        _state.update { it.copy(done = true) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ExpenseFormViewModel(
                    createSavedStateHandle(),
                    container.cardRepository,
                    container.expenseRepository,
                    container.categoryRepository,
                )
            }
        }
    }
}
