package com.edwin.controltarjetas.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.edwin.controltarjetas.data.local.entity.CustomCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories WHERE deletedAt IS NULL ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<CustomCategoryEntity>>

    @Query("SELECT * FROM custom_categories WHERE name = :name")
    suspend fun findIncludingDeleted(name: String): CustomCategoryEntity?

    @Upsert
    suspend fun upsert(category: CustomCategoryEntity)

    @Query("SELECT * FROM custom_categories WHERE pendingSync = 1 LIMIT :limit")
    suspend fun getPending(limit: Int): List<CustomCategoryEntity>

    @Query("SELECT COUNT(*) FROM custom_categories WHERE pendingSync = 1")
    fun observePendingCount(): Flow<Int>

    @Query("UPDATE custom_categories SET pendingSync = 0 WHERE name = :name AND updatedAt = :updatedAt")
    suspend fun markSynced(name: String, updatedAt: Long)
}
