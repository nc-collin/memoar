package com.memoar.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.memoar.app.data.local.entity.HighlightEntity
import com.memoar.app.data.local.entity.JournalEntryEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

data class CalendarDayInfoEntity(val date: LocalDate, val mood: String)
data class MoodCountEntity(val mood: String, val count: Int)

@Dao
interface JournalEntryDao {

    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries WHERE date = :date LIMIT 1")
    suspend fun getEntryByDate(date: LocalDate): JournalEntryEntity?

    @Query("SELECT * FROM highlights WHERE entryId = :entryId ORDER BY orderIndex ASC")
    suspend fun getHighlightsForEntry(entryId: Long): List<HighlightEntity>

    @Query("SELECT * FROM highlights WHERE entryId IN (:entryIds) ORDER BY orderIndex ASC")
    suspend fun getHighlightsForEntries(entryIds: List<Long>): List<HighlightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlights(highlights: List<HighlightEntity>)

    @Query("DELETE FROM highlights WHERE entryId = :entryId")
    suspend fun deleteHighlightsForEntry(entryId: Long)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)

    @Query("SELECT text FROM highlights ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomHighlightText(): String?

    @Query("SELECT date, mood FROM journal_entries WHERE date BETWEEN :start AND :end ORDER BY date ASC")
    fun getEntriesForMonth(start: LocalDate, end: LocalDate): Flow<List<CalendarDayInfoEntity>>

    @Query("SELECT mood, COUNT(*) as count FROM journal_entries WHERE date BETWEEN :start AND :end GROUP BY mood")
    fun getMoodDistribution(start: LocalDate, end: LocalDate): Flow<List<MoodCountEntity>>

    @Query("SELECT date FROM journal_entries ORDER BY date DESC")
    fun getAllDatesDescending(): Flow<List<LocalDate>>

    @Transaction
    suspend fun saveEntryWithHighlights(
        entry: JournalEntryEntity,
        highlights: List<HighlightEntity>
    ): Long {
        val existingEntry = getEntryByDate(entry.date)
        val entryId = if (existingEntry != null) {
            deleteHighlightsForEntry(existingEntry.id)
            insertEntry(entry.copy(id = existingEntry.id))
        } else {
            insertEntry(entry)
        }
        val highlightsWithEntryId = highlights.map { it.copy(id = 0, entryId = entryId) }
        insertHighlights(highlightsWithEntryId)
        return entryId
    }
}
