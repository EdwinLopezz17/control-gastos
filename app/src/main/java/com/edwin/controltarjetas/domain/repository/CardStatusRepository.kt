package com.edwin.controltarjetas.domain.repository

import com.edwin.controltarjetas.domain.model.CardMonthStatus
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface CardStatusRepository {
    fun observeMonth(month: YearMonth): Flow<List<CardMonthStatus>>
    suspend fun getMonth(month: YearMonth): List<CardMonthStatus>
    suspend fun get(cardId: String, month: YearMonth): CardMonthStatus
    suspend fun save(status: CardMonthStatus)
}
