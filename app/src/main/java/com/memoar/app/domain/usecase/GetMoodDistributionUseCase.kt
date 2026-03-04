package com.memoar.app.domain.usecase

import com.memoar.app.domain.model.MoodCount
import com.memoar.app.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetMoodDistributionUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    operator fun invoke(start: LocalDate, end: LocalDate): Flow<List<MoodCount>> =
        repository.getMoodDistribution(start, end)
}
