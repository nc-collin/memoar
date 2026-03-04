package com.memoar.app.domain.model

import java.time.LocalDate

data class CalendarDayInfo(
    val date: LocalDate,
    val mood: Mood
)
