package com.memoar.app.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.memoar.app.domain.model.Category
import com.memoar.app.presentation.theme.MemoarTheme

@Composable
fun CategoryTag(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MemoarTheme.colors.primary else MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.2f)
    val bgColor = if (isSelected) MemoarTheme.colors.primary.copy(alpha = 0.1f) else MemoarTheme.colors.surface

    Surface(
        shape = MemoarTheme.shapes.small,
        color = bgColor,
        modifier = modifier
            .border(
                width = 1.dp,
                color = borderColor,
                shape = MemoarTheme.shapes.small
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = category.emoji,
                style = MemoarTheme.typography.caption
            )
            Text(
                text = category.label,
                style = MemoarTheme.typography.caption,
                color = if (isSelected) MemoarTheme.colors.primary else MemoarTheme.colors.onSurface
            )
        }
    }
}
