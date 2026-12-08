package com.edwin.controltarjetas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "card_month_status",
    primaryKeys = ["cardId", "yearMonth"],
    indices = [Index("yearMonth"), Index("pendingSync")],
)
data class CardMonthStatusEntity(
    val cardId: String,
    val yearMonth: String,
    val markedAsUsed: Boolean,
    val paid: Boolean,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendingSync: Boolean = false,
)
