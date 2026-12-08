package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.IncomeDao
import com.edwin.controltarjetas.data.local.toDomain
import com.edwin.controltarjetas.data.local.toPendingEntity
import com.edwin.controltarjetas.data.sync.LocalChangeListener
import com.edwin.controltarjetas.domain.model.Income
import com.edwin.controltarjetas.domain.repository.IncomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomIncomeRepository(
    private val dao: IncomeDao,
    private val changes: LocalChangeListener,
) : IncomeRepository {
    override fun observeAll(): Flow<List<Income>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun save(income: Income) {
        val now = System.currentTimeMillis()
        val createdAt = dao.findIncludingDeleted(income.id)?.createdAt ?: now
        dao.upsert(income.toPendingEntity(createdAt, now))
        changes.onLocalChange()
    }

    override suspend fun delete(income: Income) {
        val existing = dao.findIncludingDeleted(income.id) ?: return
        val now = System.currentTimeMillis()
        dao.upsert(existing.copy(deletedAt = now, updatedAt = now, pendingSync = true))
        changes.onLocalChange()
    }
}
