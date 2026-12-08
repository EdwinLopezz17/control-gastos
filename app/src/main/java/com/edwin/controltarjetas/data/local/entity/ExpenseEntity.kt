package com.edwin.controltarjetas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [Index("cardId"), Index("epochDay"), Index("pendingSync")],
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val cardId: String?,
    val amount: Double,
    val description: String,
    val epochDay: Long,
    @ColumnInfo(defaultValue = "OTRO") val kind: String,
    @ColumnInfo(defaultValue = "") val category: String,
    @ColumnInfo(defaultValue = "") val subcategory: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendingSync: Boolean = false,
)
