package com.memoar.app.domain.usecase

import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.repository.JournalRepository
import javax.inject.Inject

class SaveJournalEntryUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(entry: JournalEntry) {
        repository.saveEntry(entry)
    }
}
