package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.ExpenseDao
import com.edwin.controltarjetas.data.local.toDomain
import com.edwin.controltarjetas.data.local.toPendingEntity
import com.edwin.controltarjetas.data.sync.LocalChangeListener
import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth

class RoomExpenseRepository(
    private val dao: ExpenseDao,
    private val changes: LocalChangeListener,
) : ExpenseRepository {
    override fun observeAll(): Flow<List<Expense>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeByCard(cardId: String): Flow<List<Expense>> =
        dao.observeByCard(cardId).map { list -> list.map { it.toDomain() } }

    override fun observeInMonth(month: YearMonth): Flow<List<Expense>> =
        dao.observeBetween(month.firstEpochDay(), month.lastEpochDay()).map { list -> list.map { it.toDomain() } }

    override suspend fun getInMonth(month: YearMonth): List<Expense> =
        dao.getBetween(month.firstEpochDay(), month.lastEpochDay()).map { it.toDomain() }

    override suspend fun get(id: String): Expense? = dao.get(id)?.toDomain()

    override suspend fun save(expense: Expense) {
        val now = System.currentTimeMillis()
        val createdAt = dao.findIncludingDeleted(expense.id)?.createdAt ?: now
        dao.upsert(expense.toPendingEntity(createdAt, now))
        changes.onLocalChange()
    }

    override suspend fun delete(expense: Expense) {
        val existing = dao.findIncludingDeleted(expense.id) ?: return
        val now = System.currentTimeMillis()
        dao.upsert(existing.copy(deletedAt = now, updatedAt = now, pendingSync = true))
        changes.onLocalChange()
    }

    private fun YearMonth.firstEpochDay() = atDay(1).toEpochDay()
    private fun YearMonth.lastEpochDay() = atEndOfMonth().toEpochDay()
}
