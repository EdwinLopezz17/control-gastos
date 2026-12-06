package com.edwin.controltarjetas.domain.repository

import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCustom(): Flow<List<String>>
    suspend fun add(name: String)
    suspend fun delete(name: String)
}
