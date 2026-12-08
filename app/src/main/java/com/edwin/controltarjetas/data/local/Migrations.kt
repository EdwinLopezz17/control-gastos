package com.edwin.controltarjetas.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private const val UUID_SQL =
    "lower(hex(randomblob(4)) || '-' || hex(randomblob(2)) || '-4' || substr(hex(randomblob(2)), 2) || '-' || " +
        "substr('89ab', 1 + (abs(random()) % 4), 1) || substr(hex(randomblob(2)), 2) || '-' || hex(randomblob(6)))"

private val SCHEMA_5 = listOf(
    "CREATE TABLE IF NOT EXISTS `cards` (`id` TEXT NOT NULL, `alias` TEXT NOT NULL, `bank` TEXT NOT NULL, `lastDigits` TEXT NOT NULL, `creditLimit` REAL NOT NULL, `statementDay` INTEGER NOT NULL, `paymentDueDay` INTEGER NOT NULL, `requiresMonthlyUse` INTEGER NOT NULL, `reminderDaysBefore` INTEGER NOT NULL, `membershipMonth` INTEGER, `membershipDay` INTEGER, `membershipReminderDays` INTEGER NOT NULL DEFAULT 7, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `deletedAt` INTEGER, `pendingSync` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
    "CREATE INDEX IF NOT EXISTS `index_cards_pendingSync` ON `cards` (`pendingSync`)",
    "CREATE TABLE IF NOT EXISTS `expenses` (`id` TEXT NOT NULL, `cardId` TEXT, `amount` REAL NOT NULL, `description` TEXT NOT NULL, `epochDay` INTEGER NOT NULL, `kind` TEXT NOT NULL DEFAULT 'OTRO', `category` TEXT NOT NULL DEFAULT '', `subcategory` TEXT NOT NULL DEFAULT '', `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `deletedAt` INTEGER, `pendingSync` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
    "CREATE INDEX IF NOT EXISTS `index_expenses_cardId` ON `expenses` (`cardId`)",
    "CREATE INDEX IF NOT EXISTS `index_expenses_epochDay` ON `expenses` (`epochDay`)",
    "CREATE INDEX IF NOT EXISTS `index_expenses_pendingSync` ON `expenses` (`pendingSync`)",
    "CREATE TABLE IF NOT EXISTS `card_month_status` (`cardId` TEXT NOT NULL, `yearMonth` TEXT NOT NULL, `markedAsUsed` INTEGER NOT NULL, `paid` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `deletedAt` INTEGER, `pendingSync` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`cardId`, `yearMonth`))",
    "CREATE INDEX IF NOT EXISTS `index_card_month_status_yearMonth` ON `card_month_status` (`yearMonth`)",
    "CREATE INDEX IF NOT EXISTS `index_card_month_status_pendingSync` ON `card_month_status` (`pendingSync`)",
    "CREATE TABLE IF NOT EXISTS `incomes` (`id` TEXT NOT NULL, `amount` REAL NOT NULL, `source` TEXT NOT NULL, `epochDay` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `deletedAt` INTEGER, `pendingSync` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
    "CREATE INDEX IF NOT EXISTS `index_incomes_epochDay` ON `incomes` (`epochDay`)",
    "CREATE INDEX IF NOT EXISTS `index_incomes_pendingSync` ON `incomes` (`pendingSync`)",
    "CREATE TABLE IF NOT EXISTS `custom_categories` (`name` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, `deletedAt` INTEGER, `pendingSync` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`name`))",
    "CREATE INDEX IF NOT EXISTS `index_custom_categories_pendingSync` ON `custom_categories` (`pendingSync`)",
)

private val LEGACY_TABLES = listOf("expenses", "card_month_status", "cards", "incomes", "custom_categories")

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val now = System.currentTimeMillis()

        LEGACY_TABLES.forEach { db.execSQL("ALTER TABLE `$it` RENAME TO `${it}_v4`") }
        legacyIndexNames(db).forEach { db.execSQL("DROP INDEX `$it`") }
        db.execSQL("CREATE TEMP TABLE card_ids AS SELECT id AS oldId, $UUID_SQL AS newId FROM cards_v4")
        SCHEMA_5.forEach(db::execSQL)

        db.execSQL(
            """INSERT INTO cards (id, alias, bank, lastDigits, creditLimit, statementDay, paymentDueDay, requiresMonthlyUse,
               reminderDaysBefore, membershipMonth, membershipDay, membershipReminderDays, createdAt, updatedAt, deletedAt, pendingSync)
               SELECT m.newId, alias, bank, lastDigits, creditLimit, statementDay, paymentDueDay, requiresMonthlyUse,
               reminderDaysBefore, membershipMonth, membershipDay, membershipReminderDays, $now, $now, NULL, 1
               FROM cards_v4 c JOIN card_ids m ON m.oldId = c.id""",
        )
        // createdAt keeps the old autoincrement order so same-day expenses still list newest first.
        db.execSQL(
            """INSERT INTO expenses (id, cardId, amount, description, epochDay, kind, category, subcategory,
               createdAt, updatedAt, deletedAt, pendingSync)
               SELECT $UUID_SQL, m.newId, amount, description, epochDay, kind, category, subcategory,
               $now - (SELECT MAX(id) FROM expenses_v4) + e.id, $now, NULL, 1
               FROM expenses_v4 e LEFT JOIN card_ids m ON m.oldId = e.cardId""",
        )
        db.execSQL(
            """INSERT INTO incomes (id, amount, source, epochDay, createdAt, updatedAt, deletedAt, pendingSync)
               SELECT $UUID_SQL, amount, source, epochDay, $now - (SELECT MAX(id) FROM incomes_v4) + i.id, $now, NULL, 1
               FROM incomes_v4 i""",
        )
        db.execSQL(
            """INSERT INTO card_month_status (cardId, yearMonth, markedAsUsed, paid, updatedAt, deletedAt, pendingSync)
               SELECT m.newId, yearMonth, markedAsUsed, paid, $now, NULL, 1
               FROM card_month_status_v4 s JOIN card_ids m ON m.oldId = s.cardId""",
        )
        db.execSQL(
            """INSERT INTO custom_categories (name, updatedAt, deletedAt, pendingSync)
               SELECT name, $now, NULL, 1 FROM custom_categories_v4""",
        )

        LEGACY_TABLES.forEach { db.execSQL("DROP TABLE `${it}_v4`") }
        db.execSQL("DROP TABLE temp.card_ids")
    }

    private fun legacyIndexNames(db: SupportSQLiteDatabase): List<String> {
        val placeholders = LEGACY_TABLES.joinToString { "?" }
        return db.query(
            "SELECT name FROM sqlite_master WHERE type = 'index' AND sql IS NOT NULL AND tbl_name IN ($placeholders)",
            LEGACY_TABLES.map { "${it}_v4" }.toTypedArray(),
        ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }
    }
}
