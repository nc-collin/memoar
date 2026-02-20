package com.memoar.app.presentation.screens.entry

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.memoar.app.presentation.screens.entry.steps.GratitudeStep
import com.memoar.app.presentation.screens.entry.steps.HighlightsStep
import com.memoar.app.presentation.screens.entry.steps.MoodStep
import com.memoar.app.presentation.screens.entry.steps.SummaryStep
import com.memoar.app.presentation.theme.MemoarTheme

@Composable
fun EntryFlowScreen(
    onNavigateBack: () -> Unit,
    viewModel: EntryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MemoarTheme.colors.background)
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Progress indicator
        StepProgressBar(
            currentStep = uiState.currentStep,
            totalSteps = uiState.totalSteps,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        )

        // Step content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = uiState.currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                    } else {
                        slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                    }
                },
                label = "step_transition"
            ) { step ->
                when (step) {
                    0 -> MoodStep(
                        selectedMood = uiState.mood,
                        onMoodSelected = viewModel::selectMood
                    )
                    1 -> HighlightsStep(
                        highlights = uiState.highlights,
                        prompts = viewModel.promptsForSession,
                        onTextChange = viewModel::updateHighlightText,
                        onCategorySelected = viewModel::updateHighlightCategory,
                        onPhotoSelected = { index, uri ->
                            viewModel.updateHighlightPhoto(index, uri)
                        },
                        onAddHighlight = viewModel::addHighlight,
                        onRemoveHighlight = viewModel::removeHighlight
                    )
                    2 -> GratitudeStep(
                        text = uiState.gratitudeText,
                        onTextChange = viewModel::updateGratitude
                    )
                    3 -> {
                        val mood = uiState.mood
                        if (mood != null) {
                            SummaryStep(
                                mood = mood,
                                highlights = uiState.highlights,
                                gratitudeText = uiState.gratitudeText,
                                location = uiState.location,
                                onLocationChange = viewModel::updateLocation,
                                onSave = viewModel::saveEntry,
                                onEdit = { viewModel.goToStep(0) },
                                isSaving = uiState.isSaving
                            )
                        }
                    }
                }
            }
        }

        // Navigation buttons (hidden on summary step - it has its own save/edit)
        if (uiState.currentStep < 3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.currentStep > 0) {
                    TextButton(onClick = viewModel::previousStep) {
                        Text(
                            text = "Back",
                            style = MemoarTheme.typography.label,
                            color = MemoarTheme.colors.onSurfaceVariant
                        )
                    }
                } else {
                    TextButton(onClick = onNavigateBack) {
                        Text(
                            text = "Cancel",
                            style = MemoarTheme.typography.label,
                            color = MemoarTheme.colors.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = viewModel::nextStep,
                    enabled = uiState.canProceedFromStep,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MemoarTheme.colors.primary,
                        contentColor = MemoarTheme.colors.background,
                        disabledContainerColor = MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.3f),
                        disabledContentColor = MemoarTheme.colors.onSurfaceVariant
                    ),
                    shape = MemoarTheme.shapes.small
                ) {
                    Text(
                        text = "Next",
                        style = MemoarTheme.typography.label
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StepProgressBar(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(totalSteps) { step ->
            val color = if (step <= currentStep) {
                MemoarTheme.colors.primary
            } else {
                MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.3f)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}
