package com.edwin.controltarjetas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.edwin.controltarjetas.data.local.entity.CardMonthStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardMonthStatusDao {
    @Query("SELECT * FROM card_month_status WHERE yearMonth = :yearMonth AND deletedAt IS NULL")
    fun observeMonth(yearMonth: String): Flow<List<CardMonthStatusEntity>>

    @Query("SELECT * FROM card_month_status WHERE yearMonth = :yearMonth AND deletedAt IS NULL")
    suspend fun getMonth(yearMonth: String): List<CardMonthStatusEntity>

    @Query("SELECT * FROM card_month_status WHERE cardId = :cardId AND yearMonth = :yearMonth AND deletedAt IS NULL")
    suspend fun get(cardId: String, yearMonth: String): CardMonthStatusEntity?

    @Query("SELECT * FROM card_month_status WHERE cardId = :cardId AND yearMonth = :yearMonth")
    suspend fun findIncludingDeleted(cardId: String, yearMonth: String): CardMonthStatusEntity?

    @Upsert
    suspend fun upsert(status: CardMonthStatusEntity)

    @Query("UPDATE card_month_status SET deletedAt = :now, updatedAt = :now, pendingSync = 1 WHERE cardId = :cardId AND deletedAt IS NULL")
    suspend fun deleteForCard(cardId: String, now: Long)

    @Query("SELECT * FROM card_month_status WHERE pendingSync = 1 LIMIT :limit")
    suspend fun getPending(limit: Int): List<CardMonthStatusEntity>

    @Query("SELECT COUNT(*) FROM card_month_status WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("UPDATE card_month_status SET pendingSync = 0 WHERE cardId = :cardId AND yearMonth = :yearMonth AND updatedAt = :updatedAt")
    suspend fun markSynced(cardId: String, yearMonth: String, updatedAt: Long)
}
