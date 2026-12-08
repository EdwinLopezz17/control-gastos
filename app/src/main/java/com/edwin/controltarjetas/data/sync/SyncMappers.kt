package com.edwin.controltarjetas.data.sync

import com.edwin.controltarjetas.data.local.entity.CardEntity
import com.edwin.controltarjetas.data.local.entity.CardMonthStatusEntity
import com.edwin.controltarjetas.data.local.entity.CustomCategoryEntity
import com.edwin.controltarjetas.data.local.entity.ExpenseEntity
import com.edwin.controltarjetas.data.local.entity.IncomeEntity
import com.edwin.controltarjetas.data.remote.CardDto
import com.edwin.controltarjetas.data.remote.CardMonthStatusDto
import com.edwin.controltarjetas.data.remote.CustomCategoryDto
import com.edwin.controltarjetas.data.remote.ExpenseDto
import com.edwin.controltarjetas.data.remote.IncomeDto
import java.time.LocalDate

fun CardEntity.toDto() = CardDto(
    id = id,
    alias = alias,
    bank = bank,
    lastDigits = lastDigits,
    creditLimit = creditLimit,
    statementDay = statementDay,
    paymentDueDay = paymentDueDay,
    requiresMonthlyUse = requiresMonthlyUse,
    reminderDaysBefore = reminderDaysBefore,
    membershipMonth = membershipMonth,
    membershipDay = membershipDay,
    membershipReminderDays = membershipReminderDays,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun CardDto.toSyncedEntity() = CardEntity(
    id = id,
    alias = alias,
    bank = bank,
    lastDigits = lastDigits,
    creditLimit = creditLimit,
    statementDay = statementDay,
    paymentDueDay = paymentDueDay,
    requiresMonthlyUse = requiresMonthlyUse,
    reminderDaysBefore = reminderDaysBefore,
    membershipMonth = membershipMonth,
    membershipDay = membershipDay,
    membershipReminderDays = membershipReminderDays,
    createdAt = createdAt ?: updatedAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    pendingSync = false,
)

fun ExpenseEntity.toDto() = ExpenseDto(
    id = id,
    cardId = cardId,
    amount = amount,
    description = description,
    date = LocalDate.ofEpochDay(epochDay).toString(),
    kind = kind,
    category = category,
    subcategory = subcategory,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun ExpenseDto.toSyncedEntity() = ExpenseEntity(
    id = id,
    cardId = cardId,
    amount = amount,
    description = description,
    epochDay = LocalDate.parse(date).toEpochDay(),
    kind = kind,
    category = category,
    subcategory = subcategory,
    createdAt = createdAt ?: updatedAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    pendingSync = false,
)

fun IncomeEntity.toDto() = IncomeDto(
    id = id,
    amount = amount,
    source = source,
    date = LocalDate.ofEpochDay(epochDay).toString(),
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun IncomeDto.toSyncedEntity() = IncomeEntity(
    id = id,
    amount = amount,
    source = source,
    epochDay = LocalDate.parse(date).toEpochDay(),
    createdAt = createdAt ?: updatedAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    pendingSync = false,
)

fun CardMonthStatusEntity.toDto() = CardMonthStatusDto(
    cardId = cardId,
    month = yearMonth,
    markedAsUsed = markedAsUsed,
    paid = paid,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun CardMonthStatusDto.toSyncedEntity() = CardMonthStatusEntity(
    cardId = cardId,
    yearMonth = month,
    markedAsUsed = markedAsUsed,
    paid = paid,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    pendingSync = false,
)

fun CustomCategoryEntity.toDto() = CustomCategoryDto(name = name, updatedAt = updatedAt, deletedAt = deletedAt)

fun CustomCategoryDto.toSyncedEntity() =
    CustomCategoryEntity(name = name, updatedAt = updatedAt, deletedAt = deletedAt, pendingSync = false)
