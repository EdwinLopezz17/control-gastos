package com.edwin.controltarjetas.di

import android.content.Context
import com.edwin.controltarjetas.BuildConfig
import com.edwin.controltarjetas.data.auth.AuthRepository
import com.edwin.controltarjetas.data.auth.SessionStore
import com.edwin.controltarjetas.data.local.AppDatabase
import com.edwin.controltarjetas.data.remote.ControlGastosApi
import com.edwin.controltarjetas.data.repository.RoomCardRepository
import com.edwin.controltarjetas.data.repository.RoomCardStatusRepository
import com.edwin.controltarjetas.data.repository.RoomCategoryRepository
import com.edwin.controltarjetas.data.repository.RoomExpenseRepository
import com.edwin.controltarjetas.data.repository.RoomIncomeRepository
import com.edwin.controltarjetas.data.sync.LocalChangeListener
import com.edwin.controltarjetas.data.sync.SyncRepository
import com.edwin.controltarjetas.data.sync.SyncScheduler
import com.edwin.controltarjetas.domain.repository.CardRepository
import com.edwin.controltarjetas.domain.repository.CardStatusRepository
import com.edwin.controltarjetas.domain.repository.CategoryRepository
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import com.edwin.controltarjetas.domain.repository.IncomeRepository
import com.edwin.controltarjetas.domain.usecase.GetPendingAlertsUseCase
import com.edwin.controltarjetas.domain.usecase.ObserveCardOverviewsUseCase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = AppDatabase.create(appContext)
    private val sessionStore = SessionStore(appContext)
    private val api = ControlGastosApi(BuildConfig.API_BASE_URL) { sessionStore.token }

    private val localChanges = LocalChangeListener {
        if (sessionStore.session.value != null) SyncScheduler.syncSoon(appContext)
    }

    val syncRepository = SyncRepository(api, database, sessionStore)

    val authRepository = AuthRepository(
        api = api,
        store = sessionStore,
        database = database,
        onSignedIn = {
            SyncScheduler.syncNow(appContext)
            SyncScheduler.schedulePeriodic(appContext)
        },
        onSignedOut = {
            SyncScheduler.cancelAll(appContext)
            syncRepository.reset()
        },
    )

    val cardRepository: CardRepository = RoomCardRepository(database, localChanges)
    val expenseRepository: ExpenseRepository = RoomExpenseRepository(database.expenseDao(), localChanges)
    val cardStatusRepository: CardStatusRepository = RoomCardStatusRepository(database.cardMonthStatusDao(), localChanges)
    val incomeRepository: IncomeRepository = RoomIncomeRepository(database.incomeDao(), localChanges)
    val categoryRepository: CategoryRepository = RoomCategoryRepository(database.customCategoryDao(), localChanges)

    val observeCardOverviews = ObserveCardOverviewsUseCase(cardRepository, expenseRepository, cardStatusRepository)
    val getPendingAlerts = GetPendingAlertsUseCase(cardRepository, expenseRepository, cardStatusRepository)
}
