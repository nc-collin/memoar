package com.memoar.app.domain.usecase

import com.memoar.app.domain.model.CalendarDayInfo
import com.memoar.app.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetEntriesForMonthUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    operator fun invoke(start: LocalDate, end: LocalDate): Flow<List<CalendarDayInfo>> =
        repository.getEntriesForMonth(start, end)
}
