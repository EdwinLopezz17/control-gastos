package com.edwin.controltarjetas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.edwin.controltarjetas.data.local.entity.CardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Query("SELECT * FROM cards WHERE deletedAt IS NULL ORDER BY alias")
    fun observeAll(): Flow<List<CardEntity>>

    @Query("SELECT * FROM cards WHERE id = :id AND deletedAt IS NULL")
    fun observeById(id: String): Flow<CardEntity?>

    @Query("SELECT * FROM cards WHERE deletedAt IS NULL ORDER BY alias")
    suspend fun getAll(): List<CardEntity>

    @Query("SELECT * FROM cards WHERE id = :id AND deletedAt IS NULL")
    suspend fun getById(id: String): CardEntity?

    @Query("SELECT * FROM cards WHERE id = :id")
    suspend fun findIncludingDeleted(id: String): CardEntity?

    @Upsert
    suspend fun upsert(card: CardEntity)

    @Query("SELECT * FROM cards WHERE pendingSync = 1 LIMIT :limit")
    suspend fun getPending(limit: Int): List<CardEntity>

    @Query("SELECT COUNT(*) FROM cards WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("UPDATE cards SET pendingSync = 0 WHERE id = :id AND updatedAt = :updatedAt")
    suspend fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM cards WHERE deletedAt IS NULL")
    suspend fun countActive(): Int
}
