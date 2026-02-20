package com.memoar.app.presentation.screens.entry.steps

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.memoar.app.domain.model.Highlight
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.domain.model.Mood
import com.memoar.app.presentation.components.DayStoryCard
import com.memoar.app.presentation.components.HighlightState
import com.memoar.app.presentation.theme.MemoarTheme
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
fun SummaryStep(
    mood: Mood,
    highlights: List<HighlightState>,
    gratitudeText: String,
    location: String?,
    onLocationChange: (String) -> Unit,
    onSave: () -> Unit,
    onEdit: () -> Unit,
    isSaving: Boolean,
    modifier: Modifier = Modifier
) {
    val previewEntry = JournalEntry(
        date = LocalDate.now(),
        mood = mood,
        highlights = highlights
            .filter { it.text.isNotBlank() }
            .mapIndexed { index, hs ->
                Highlight(
                    text = hs.text,
                    category = hs.category,
                    photoUri = hs.photoUri,
                    orderIndex = index
                )
            },
        gratitudeText = gratitudeText,
        location = location,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Your Day \u2728",
            style = MemoarTheme.typography.headline,
            color = MemoarTheme.colors.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Location input
        TextField(
            value = location ?: "",
            onValueChange = onLocationChange,
            placeholder = {
                Text(
                    "Add your city (optional)",
                    color = MemoarTheme.colors.onSurfaceVariant,
                    style = MemoarTheme.typography.caption
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = MemoarTheme.colors.onSurface,
                unfocusedTextColor = MemoarTheme.colors.onSurface,
                cursorColor = MemoarTheme.colors.primary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            textStyle = MemoarTheme.typography.caption.copy(
                textAlign = TextAlign.Center
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .clip(MemoarTheme.shapes.small)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Day Story Card preview
        DayStoryCard(
            entry = previewEntry,
            onClick = { },
            compact = false
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Save button
        Button(
            onClick = onSave,
            enabled = !isSaving,
            colors = ButtonDefaults.buttonColors(
                containerColor = MemoarTheme.colors.primary,
                contentColor = MemoarTheme.colors.background
            ),
            shape = MemoarTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isSaving) "Saving..." else "Save",
                style = MemoarTheme.typography.title,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Edit button
        TextButton(onClick = onEdit) {
            Text(
                text = "Edit",
                style = MemoarTheme.typography.label,
                color = MemoarTheme.colors.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
