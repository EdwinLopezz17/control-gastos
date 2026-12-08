package com.edwin.controltarjetas.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.edwin.controltarjetas.data.local.AppDatabase
import com.edwin.controltarjetas.data.local.MIGRATION_4_5
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration4To5Test {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun migratesIdsToUuidKeepingRelationsAndMarksEverythingPending() {
        helper.createDatabase(DB_NAME, 4).use { db ->
            db.execSQL(
                """INSERT INTO cards (id, alias, bank, lastDigits, creditLimit, statementDay, paymentDueDay, requiresMonthlyUse,
                   reminderDaysBefore, membershipMonth, membershipDay, membershipReminderDays)
                   VALUES (7, 'Visa', 'BCP', '4821', 8000, 9, 28, 1, 3, 12, 12, 7)""",
            )
            db.execSQL("INSERT INTO expenses (id, cardId, amount, description, epochDay, kind, category, subcategory) VALUES (1, 7, 10.5, 'Wong', 20000, 'NECESIDAD', 'Alimentación', 'Supermercado')")
            db.execSQL("INSERT INTO expenses (id, cardId, amount, description, epochDay, kind, category, subcategory) VALUES (2, NULL, 4, 'Taxi', 20000, 'OTRO', 'Transporte', '')")
            db.execSQL("INSERT INTO incomes (id, amount, source, epochDay) VALUES (1, 4200, 'Sueldo', 20000)")
            db.execSQL("INSERT INTO card_month_status (cardId, yearMonth, markedAsUsed, paid) VALUES (7, '2026-12', 1, 0)")
            db.execSQL("INSERT INTO custom_categories (name) VALUES ('Hobbies')")
        }

        val db = helper.runMigrationsAndValidate(DB_NAME, 5, true, MIGRATION_4_5)

        val cardId = db.query("SELECT id, pendingSync FROM cards").use {
            assertTrue(it.moveToFirst())
            assertEquals(1, it.getInt(1))
            it.getString(0)
        }
        assertTrue(UUID_REGEX.matches(cardId))

        db.query("SELECT id, cardId, createdAt, pendingSync FROM expenses ORDER BY createdAt").use {
            assertTrue(it.moveToNext())
            assertTrue(UUID_REGEX.matches(it.getString(0)))
            assertEquals(cardId, it.getString(1))
            val firstCreatedAt = it.getLong(2)
            assertEquals(1, it.getInt(3))
            assertTrue(it.moveToNext())
            assertNull(it.getString(1))
            assertTrue(it.getLong(2) > firstCreatedAt)
        }
        db.query("SELECT cardId FROM card_month_status").use {
            assertTrue(it.moveToFirst())
            assertEquals(cardId, it.getString(0))
        }
        db.query("SELECT COUNT(*) FROM incomes WHERE pendingSync = 1").use { it.moveToFirst(); assertEquals(1, it.getInt(0)) }
        db.query("SELECT COUNT(*) FROM custom_categories WHERE pendingSync = 1").use { it.moveToFirst(); assertEquals(1, it.getInt(0)) }
        db.close()
    }

    private companion object {
        const val DB_NAME = "migration-test"
        val UUID_REGEX = Regex("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$")
    }
}
