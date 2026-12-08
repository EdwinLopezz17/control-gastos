package com.edwin.controltarjetas.data.repository

import com.edwin.controltarjetas.data.local.dao.CustomCategoryDao
import com.edwin.controltarjetas.data.local.entity.CustomCategoryEntity
import com.edwin.controltarjetas.data.sync.LocalChangeListener
import com.edwin.controltarjetas.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(
    private val dao: CustomCategoryDao,
    private val changes: LocalChangeListener,
) : CategoryRepository {
    override fun observeCustom(): Flow<List<String>> = dao.observeAll().map { list -> list.map { it.name } }

    override suspend fun add(name: String) {
        dao.upsert(CustomCategoryEntity(name, updatedAt = System.currentTimeMillis(), deletedAt = null, pendingSync = true))
        changes.onLocalChange()
    }

    override suspend fun delete(name: String) {
        val now = System.currentTimeMillis()
        dao.upsert(CustomCategoryEntity(name, updatedAt = now, deletedAt = now, pendingSync = true))
        changes.onLocalChange()
    }
}
