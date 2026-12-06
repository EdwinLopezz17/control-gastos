package com.edwin.controltarjetas.di

import android.content.Context
import com.edwin.controltarjetas.data.local.AppDatabase
import com.edwin.controltarjetas.data.repository.RoomCardRepository
import com.edwin.controltarjetas.data.repository.RoomCardStatusRepository
import com.edwin.controltarjetas.data.repository.RoomCategoryRepository
import com.edwin.controltarjetas.data.repository.RoomExpenseRepository
import com.edwin.controltarjetas.data.repository.RoomIncomeRepository
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.repository.CardStatusRepository
import com.edwin.controltarjetas.domain.repository.CategoryRepository
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import com.edwin.controltarjetas.domain.repository.IncomeRepository
import com.edwin.controltarjetas.domain.usecase.GetPendingAlertsUseCase
import com.edwin.controltarjetas.domain.usecase.ObserveCardOverviewsUseCase

class AppContainer(context: Context) {
    private val database = AppDatabase.create(context)

    val cardRepository: CardRepository = RoomCardRepository(database.cardDao())
    val expenseRepository: ExpenseRepository = RoomExpenseRepository(database.expenseDao())
    val cardStatusRepository: CardStatusRepository = RoomCardStatusRepository(database.cardMonthStatusDao())
    val incomeRepository: IncomeRepository = RoomIncomeRepository(database.incomeDao())
    val categoryRepository: CategoryRepository = RoomCategoryRepository(database.customCategoryDao())

    val observeCardOverviews = ObserveCardOverviewsUseCase(cardRepository, expenseRepository, cardStatusRepository)
    val getPendingAlerts = GetPendingAlertsUseCase(cardRepository, expenseRepository, cardStatusRepository)
}
