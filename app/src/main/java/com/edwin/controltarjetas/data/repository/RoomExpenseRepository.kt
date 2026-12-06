package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.ExpenseDao
import com.edwin.controltarjetas.data.local.toDomain
import com.edwin.controltarjetas.data.local.toEntity
import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth

class RoomExpenseRepository(private val dao: ExpenseDao) : ExpenseRepository {
    override fun observeAll(): Flow<List<Expense>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeByCard(cardId: Long): Flow<List<Expense>> =
        dao.observeByCard(cardId).map { list -> list.map { it.toDomain() } }

    override fun observeInMonth(month: YearMonth): Flow<List<Expense>> =
        dao.observeBetween(month.firstEpochDay(), month.lastEpochDay()).map { list -> list.map { it.toDomain() } }

    override suspend fun getInMonth(month: YearMonth): List<Expense> =
        dao.getBetween(month.firstEpochDay(), month.lastEpochDay()).map { it.toDomain() }

    override suspend fun get(id: Long): Expense? = dao.get(id)?.toDomain()

    override suspend fun add(expense: Expense): Long = dao.insert(expense.toEntity())

    override suspend fun update(expense: Expense) = dao.update(expense.toEntity())

    override suspend fun delete(expense: Expense) = dao.delete(expense.toEntity())

    private fun YearMonth.firstEpochDay() = atDay(1).toEpochDay()
    private fun YearMonth.lastEpochDay() = atEndOfMonth().toEpochDay()
}
