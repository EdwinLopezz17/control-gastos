package com.edwin.controltarjetas.ui.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.edwin.controltarjetas.domain.model.CardOverview
import com.edwin.controltarjetas.domain.repository.CardStatusRepository
import com.edwin.controltarjetas.domain.usecase.ObserveCardOverviewsUseCase
import com.edwin.controltarjetas.ui.common.appContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class CardsUiState(
    val month: YearMonth = YearMonth.now(),
    val today: LocalDate = LocalDate.now(),
    val pending: List<CardOverview> = emptyList(),
    val consumed: List<CardOverview> = emptyList(),
    val optional: List<CardOverview> = emptyList(),
    val isLoading: Boolean = true,
) {
    val isEmpty: Boolean get() = !isLoading && pending.isEmpty() && consumed.isEmpty() && optional.isEmpty()
}

fun List<CardOverview>.toCardsUiState(today: LocalDate): CardsUiState {
    val (used, notUsed) = partition { it.usedThisMonth }
    val (pending, optional) = notUsed.partition { it.card.requiresMonthlyUse }
    return CardsUiState(
        month = YearMonth.from(today),
        today = today,
        pending = pending.sortedBy { it.nextStatementDate },
        consumed = used.sortedBy { it.card.alias.lowercase() },
        optional = optional.sortedBy { it.card.alias.lowercase() },
        isLoading = false,
    )
}

class CardsViewModel(
    observeCardOverviews: ObserveCardOverviewsUseCase,
    private val statusRepository: CardStatusRepository,
) : ViewModel() {

    val uiState: StateFlow<CardsUiState> = observeCardOverviews()
        .map { it.toCardsUiState(LocalDate.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CardsUiState())

    fun toggleUsed(overview: CardOverview) = viewModelScope.launch {
        statusRepository.save(overview.status.copy(markedAsUsed = !overview.status.markedAsUsed))
    }

    fun togglePaid(overview: CardOverview) = viewModelScope.launch {
        statusRepository.save(overview.status.copy(paid = !overview.status.paid))
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                CardsViewModel(container.observeCardOverviews, container.cardStatusRepository)
            }
        }
    }
}
