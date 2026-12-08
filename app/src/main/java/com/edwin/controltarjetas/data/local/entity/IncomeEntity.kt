package com.edwin.controltarjetas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "incomes", indices = [Index("epochDay"), Index("pendingSync")])
data class IncomeEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val source: String,
    val epochDay: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendingSync: Boolean = false,
)
