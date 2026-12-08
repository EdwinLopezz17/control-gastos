package com.edwin.controltarjetas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.edwin.controltarjetas.data.local.entity.IncomeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    @Query("SELECT * FROM incomes WHERE deletedAt IS NULL ORDER BY epochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes WHERE id = :id")
    suspend fun findIncludingDeleted(id: String): IncomeEntity?

    @Upsert
    suspend fun upsert(income: IncomeEntity)

    @Query("SELECT * FROM incomes WHERE pendingSync = 1 LIMIT :limit")
    suspend fun getPending(limit: Int): List<IncomeEntity>

    @Query("SELECT COUNT(*) FROM incomes WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("UPDATE incomes SET pendingSync = 0 WHERE id = :id AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM incomes WHERE deletedAt IS NULL")
    suspend fun countActive(): Int
}
