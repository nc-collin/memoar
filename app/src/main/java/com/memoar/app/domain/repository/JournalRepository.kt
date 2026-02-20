package com.memoar.app.domain.repository

import com.memoar.app.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface JournalRepository {
    fun getAllEntries(): Flow<List<JournalEntry>>
    suspend fun getEntryByDate(date: LocalDate): JournalEntry?
    suspend fun saveEntry(entry: JournalEntry)
    suspend fun deleteEntry(id: Long)
    suspend fun getRandomHighlight(): String?
}
