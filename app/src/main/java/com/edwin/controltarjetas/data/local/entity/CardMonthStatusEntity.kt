package com.edwin.controltarjetas.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "card_month_status",
    primaryKeys = ["cardId", "yearMonth"],
    foreignKeys = [
        ForeignKey(
            entity = CardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("yearMonth")],
)
data class CardMonthStatusEntity(
    val cardId: Long,
    val yearMonth: String,
    val markedAsUsed: Boolean,
    val paid: Boolean,
)
