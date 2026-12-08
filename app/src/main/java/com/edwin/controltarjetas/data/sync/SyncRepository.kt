package com.edwin.controltarjetas.data.sync

import android.util.Log
import androidx.room.withTransaction
import com.edwin.controltarjetas.data.auth.SessionStore
import com.edwin.controltarjetas.data.local.AppDatabase
import com.edwin.controltarjetas.data.remote.ControlGastosApi
import com.edwin.controltarjetas.data.remote.SyncChanges
import com.edwin.controltarjetas.data.remote.SyncRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SyncStatus(
    val isSyncing: Boolean = false,
    val lastSuccessAt: Long? = null,
    val lastError: String? = null,
)

class SyncRepository(
    private val api: ControlGastosApi,
    private val database: AppDatabase,
    private val store: SessionStore,
) {
    private val mutex = Mutex()
    private val cardDao = database.cardDao()
    private val expenseDao = database.expenseDao()
    private val incomeDao = database.incomeDao()
    private val statusDao = database.cardMonthStatusDao()
    private val categoryDao = database.customCategoryDao()

    private val _status = MutableStateFlow(SyncStatus(lastSuccessAt = store.lastSyncAt))
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    val pendingCount: Flow<Int> = combine(
        cardDao.observePendingCount(),
        expenseDao.observePendingCount(),
        incomeDao.observePendingCount(),
        statusDao.observePendingCount(),
        categoryDao.observePendingCount(),
    ) { counts -> counts.sum() }

    suspend fun sync() = mutex.withLock {
        _status.update { it.copy(isSyncing = true) }
        try {
            val since = store.lastSyncAt
            var serverTime: Long
            var round = 0
            do {
                val pending = collectPending()
                val response = api.sync(SyncRequest(lastSyncAt = since, changes = pending))
                database.withTransaction {
                    applyRemote(response.changes)
                    markSent(pending)
                }
                response.rejected.forEach { Log.w(TAG, "Rechazado ${it.entity} ${it.id}: ${it.reason}") }
                serverTime = response.serverTime
                round++
            } while (pending.reachedBatchLimit() && round < MAX_ROUNDS)
            store.lastSyncAt = serverTime
            _status.value = SyncStatus(lastSuccessAt = System.currentTimeMillis())
        } catch (e: Exception) {
            _status.update { it.copy(isSyncing = false, lastError = e.message) }
            throw e
        }
    }

    fun reset() {
        _status.value = SyncStatus()
    }

    private suspend fun collectPending() = SyncChanges(
        cards = cardDao.getPending(MAX_CARDS).map { it.toDto() },
        expenses = expenseDao.getPending(MAX_EXPENSES).map { it.toDto() },
        incomes = incomeDao.getPending(MAX_INCOMES).map { it.toDto() },
        cardMonthStatuses = statusDao.getPending(MAX_STATUSES).map { it.toDto() },
        customCategories = categoryDao.getPending(MAX_CATEGORIES).map { it.toDto() },
    )

    private fun SyncChanges.reachedBatchLimit() =
        cards.size >= MAX_CARDS || expenses.size >= MAX_EXPENSES || incomes.size >= MAX_INCOMES ||
            cardMonthStatuses.size >= MAX_STATUSES || customCategories.size >= MAX_CATEGORIES

    private suspend fun applyRemote(changes: SyncChanges) {
        changes.cards.forEach { remote ->
            val local = cardDao.findIncludingDeleted(remote.id)
            if (decideMerge(local?.updatedAt, remote.updatedAt, remote.deletedAt != null) == MergeAction.WRITE_REMOTE) {
                cardDao.upsert(remote.toSyncedEntity())
            }
        }
        changes.customCategories.forEach { remote ->
            val local = categoryDao.findIncludingDeleted(remote.name)
            if (decideMerge(local?.updatedAt, remote.updatedAt, remote.deletedAt != null) == MergeAction.WRITE_REMOTE) {
                categoryDao.upsert(remote.toSyncedEntity())
            }
        }
        changes.incomes.forEach { remote ->
            val local = incomeDao.findIncludingDeleted(remote.id)
            if (decideMerge(local?.updatedAt, remote.updatedAt, remote.deletedAt != null) == MergeAction.WRITE_REMOTE) {
                incomeDao.upsert(remote.toSyncedEntity())
            }
        }
        changes.expenses.forEach { remote ->
            val local = expenseDao.findIncludingDeleted(remote.id)
            if (decideMerge(local?.updatedAt, remote.updatedAt, remote.deletedAt != null) == MergeAction.WRITE_REMOTE) {
                expenseDao.upsert(remote.toSyncedEntity())
            }
        }
        changes.cardMonthStatuses.forEach { remote ->
            val local = statusDao.findIncludingDeleted(remote.cardId, remote.month)
            if (decideMerge(local?.updatedAt, remote.updatedAt, remote.deletedAt != null) == MergeAction.WRITE_REMOTE) {
                statusDao.upsert(remote.toSyncedEntity())
            }
        }
    }

    private suspend fun markSent(sent: SyncChanges) {
        sent.cards.forEach { cardDao.markSynced(it.id, it.updatedAt) }
        sent.customCategories.forEach { categoryDao.markSynced(it.name, it.updatedAt) }
        sent.incomes.forEach { incomeDao.markSynced(it.id, it.updatedAt) }
        sent.expenses.forEach { expenseDao.markSynced(it.id, it.updatedAt) }
        sent.cardMonthStatuses.forEach { statusDao.markSynced(it.cardId, it.month, it.updatedAt) }
    }

    private companion object {
        const val TAG = "Sync"
        const val MAX_ROUNDS = 20
        const val MAX_CARDS = 1000
        const val MAX_EXPENSES = 5000
        const val MAX_INCOMES = 5000
        const val MAX_STATUSES = 5000
        const val MAX_CATEGORIES = 500
    }
}
