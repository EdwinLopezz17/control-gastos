package com.edwin.controltarjetas.domain.repository

import com.edwin.controltarjetas.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface ExpenseRepository {
    fun observeAll(): Flow<List<Expense>>
    fun observeByCard(cardId: String): Flow<List<Expense>>
    fun observeInMonth(month: YearMonth): Flow<List<Expense>>
    suspend fun getInMonth(month: YearMonth): List<Expense>
    suspend fun get(id: String): Expense?
    suspend fun save(expense: Expense)
    suspend fun delete(expense: Expense)
}
