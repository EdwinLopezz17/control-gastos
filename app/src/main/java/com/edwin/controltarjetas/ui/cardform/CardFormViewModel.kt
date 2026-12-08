package com.edwin.controltarjetas.ui.cardform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.model.newId
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.usecase.membershipDate
import com.edwin.controltarjetas.ui.common.appContainer
import com.edwin.controltarjetas.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class CardFormState(
    val alias: String = "",
    val bank: String = "",
    val lastDigits: String = "",
    val creditLimit: String = "",
    val statementDay: String = "",
    val paymentDueDay: String = "",
    val requiresMonthlyUse: Boolean = true,
    val reminderDaysBefore: String = "3",
    val membershipDate: LocalDate? = null,
    val membershipReminderDays: String = CreditCard.DEFAULT_MEMBERSHIP_REMINDER_DAYS.toString(),
    val saved: Boolean = false,
) {
    val isValid: Boolean
        get() = alias.isNotBlank() &&
            statementDay.toIntOrNull() in 1..31 &&
            paymentDueDay.toIntOrNull() in 1..31 &&
            (reminderDaysBefore.toIntOrNull() ?: -1) >= 0 &&
            (membershipDate == null || (membershipReminderDays.toIntOrNull() ?: -1) >= 0)
}

class CardFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CardRepository,
) : ViewModel() {

    private val cardId: String = savedStateHandle.get<String>(Routes.ARG_CARD_ID) ?: Routes.NEW_CARD_ID

    private val _state = MutableStateFlow(CardFormState())
    val state: StateFlow<CardFormState> = _state.asStateFlow()

    val isEditing: Boolean get() = cardId != Routes.NEW_CARD_ID

    init {
        if (isEditing) viewModelScope.launch {
            repository.getCard(cardId)?.let { card ->
                _state.value = CardFormState(
                    alias = card.alias,
                    bank = card.bank,
                    lastDigits = card.lastDigits,
                    creditLimit = card.creditLimit.toString(),
                    statementDay = card.statementDay.toString(),
                    paymentDueDay = card.paymentDueDay.toString(),
                    requiresMonthlyUse = card.requiresMonthlyUse,
                    reminderDaysBefore = card.reminderDaysBefore.toString(),
                    membershipDate = card.membershipDate(LocalDate.now()),
                    membershipReminderDays = card.membershipReminderDays.toString(),
                )
            }
        }
    }

    fun update(transform: (CardFormState) -> CardFormState) = _state.update(transform)

    fun save() {
        val form = _state.value
        if (!form.isValid) return
        viewModelScope.launch {
            repository.save(
                CreditCard(
                    id = if (isEditing) cardId else newId(),
                    alias = form.alias.trim(),
                    bank = form.bank.trim(),
                    lastDigits = form.lastDigits.trim(),
                    creditLimit = form.creditLimit.toDoubleOrNull() ?: 0.0,
                    statementDay = form.statementDay.toInt(),
                    paymentDueDay = form.paymentDueDay.toInt(),
                    requiresMonthlyUse = form.requiresMonthlyUse,
                    reminderDaysBefore = form.reminderDaysBefore.toInt(),
                    membershipMonth = form.membershipDate?.monthValue,
                    membershipDay = form.membershipDate?.dayOfMonth,
                    membershipReminderDays = form.membershipReminderDays.toIntOrNull()
                        ?: CreditCard.DEFAULT_MEMBERSHIP_REMINDER_DAYS,
                ),
            )
            _state.update { it.copy(saved = true) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { CardFormViewModel(createSavedStateHandle(), appContainer().cardRepository) }
        }
    }
}
