package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.IncomeDao
import com.edwin.controltarjetas.data.local.toDomain
import com.edwin.controltarjetas.data.local.toEntity
import com.edwin.controltarjetas.domain.model.Income
import com.edwin.controltarjetas.domain.repository.IncomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomIncomeRepository(private val dao: IncomeDao) : IncomeRepository {
    override fun observeAll(): Flow<List<Income>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun add(income: Income): Long = dao.insert(income.toEntity())

    override suspend fun delete(income: Income) = dao.delete(income.toEntity())
}
