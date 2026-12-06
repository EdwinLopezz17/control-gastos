package com.edwin.controltarjetas.ui.navigation

object Routes {
    const val ARG_CARD_ID = "cardId"
    const val ARG_EXPENSE_ID = "expenseId"
    const val NEW_CARD_ID = -1L
    const val NONE = -1L

    const val CARDS = "cards"
    const val EXPENSES = "expenses"
    const val ANALYTICS = "analytics"
    const val SUMMARY = "summary"
    const val CARD_FORM = "card_form/{$ARG_CARD_ID}"
    const val CARD_DETAIL = "card_detail/{$ARG_CARD_ID}"
    const val EXPENSE_FORM = "expense_form?$ARG_CARD_ID={$ARG_CARD_ID}&$ARG_EXPENSE_ID={$ARG_EXPENSE_ID}"

    fun cardForm(cardId: Long = NEW_CARD_ID) = "card_form/$cardId"
    fun cardDetail(cardId: Long) = "card_detail/$cardId"
    fun newExpense(cardId: Long? = null) = "expense_form?$ARG_CARD_ID=${cardId ?: NONE}&$ARG_EXPENSE_ID=$NONE"
    fun editExpense(expenseId: Long) = "expense_form?$ARG_CARD_ID=$NONE&$ARG_EXPENSE_ID=$expenseId"
}
