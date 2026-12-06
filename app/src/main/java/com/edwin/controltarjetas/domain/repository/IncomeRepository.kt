package com.edwin.controltarjetas.domain.repository

import com.edwin.controltarjetas.domain.model.Income
import kotlinx.coroutines.flow.Flow

interface IncomeRepository {
    fun observeAll(): Flow<List<Income>>
    suspend fun add(income: Income): Long
    suspend fun delete(income: Income)
}
