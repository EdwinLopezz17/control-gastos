package com.edwin.controltarjetas.domain.usecase

import com.edwin.controltarjetas.domain.model.CardOverview
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.repository.CardStatusRepository
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth

class ObserveCardOverviewsUseCase(
    private val cards: CardRepository,
    private val expenses: ExpenseRepository,
    private val statuses: CardStatusRepository,
) {
    operator fun invoke(today: LocalDate = LocalDate.now()): Flow<List<CardOverview>> {
        val month = YearMonth.from(today)
        return combine(
            cards.observeCards(),
            expenses.observeInMonth(month),
            statuses.observeMonth(month),
        ) { cardList, expenseList, statusList ->
            buildCardOverviews(cardList, expenseList, statusList, today)
        }
    }
}
