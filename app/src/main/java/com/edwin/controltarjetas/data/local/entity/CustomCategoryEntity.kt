package com.edwin.controltarjetas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "custom_categories", indices = [Index("pendingSync")])
data class CustomCategoryEntity(
    @PrimaryKey val name: String,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendingSync: Boolean = false,
)
