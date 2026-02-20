package com.memoar.app.domain.usecase

import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetJournalEntriesUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    operator fun invoke(): Flow<List<JournalEntry>> {
        return repository.getAllEntries()
    }
}
