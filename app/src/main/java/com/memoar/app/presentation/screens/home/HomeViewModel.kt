package com.memoar.app.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memoar.app.domain.model.Category
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.model.Mood
import com.memoar.app.domain.usecase.GetJournalEntriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class DateFilter { ALL, THIS_WEEK, THIS_MONTH, LAST_30_DAYS }

data class HomeUiState(
    val allEntries: List<JournalEntry>      = emptyList(),
    val filteredEntries: List<JournalEntry> = emptyList(),
    val isLoading: Boolean                  = true,
    val selectedEntry: JournalEntry?        = null,
    val searchQuery: String                 = "",
    val selectedMoods: Set<Mood>            = emptySet(),
    val selectedCategories: Set<Category>   = emptySet(),
    val dateFilter: DateFilter              = DateFilter.ALL,
    val isSearchActive: Boolean             = false,
    val streakCount: Int                    = 0,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getJournalEntriesUseCase: GetJournalEntriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getJournalEntriesUseCase().collect { entries ->
                _uiState.update { state ->
                    val filtered = applyFilters(entries, state)
                    state.copy(
                        allEntries      = entries,
                        filteredEntries = filtered,
                        isLoading       = false,
                        streakCount     = calculateStreak(entries)
                    )
                }
            }
        }
    }

    fun selectEntry(entry: JournalEntry?) = _uiState.update { it.copy(selectedEntry = entry) }

    fun setSearchQuery(query: String) = updateFilters { it.copy(searchQuery = query) }

    fun toggleMoodFilter(mood: Mood) = updateFilters { state ->
        val moods = if (mood in state.selectedMoods)
            state.selectedMoods - mood else state.selectedMoods + mood
        state.copy(selectedMoods = moods)
    }

    fun toggleCategoryFilter(category: Category) = updateFilters { state ->
        val cats = if (category in state.selectedCategories)
            state.selectedCategories - category else state.selectedCategories + category
        state.copy(selectedCategories = cats)
    }

    fun setDateFilter(filter: DateFilter) = updateFilters { it.copy(dateFilter = filter) }

    fun clearFilters() = updateFilters {
        it.copy(
            searchQuery        = "",
            selectedMoods      = emptySet(),
            selectedCategories = emptySet(),
            dateFilter         = DateFilter.ALL
        )
    }

    fun toggleSearch() = _uiState.update { it.copy(isSearchActive = !it.isSearchActive) }

    private fun updateFilters(transform: (HomeUiState) -> HomeUiState) {
        _uiState.update { state ->
            val newState = transform(state)
            newState.copy(filteredEntries = applyFilters(newState.allEntries, newState))
        }
    }

    private fun applyFilters(entries: List<JournalEntry>, state: HomeUiState): List<JournalEntry> {
        val cutoff: LocalDate? = when (state.dateFilter) {
            DateFilter.THIS_WEEK    -> LocalDate.now().minusDays(7)
            DateFilter.THIS_MONTH   -> LocalDate.now().withDayOfMonth(1)
            DateFilter.LAST_30_DAYS -> LocalDate.now().minusDays(30)
            DateFilter.ALL          -> null
        }
        return entries.filter { entry ->
            val matchesMood     = state.selectedMoods.isEmpty() || entry.mood in state.selectedMoods
            val matchesDate     = cutoff == null || entry.date >= cutoff
            val matchesCategory = state.selectedCategories.isEmpty() ||
                entry.highlights.any { h -> h.category in state.selectedCategories }
            val matchesSearch   = state.searchQuery.isBlank() ||
                entry.highlights.any { h -> h.text.contains(state.searchQuery, ignoreCase = true) } ||
                entry.gratitudeText.contains(state.searchQuery, ignoreCase = true)
            matchesMood && matchesDate && matchesCategory && matchesSearch
        }
    }
}

fun calculateStreak(entries: List<JournalEntry>): Int {
    if (entries.isEmpty()) return 0
    val sorted = entries.sortedByDescending { it.date }
    val today  = LocalDate.now()
    if (sorted.first().date != today && sorted.first().date != today.minusDays(1)) return 0
    var streak = 1
    var currentDate = sorted.first().date
    for (i in 1 until sorted.size) {
        if (sorted[i].date == currentDate.minusDays(1)) {
            streak++
            currentDate = sorted[i].date
        } else break
    }
    return streak
}
