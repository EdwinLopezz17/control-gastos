package com.edwin.controltarjetas.domain.repository

import com.edwin.controltarjetas.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface ExpenseRepository {
    fun observeAll(): Flow<List<Expense>>
    fun observeByCard(cardId: Long): Flow<List<Expense>>
    fun observeInMonth(month: YearMonth): Flow<List<Expense>>
    suspend fun getInMonth(month: YearMonth): List<Expense>
    suspend fun get(id: Long): Expense?
    suspend fun add(expense: Expense): Long
    suspend fun update(expense: Expense)
    suspend fun delete(expense: Expense)
}
