package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.CardDao
import com.edwin.controltarjetas.data.local.toDomain
import com.edwin.controltarjetas.data.local.toEntity
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCardRepository(private val dao: CardDao) : CardRepository {
    override fun observeCards(): Flow<List<CreditCard>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeCard(id: Long): Flow<CreditCard?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun getCards(): List<CreditCard> = dao.getAll().map { it.toDomain() }

    override suspend fun getCard(id: Long): CreditCard? = dao.getById(id)?.toDomain()

    override suspend fun save(card: CreditCard): Long {
        val rowId = dao.upsert(card.toEntity())
        return if (card.id == 0L) rowId else card.id
    }

    override suspend fun delete(card: CreditCard) = dao.delete(card.toEntity())
}
