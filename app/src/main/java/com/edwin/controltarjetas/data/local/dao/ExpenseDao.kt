package com.edwin.controltarjetas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.edwin.controltarjetas.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE deletedAt IS NULL ORDER BY epochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE cardId = :cardId AND deletedAt IS NULL ORDER BY epochDay DESC, createdAt DESC")
    fun observeByCard(cardId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE epochDay BETWEEN :fromDay AND :toDay AND deletedAt IS NULL")
    fun observeBetween(fromDay: Long, toDay: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE epochDay BETWEEN :fromDay AND :toDay AND deletedAt IS NULL")
    suspend fun getBetween(fromDay: Long, toDay: Long): List<ExpenseEntity>

    @Query("SELECT * FROM expenses WHERE id = :id AND deletedAt IS NULL")
    suspend fun get(id: String): ExpenseEntity?

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun findIncludingDeleted(id: String): ExpenseEntity?

    @Upsert
    suspend fun upsert(expense: ExpenseEntity)

    @Query("UPDATE expenses SET cardId = NULL, updatedAt = :now, pendingSync = 1 WHERE cardId = :cardId AND deletedAt IS NULL")
    suspend fun detachCard(cardId: String, now: Long)

    @Query("SELECT * FROM expenses WHERE pendingSync = 1 LIMIT :limit")
    suspend fun getPending(limit: Int): List<ExpenseEntity>

    @Query("SELECT COUNT(*) FROM expenses WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("UPDATE expenses SET pendingSync = 0 WHERE id = :id AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM expenses WHERE deletedAt IS NULL")
    suspend fun countActive(): Int
}
