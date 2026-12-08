package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.CardMonthStatusDao
import com.edwin.controltarjetas.data.local.toDomain
import com.edwin.controltarjetas.data.local.toPendingEntity
import com.edwin.controltarjetas.data.sync.LocalChangeListener
import com.edwin.controltarjetas.domain.model.CardMonthStatus
import com.edwin.controltarjetas.domain.repository.CardStatusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth

class RoomCardStatusRepository(
    private val dao: CardMonthStatusDao,
    private val changes: LocalChangeListener,
) : CardStatusRepository {
    override fun observeMonth(month: YearMonth): Flow<List<CardMonthStatus>> =
        dao.observeMonth(month.toString()).map { list -> list.map { it.toDomain() } }

    override suspend fun getMonth(month: YearMonth): List<CardMonthStatus> =
        dao.getMonth(month.toString()).map { it.toDomain() }

    override suspend fun get(cardId: String, month: YearMonth): CardMonthStatus =
        dao.get(cardId, month.toString())?.toDomain() ?: CardMonthStatus(cardId, month)

    override suspend fun save(status: CardMonthStatus) {
        dao.upsert(status.toPendingEntity(System.currentTimeMillis()))
        changes.onLocalChange()
    }
}
