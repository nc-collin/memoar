package com.memoar.app.data.repository

import com.memoar.app.data.local.dao.JournalEntryDao
import com.memoar.app.data.local.entity.HighlightEntity
import com.memoar.app.data.local.entity.JournalEntryEntity
import com.memoar.app.domain.model.CalendarDayInfo
import com.memoar.app.domain.model.Category
import com.memoar.app.domain.model.Highlight
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.model.Mood
import com.memoar.app.domain.model.MoodCount
import com.memoar.app.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class JournalRepositoryImpl @Inject constructor(
    private val dao: JournalEntryDao
) : JournalRepository {

    override fun getAllEntries(): Flow<List<JournalEntry>> {
        return dao.getAllEntries().map { entities ->
            if (entities.isEmpty()) return@map emptyList()
            val entryIds = entities.map { it.id }
            val allHighlights = dao.getHighlightsForEntries(entryIds)
            val highlightsByEntry = allHighlights.groupBy { it.entryId }
            entities.map { entity ->
                entity.toDomain(highlightsByEntry[entity.id] ?: emptyList())
            }
        }
    }

    override suspend fun getEntryByDate(date: LocalDate): JournalEntry? {
        val entity = dao.getEntryByDate(date) ?: return null
        val highlights = dao.getHighlightsForEntry(entity.id)
        return entity.toDomain(highlights)
    }

    override suspend fun saveEntry(entry: JournalEntry) {
        val entryEntity = JournalEntryEntity(
            id = entry.id,
            date = entry.date,
            mood = entry.mood.name,
            gratitudeText = entry.gratitudeText,
            location = entry.location,
            createdAt = entry.createdAt,
            updatedAt = entry.updatedAt
        )
        val highlightEntities = entry.highlights.map { highlight ->
            HighlightEntity(
                id = highlight.id,
                entryId = entry.id,
                text = highlight.text,
                category = highlight.category?.name,
                photoUri = highlight.photoUri,
                orderIndex = highlight.orderIndex
            )
        }
        dao.saveEntryWithHighlights(entryEntity, highlightEntities)
    }

    override suspend fun deleteEntry(id: Long) {
        dao.deleteEntry(id)
    }

    override suspend fun getRandomHighlight(): String? {
        return dao.getRandomHighlightText()
    }

    override fun getEntriesForMonth(start: LocalDate, end: LocalDate): Flow<List<CalendarDayInfo>> {
        return dao.getEntriesForMonth(start, end).map { entities ->
            entities.mapNotNull { entity ->
                try {
                    CalendarDayInfo(date = entity.date, mood = Mood.valueOf(entity.mood))
                } catch (e: IllegalArgumentException) { null }
            }
        }
    }

    override fun getMoodDistribution(start: LocalDate, end: LocalDate): Flow<List<MoodCount>> {
        return dao.getMoodDistribution(start, end).map { entities ->
            entities.mapNotNull { entity ->
                try {
                    MoodCount(mood = Mood.valueOf(entity.mood), count = entity.count)
                } catch (e: IllegalArgumentException) { null }
            }.sortedByDescending { it.count }
        }
    }

    override fun getAllDatesDescending(): Flow<List<LocalDate>> {
        return dao.getAllDatesDescending()
    }

    private fun JournalEntryEntity.toDomain(highlights: List<HighlightEntity>): JournalEntry {
        return JournalEntry(
            id = id,
            date = date,
            mood = Mood.valueOf(mood),
            highlights = highlights.map { it.toDomain() },
            gratitudeText = gratitudeText,
            location = location,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun HighlightEntity.toDomain(): Highlight {
        return Highlight(
            id = id,
            text = text,
            category = category?.let { Category.valueOf(it) },
            photoUri = photoUri,
            orderIndex = orderIndex
        )
    }
}
