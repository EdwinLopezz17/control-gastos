package com.edwin.controltarjetas.domain.model

data class CreditCard(
    val id: String = newId(),
    val alias: String,
    val bank: String,
    val lastDigits: String,
    val creditLimit: Double,
    val statementDay: Int,
    val paymentDueDay: Int,
    val requiresMonthlyUse: Boolean,
    val reminderDaysBefore: Int,
    val membershipMonth: Int? = null,
    val membershipDay: Int? = null,
    val membershipReminderDays: Int = DEFAULT_MEMBERSHIP_REMINDER_DAYS,
) {
    val hasMembership: Boolean get() = membershipMonth != null && membershipDay != null

    companion object {
        const val DEFAULT_MEMBERSHIP_REMINDER_DAYS = 7
    }
}
