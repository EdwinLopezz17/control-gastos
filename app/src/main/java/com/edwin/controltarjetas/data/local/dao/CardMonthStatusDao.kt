package com.edwin.controltarjetas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.edwin.controltarjetas.data.local.entity.CardMonthStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardMonthStatusDao {
    @Query("SELECT * FROM card_month_status WHERE yearMonth = :yearMonth")
    fun observeMonth(yearMonth: String): Flow<List<CardMonthStatusEntity>>

    @Query("SELECT * FROM card_month_status WHERE yearMonth = :yearMonth")
    suspend fun getMonth(yearMonth: String): List<CardMonthStatusEntity>

    @Query("SELECT * FROM card_month_status WHERE cardId = :cardId AND yearMonth = :yearMonth")
    suspend fun get(cardId: Long, yearMonth: String): CardMonthStatusEntity?

    @Upsert
    suspend fun upsert(status: CardMonthStatusEntity)
}
