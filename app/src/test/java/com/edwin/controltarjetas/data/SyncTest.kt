package com.edwin.controltarjetas.data

import com.edwin.controltarjetas.data.local.entity.ExpenseEntity
import com.edwin.controltarjetas.data.remote.ApiJson
import com.edwin.controltarjetas.data.remote.SyncChanges
import com.edwin.controltarjetas.data.remote.SyncRequest
import com.edwin.controltarjetas.data.remote.SyncResponse
import com.edwin.controltarjetas.data.sync.MergeAction
import com.edwin.controltarjetas.data.sync.decideMerge
import com.edwin.controltarjetas.data.sync.toDto
import com.edwin.controltarjetas.data.sync.toSyncedEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SyncTest {

    @Test
    fun `remote row unknown locally is inserted unless it was deleted`() {
        assertEquals(MergeAction.WRITE_REMOTE, decideMerge(null, 10, remoteDeleted = false))
        assertEquals(MergeAction.SKIP, decideMerge(null, 10, remoteDeleted = true))
    }

    @Test
    fun `newer or equal remote wins and older remote keeps local edit`() {
        assertEquals(MergeAction.WRITE_REMOTE, decideMerge(5, 10, remoteDeleted = false))
        assertEquals(MergeAction.WRITE_REMOTE, decideMerge(10, 10, remoteDeleted = true))
        assertEquals(MergeAction.KEEP_LOCAL, decideMerge(20, 10, remoteDeleted = false))
    }

    @Test
    fun `expense round trips through dto keeping the calendar date`() {
        val entity = ExpenseEntity(
            id = "a1", cardId = null, amount = 12.5, description = "Café", epochDay = LocalDate.of(2026, 12, 7).toEpochDay(),
            kind = "GUSTO", category = "Alimentación", subcategory = "Cafetería",
            createdAt = 1, updatedAt = 2, deletedAt = null, pendingSync = true,
        )
        val dto = entity.toDto()
        assertEquals("2026-12-07", dto.date)
        val back = dto.toSyncedEntity()
        assertEquals(entity.copy(pendingSync = false), back)
    }

    @Test
    fun `sync request sends explicit nulls and response ignores unknown fields`() {
        val json = ApiJson.encodeToString(SyncRequest.serializer(), SyncRequest(lastSyncAt = null, changes = SyncChanges()))
        assertTrue(json.contains("\"lastSyncAt\":null"))

        val response = ApiJson.decodeFromString(
            SyncResponse.serializer(),
            """{"serverTime":99,"applied":{"cards":0},"rejected":[],"extra":true,
               "changes":{"expenses":[{"id":"e","amount":3,"date":"2026-12-01","category":"Otros","updatedAt":5,"deletedAt":7,"nuevo":1}]}}""",
        )
        assertEquals(99, response.serverTime)
        val expense = response.changes.expenses.single()
        assertEquals(7L, expense.deletedAt)
        assertFalse(response.changes.isEmpty)
    }
}
