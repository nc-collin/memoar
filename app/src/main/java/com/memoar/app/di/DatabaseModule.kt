package com.memoar.app.di

import android.content.Context
import androidx.room.Room
import com.memoar.app.data.local.MemoarDatabase
import com.memoar.app.data.local.dao.JournalEntryDao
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
    fun provideDatabase(@ApplicationContext context: Context): MemoarDatabase {
        return Room.databaseBuilder(
            context,
            MemoarDatabase::class.java,
            "memoar_database"
        ).build()
    }

    @Provides
    fun provideJournalEntryDao(database: MemoarDatabase): JournalEntryDao {
        return database.journalEntryDao()
    }
}
