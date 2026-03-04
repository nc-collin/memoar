package com.memoar.app.domain.repository

import com.memoar.app.domain.model.CalendarDayInfo
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.model.MoodCount
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface JournalRepository {
    fun getAllEntries(): Flow<List<JournalEntry>>
    suspend fun getEntryByDate(date: LocalDate): JournalEntry?
    suspend fun saveEntry(entry: JournalEntry)
    suspend fun deleteEntry(id: Long)
    suspend fun getRandomHighlight(): String?
    fun getEntriesForMonth(start: LocalDate, end: LocalDate): Flow<List<CalendarDayInfo>>
    fun getMoodDistribution(start: LocalDate, end: LocalDate): Flow<List<MoodCount>>
    fun getAllDatesDescending(): Flow<List<LocalDate>>
}
