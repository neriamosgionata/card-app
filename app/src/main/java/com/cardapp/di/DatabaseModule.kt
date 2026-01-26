package com.cardapp.di

import android.content.Context
import androidx.room.Room
import com.cardapp.data.local.dao.CategoryDao
import com.cardapp.data.local.dao.CodeDao
import com.cardapp.data.local.database.CardAppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): CardAppDatabase {
        return Room.databaseBuilder(
            context,
            CardAppDatabase::class.java,
            CardAppDatabase.DATABASE_NAME
        )
            .addMigrations(CardAppDatabase.MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideCodeDao(database: CardAppDatabase): CodeDao {
        return database.codeDao()
    }

    @Provides
    @Singleton
    fun provideCategoryDao(database: CardAppDatabase): CategoryDao {
        return database.categoryDao()
    }
}
