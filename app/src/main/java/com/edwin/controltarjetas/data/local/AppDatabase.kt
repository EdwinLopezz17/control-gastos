package com.edwin.controltarjetas.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.edwin.controltarjetas.data.local.dao.CardDao
import com.edwin.controltarjetas.data.local.dao.CardMonthStatusDao
import com.edwin.controltarjetas.data.local.dao.CustomCategoryDao
import com.edwin.controltarjetas.data.local.dao.ExpenseDao
import com.edwin.controltarjetas.data.local.dao.IncomeDao
import com.edwin.controltarjetas.data.local.entity.CardEntity
import com.edwin.controltarjetas.data.local.entity.CardMonthStatusEntity
import com.edwin.controltarjetas.data.local.entity.CustomCategoryEntity
import com.edwin.controltarjetas.data.local.entity.ExpenseEntity
import com.edwin.controltarjetas.data.local.entity.IncomeEntity

@Database(
    entities = [CardEntity::class, ExpenseEntity::class, CardMonthStatusEntity::class, IncomeEntity::class, CustomCategoryEntity::class],
    version = 5,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
    ],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun cardMonthStatusDao(): CardMonthStatusDao
    abstract fun incomeDao(): IncomeDao
    abstract fun customCategoryDao(): CustomCategoryDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "control_tarjetas.db")
                .addMigrations(MIGRATION_4_5)
                .build()
    }
}
