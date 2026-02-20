package com.memoar.app.presentation.screens.entry

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memoar.app.domain.model.Category
import com.memoar.app.domain.model.Highlight
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.model.Mood
import com.memoar.app.domain.usecase.GetEntryByDateUseCase
import com.memoar.app.domain.usecase.SaveJournalEntryUseCase
import com.memoar.app.presentation.components.HighlightState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

data class EntryUiState(
    val currentStep: Int = 0,
    val mood: Mood? = null,
    val highlights: List<HighlightState> = listOf(HighlightState()),
    val gratitudeText: String = "",
    val location: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isEditing: Boolean = false,
    val editingEntryId: Long = 0
) {
    val canProceedFromStep: Boolean
        get() = when (currentStep) {
            0 -> mood != null
            1 -> highlights.any { it.text.isNotBlank() }
            2 -> gratitudeText.isNotBlank()
            3 -> true
            else -> false
        }

    val totalSteps: Int get() = 4
}

@HiltViewModel
class EntryViewModel @Inject constructor(
    private val saveJournalEntryUseCase: SaveJournalEntryUseCase,
    private val getEntryByDateUseCase: GetEntryByDateUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryUiState())
    val uiState: StateFlow<EntryUiState> = _uiState.asStateFlow()

    private val allPrompts = listOf(
        "I'm proud that...",
        "I finished...",
        "I enjoyed...",
        "I helped...",
        "I learned...",
        "I overcame...",
        "Someone made me smile when...",
        "I took care of myself by...",
        "A small win today was...",
        "I stepped out of my comfort zone by..."
    )

    val promptsForSession: List<String> = allPrompts.shuffled().take(6)

    init {
        loadExistingEntry()
    }

    private fun loadExistingEntry() {
        viewModelScope.launch {
            val existing = getEntryByDateUseCase(LocalDate.now())
            if (existing != null) {
                _uiState.update {
                    it.copy(
                        mood = existing.mood,
                        highlights = existing.highlights.map { h ->
                            HighlightState(
                                text = h.text,
                                category = h.category,
                                photoUri = h.photoUri
                            )
                        }.ifEmpty { listOf(HighlightState()) },
                        gratitudeText = existing.gratitudeText,
                        location = existing.location,
                        isEditing = true,
                        editingEntryId = existing.id
                    )
                }
            }
        }
    }

    fun selectMood(mood: Mood) {
        _uiState.update { it.copy(mood = mood) }
    }

    fun updateHighlightText(index: Int, text: String) {
        _uiState.update { state ->
            val highlights = state.highlights.toMutableList()
            if (index in highlights.indices) {
                val prompt = allPrompts.find { text == it }
                highlights[index] = highlights[index].copy(
                    text = text,
                    selectedPrompt = prompt
                )
            }
            state.copy(highlights = highlights)
        }
    }

    fun updateHighlightCategory(index: Int, category: Category?) {
        _uiState.update { state ->
            val highlights = state.highlights.toMutableList()
            if (index in highlights.indices) {
                highlights[index] = highlights[index].copy(category = category)
            }
            state.copy(highlights = highlights)
        }
    }

    fun updateHighlightPhoto(index: Int, uri: Uri?) {
        viewModelScope.launch {
            val savedPath = uri?.let { copyPhotoToInternal(it, index) }
            _uiState.update { state ->
                val highlights = state.highlights.toMutableList()
                if (index in highlights.indices) {
                    highlights[index] = highlights[index].copy(photoUri = savedPath)
                }
                state.copy(highlights = highlights)
            }
        }
    }

    fun addHighlight() {
        _uiState.update { state ->
            if (state.highlights.size < 3) {
                state.copy(highlights = state.highlights + HighlightState())
            } else state
        }
    }

    fun removeHighlight(index: Int) {
        _uiState.update { state ->
            if (state.highlights.size > 1) {
                val highlights = state.highlights.toMutableList()
                highlights.removeAt(index)
                state.copy(highlights = highlights)
            } else state
        }
    }

    fun updateGratitude(text: String) {
        _uiState.update { it.copy(gratitudeText = text) }
    }

    fun updateLocation(location: String) {
        _uiState.update { it.copy(location = location.ifBlank { null }) }
    }

    fun goToStep(step: Int) {
        _uiState.update { it.copy(currentStep = step.coerceIn(0, 3)) }
    }

    fun nextStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(3)) }
    }

    fun previousStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    }

    fun saveEntry() {
        val state = _uiState.value
        val mood = state.mood ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val now = LocalDateTime.now()
            val entry = JournalEntry(
                id = if (state.isEditing) state.editingEntryId else 0,
                date = LocalDate.now(),
                mood = mood,
                highlights = state.highlights
                    .filter { it.text.isNotBlank() }
                    .mapIndexed { index, hs ->
                        Highlight(
                            text = hs.text,
                            category = hs.category,
                            photoUri = hs.photoUri,
                            orderIndex = index
                        )
                    },
                gratitudeText = state.gratitudeText,
                location = state.location,
                createdAt = now,
                updatedAt = now
            )

            saveJournalEntryUseCase(entry)
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    private fun copyPhotoToInternal(uri: Uri, index: Int): String? {
        return try {
            val photosDir = File(context.filesDir, "photos")
            if (!photosDir.exists()) photosDir.mkdirs()

            val today = LocalDate.now()
            val fileName = "${today}_${index}.jpg"
            val destFile = File(photosDir, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                BitmapFactory.decodeStream(input, null, options)

                val maxDimension = 1200
                var sampleSize = 1
                val width = options.outWidth
                val height = options.outHeight
                if (width > maxDimension || height > maxDimension) {
                    val halfWidth = width / 2
                    val halfHeight = height / 2
                    while (halfWidth / sampleSize >= maxDimension && halfHeight / sampleSize >= maxDimension) {
                        sampleSize *= 2
                    }
                }

                context.contentResolver.openInputStream(uri)?.use { input2 ->
                    val decodeOptions = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                    }
                    val bitmap = BitmapFactory.decodeStream(input2, null, decodeOptions)
                    bitmap?.let {
                        FileOutputStream(destFile).use { output ->
                            it.compress(Bitmap.CompressFormat.JPEG, 85, output)
                        }
                        it.recycle()
                    }
                }
            }

            destFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
