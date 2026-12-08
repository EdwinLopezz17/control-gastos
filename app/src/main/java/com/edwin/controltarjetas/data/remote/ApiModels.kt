package com.edwin.controltarjetas.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val ApiJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = true
}

@Serializable
data class CardDto(
    val id: String,
    val alias: String,
    val bank: String = "",
    val lastDigits: String = "",
    val creditLimit: Double = 0.0,
    val statementDay: Int,
    val paymentDueDay: Int,
    val requiresMonthlyUse: Boolean = true,
    val reminderDaysBefore: Int = 3,
    val membershipMonth: Int? = null,
    val membershipDay: Int? = null,
    val membershipReminderDays: Int = 7,
    val createdAt: Long? = null,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Serializable
data class ExpenseDto(
    val id: String,
    val cardId: String? = null,
    val amount: Double,
    val description: String = "",
    val date: String,
    val kind: String = "OTRO",
    val category: String,
    val subcategory: String = "",
    val createdAt: Long? = null,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Serializable
data class IncomeDto(
    val id: String,
    val amount: Double,
    val source: String = "",
    val date: String,
    val createdAt: Long? = null,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Serializable
data class CardMonthStatusDto(
    val cardId: String,
    val month: String,
    val markedAsUsed: Boolean,
    val paid: Boolean,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Serializable
data class CustomCategoryDto(val name: String, val updatedAt: Long, val deletedAt: Long? = null)

@Serializable
data class UserDto(val id: String, val email: String, val name: String = "")

@Serializable
data class AuthResponse(val user: UserDto, val token: String, val expiresAt: Long)

@Serializable
data class RegisterRequest(val email: String, val password: String, val name: String = "")

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class ApiErrorDto(val error: String, val details: List<FieldError> = emptyList()) {
    @Serializable
    data class FieldError(val path: String, val message: String)
}

@Serializable
data class SyncChanges(
    val cards: List<CardDto> = emptyList(),
    val expenses: List<ExpenseDto> = emptyList(),
    val incomes: List<IncomeDto> = emptyList(),
    val cardMonthStatuses: List<CardMonthStatusDto> = emptyList(),
    val customCategories: List<CustomCategoryDto> = emptyList(),
) {
    val isEmpty: Boolean
        get() = cards.isEmpty() && expenses.isEmpty() && incomes.isEmpty() &&
            cardMonthStatuses.isEmpty() && customCategories.isEmpty()
}

@Serializable
data class SyncRequest(val lastSyncAt: Long?, val changes: SyncChanges)

@Serializable
data class Rejection(val entity: String, val id: String = "", val reason: String = "")

@Serializable
data class SyncResponse(
    val serverTime: Long,
    val rejected: List<Rejection> = emptyList(),
    val changes: SyncChanges = SyncChanges(),
)
