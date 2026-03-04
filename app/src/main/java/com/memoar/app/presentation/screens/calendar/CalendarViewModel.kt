package com.memoar.app.presentation.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memoar.app.domain.model.CalendarDayInfo
import com.memoar.app.domain.usecase.GetEntriesForMonthUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class CalendarUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val entries: List<CalendarDayInfo> = emptyList(),
    val isLoading: Boolean = true,
    val totalEntries: Int = 0,
    val streakCount: Int = 0,
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getEntriesForMonthUseCase: GetEntriesForMonthUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init { loadMonth(YearMonth.now()) }

    fun previousMonth() { loadMonth(_uiState.value.currentMonth.minusMonths(1)) }
    fun nextMonth()     { loadMonth(_uiState.value.currentMonth.plusMonths(1)) }

    private fun loadMonth(month: YearMonth) {
        _uiState.update { it.copy(currentMonth = month, isLoading = true) }
        viewModelScope.launch {
            val start = month.atDay(1)
            val end   = month.atEndOfMonth()
            getEntriesForMonthUseCase(start, end).collect { entries ->
                _uiState.update { it.copy(entries = entries, isLoading = false, totalEntries = entries.size) }
            }
        }
    }
}
