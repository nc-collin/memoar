package com.memoar.app.presentation.screens.entry.steps

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.memoar.app.domain.model.Category
import com.memoar.app.presentation.components.HighlightCard
import com.memoar.app.presentation.components.HighlightState
import com.memoar.app.presentation.theme.MemoarTheme

@Composable
fun HighlightsStep(
    highlights: List<HighlightState>,
    prompts: List<String>,
    onTextChange: (Int, String) -> Unit,
    onCategorySelected: (Int, Category?) -> Unit,
    onPhotoSelected: (Int, Uri?) -> Unit,
    onAddHighlight: () -> Unit,
    onRemoveHighlight: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "What went great today?",
            style = MemoarTheme.typography.headline,
            color = MemoarTheme.colors.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Add up to 3 highlights",
            style = MemoarTheme.typography.caption,
            color = MemoarTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        highlights.forEachIndexed { index, highlightState ->
            HighlightCard(
                state = highlightState,
                prompts = prompts,
                onTextChange = { onTextChange(index, it) },
                onCategorySelected = { onCategorySelected(index, it) },
                onPhotoSelected = { onPhotoSelected(index, it) },
                onRemove = if (highlights.size > 1) {
                    { onRemoveHighlight(index) }
                } else null
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (highlights.size < 3) {
            TextButton(onClick = onAddHighlight) {
                Text(
                    text = "+ Add another highlight",
                    style = MemoarTheme.typography.label,
                    color = MemoarTheme.colors.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
