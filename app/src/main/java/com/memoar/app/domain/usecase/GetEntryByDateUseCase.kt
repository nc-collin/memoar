package com.memoar.app.domain.usecase

import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.repository.JournalRepository
import java.time.LocalDate
import javax.inject.Inject

class GetEntryByDateUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(date: LocalDate): JournalEntry? {
        return repository.getEntryByDate(date)
    }
}
