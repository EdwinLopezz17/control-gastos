package com.edwin.controltarjetas.domain.repository

import com.edwin.controltarjetas.domain.model.CreditCard
import kotlinx.coroutines.flow.Flow

interface CardRepository {
    fun observeCards(): Flow<List<CreditCard>>
    fun observeCard(id: Long): Flow<CreditCard?>
    suspend fun getCards(): List<CreditCard>
    suspend fun getCard(id: Long): CreditCard?
    suspend fun save(card: CreditCard): Long
    suspend fun delete(card: CreditCard)
}
