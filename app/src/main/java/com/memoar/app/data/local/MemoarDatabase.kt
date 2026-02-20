package com.memoar.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.memoar.app.data.local.dao.JournalEntryDao
import com.memoar.app.data.local.entity.HighlightEntity
import com.memoar.app.data.local.entity.JournalEntryEntity

@Database(
    entities = [JournalEntryEntity::class, HighlightEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class MemoarDatabase : RoomDatabase() {
    abstract fun journalEntryDao(): JournalEntryDao
}
