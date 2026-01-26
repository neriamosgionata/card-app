package com.cardapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cardapp.data.local.dao.CategoryDao
import com.cardapp.data.local.dao.CodeDao
import com.cardapp.data.local.entity.CategoryEntity
import com.cardapp.data.local.entity.CodeEntity

@Database(
    entities = [
        CodeEntity::class,
        CategoryEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class CardAppDatabase : RoomDatabase() {
    abstract fun codeDao(): CodeDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        const val DATABASE_NAME = "cardapp.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE codes ADD COLUMN iconUri TEXT")
            }
        }
    }
}
