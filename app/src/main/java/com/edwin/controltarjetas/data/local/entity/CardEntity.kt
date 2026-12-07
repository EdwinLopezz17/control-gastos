package com.edwin.controltarjetas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
)
