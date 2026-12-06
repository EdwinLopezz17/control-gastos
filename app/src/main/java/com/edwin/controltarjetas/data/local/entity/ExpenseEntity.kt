package com.edwin.controltarjetas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = CardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("cardId"), Index("epochDay")],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long?,
    val amount: Double,
    val description: String,
    val epochDay: Long,
    @ColumnInfo(defaultValue = "OTRO") val kind: String,
    @ColumnInfo(defaultValue = "") val category: String,
    @ColumnInfo(defaultValue = "") val subcategory: String,
)
