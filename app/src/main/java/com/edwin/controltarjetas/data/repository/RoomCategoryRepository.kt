package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.CustomCategoryDao
import com.edwin.controltarjetas.data.local.entity.CustomCategoryEntity
import com.edwin.controltarjetas.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(private val dao: CustomCategoryDao) : CategoryRepository {
    override fun observeCustom(): Flow<List<String>> = dao.observeAll().map { list -> list.map { it.name } }

    override suspend fun add(name: String) = dao.insert(CustomCategoryEntity(name))

    override suspend fun delete(name: String) = dao.delete(name)
}
