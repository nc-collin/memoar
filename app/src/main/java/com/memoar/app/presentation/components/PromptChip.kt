package com.memoar.app.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.memoar.app.presentation.theme.MemoarTheme

@Composable
fun PromptChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MemoarTheme.colors.primary else MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.3f)

    Surface(
        shape = MemoarTheme.shapes.small,
        color = MemoarTheme.colors.surface,
        modifier = modifier
            .border(
                width = 1.dp,
                color = borderColor,
                shape = MemoarTheme.shapes.small
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MemoarTheme.typography.label,
            color = if (isSelected) MemoarTheme.colors.primary else MemoarTheme.colors.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
