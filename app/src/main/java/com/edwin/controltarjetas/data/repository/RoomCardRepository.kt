package com.edwin.controltarjetas.data.repository

import androidx.room.withTransaction
import com.edwin.controltarjetas.data.local.AppDatabase
import com.edwin.controltarjetas.data.local.toDomain
import com.edwin.controltarjetas.data.local.toPendingEntity
import com.edwin.controltarjetas.data.sync.LocalChangeListener
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCardRepository(
    private val database: AppDatabase,
    private val changes: LocalChangeListener,
) : CardRepository {
    private val dao = database.cardDao()

    override fun observeCards(): Flow<List<CreditCard>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeCard(id: String): Flow<CreditCard?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getCards(): List<CreditCard> = dao.getAll().map { it.toDomain() }

    override suspend fun getCard(id: String): CreditCard? = dao.getById(id)?.toDomain()

    override suspend fun save(card: CreditCard) {
        val now = System.currentTimeMillis()
        val createdAt = dao.findIncludingDeleted(card.id)?.createdAt ?: now
        dao.upsert(card.toPendingEntity(createdAt, now))
        changes.onLocalChange()
    }

    override suspend fun delete(card: CreditCard) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val existing = dao.findIncludingDeleted(card.id) ?: return@withTransaction
            dao.upsert(existing.copy(deletedAt = now, updatedAt = now, pendingSync = true))
            database.expenseDao().detachCard(card.id, now)
            database.cardMonthStatusDao().deleteForCard(card.id, now)
        }
        changes.onLocalChange()
    }
}
