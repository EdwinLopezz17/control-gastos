package com.edwin.controltarjetas.data.local

import com.edwin.controltarjetas.data.local.entity.CardEntity
import com.edwin.controltarjetas.data.local.entity.CardMonthStatusEntity
import com.edwin.controltarjetas.data.local.entity.ExpenseEntity
import com.edwin.controltarjetas.data.local.entity.IncomeEntity
import com.edwin.controltarjetas.domain.model.CardMonthStatus
import com.edwin.controltarjetas.domain.model.CreditCard
import com.edwin.controltarjetas.domain.model.Expense
import com.edwin.controltarjetas.domain.model.ExpenseKind
import com.edwin.controltarjetas.domain.model.Income
import java.time.LocalDate
import java.time.YearMonth

fun CardEntity.toDomain() = CreditCard(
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
)

fun CreditCard.toPendingEntity(createdAt: Long, now: Long) = CardEntity(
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
    updatedAt = now,
    deletedAt = null,
    pendingSync = true,
)

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    cardId = cardId,
    amount = amount,
    description = description,
    date = LocalDate.ofEpochDay(epochDay),
    kind = ExpenseKind.entries.firstOrNull { it.name == kind } ?: ExpenseKind.OTRO,
    category = category,
    subcategory = subcategory,
)

fun Expense.toPendingEntity(createdAt: Long, now: Long) = ExpenseEntity(
    id = id,
    cardId = cardId,
    amount = amount,
    description = description,
    epochDay = date.toEpochDay(),
    kind = kind.name,
    category = category,
    subcategory = subcategory,
    createdAt = createdAt,
    updatedAt = now,
    deletedAt = null,
    pendingSync = true,
)

fun IncomeEntity.toDomain() = Income(
    id = id,
    amount = amount,
    source = source,
    date = LocalDate.ofEpochDay(epochDay),
)

fun Income.toPendingEntity(createdAt: Long, now: Long) = IncomeEntity(
    id = id,
    amount = amount,
    source = source,
    epochDay = date.toEpochDay(),
    createdAt = createdAt,
    updatedAt = now,
    deletedAt = null,
    pendingSync = true,
)

fun CardMonthStatusEntity.toDomain() = CardMonthStatus(
    cardId = cardId,
    month = YearMonth.parse(yearMonth),
    markedAsUsed = markedAsUsed,
    paid = paid,
)

fun CardMonthStatus.toPendingEntity(now: Long) = CardMonthStatusEntity(
    cardId = cardId,
    yearMonth = month.toString(),
    markedAsUsed = markedAsUsed,
    paid = paid,
    updatedAt = now,
    deletedAt = null,
    pendingSync = true,
)
