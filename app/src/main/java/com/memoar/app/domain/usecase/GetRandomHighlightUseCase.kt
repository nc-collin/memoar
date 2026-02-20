package com.memoar.app.domain.usecase

import com.memoar.app.domain.repository.JournalRepository
import javax.inject.Inject

class GetRandomHighlightUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(): String? {
        return repository.getRandomHighlight()
    }
}
