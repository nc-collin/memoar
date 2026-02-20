package com.memoar.app.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.usecase.GetJournalEntriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val entries: List<JournalEntry> = emptyList(),
    val isLoading: Boolean = true,
    val selectedEntry: JournalEntry? = null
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
                _uiState.update {
                    it.copy(entries = entries, isLoading = false)
                }
            }
        }
    }

    fun selectEntry(entry: JournalEntry?) {
        _uiState.update { it.copy(selectedEntry = entry) }
    }
}
