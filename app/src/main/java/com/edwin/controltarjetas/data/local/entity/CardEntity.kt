package com.edwin.controltarjetas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cards", indices = [Index("pendingSync")])
data class CardEntity(
    @PrimaryKey val id: String,
    val alias: String,
    val bank: String,
    val lastDigits: String,
    val creditLimit: Double,
    val statementDay: Int,
    val paymentDueDay: Int,
    val requiresMonthlyUse: Boolean,
    val reminderDaysBefore: Int,
    val membershipMonth: Int?,
    val membershipDay: Int?,
    @ColumnInfo(defaultValue = "7") val membershipReminderDays: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendingSync: Boolean = false,
)
