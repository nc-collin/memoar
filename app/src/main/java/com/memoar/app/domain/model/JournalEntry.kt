package com.memoar.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

data class JournalEntry(
    val id: Long = 0,
    val date: LocalDate,
    val mood: Mood,
    val highlights: List<Highlight>,
    val gratitudeText: String,
    val location: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
