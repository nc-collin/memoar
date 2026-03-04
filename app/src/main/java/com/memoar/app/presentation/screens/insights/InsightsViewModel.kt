package com.memoar.app.presentation.screens.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memoar.app.domain.model.MoodCount
import com.memoar.app.domain.usecase.GetMoodDistributionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class InsightsPeriod(val label: String) {
    THIS_MONTH("This Month"),
    LAST_30("Last 30 Days"),
    ALL_TIME("All Time")
}

data class InsightsUiState(
    val distribution: List<MoodCount> = emptyList(),
    val period: InsightsPeriod = InsightsPeriod.THIS_MONTH,
    val isLoading: Boolean = true,
    val totalEntries: Int = 0,
)

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val getMoodDistributionUseCase: GetMoodDistributionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()

    init { loadDistribution(InsightsPeriod.THIS_MONTH) }

    fun setPeriod(period: InsightsPeriod) { loadDistribution(period) }

    private fun loadDistribution(period: InsightsPeriod) {
        _uiState.update { it.copy(period = period, isLoading = true) }
        val today = LocalDate.now()
        val (start, end) = when (period) {
            InsightsPeriod.THIS_MONTH -> today.withDayOfMonth(1) to today
            InsightsPeriod.LAST_30   -> today.minusDays(30) to today
            InsightsPeriod.ALL_TIME  -> LocalDate.of(2020, 1, 1) to today
        }
        viewModelScope.launch {
            getMoodDistributionUseCase(start, end).collect { data ->
                _uiState.update { it.copy(distribution = data, isLoading = false, totalEntries = data.sumOf { m -> m.count }) }
            }
        }
    }
}
