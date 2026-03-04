package com.memoar.app.domain.usecase

import com.memoar.app.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetAllDatesUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    operator fun invoke(): Flow<List<LocalDate>> = repository.getAllDatesDescending()
}
