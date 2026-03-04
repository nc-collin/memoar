package com.memoar.app.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.presentation.theme.MemoarTheme
import com.memoar.app.presentation.theme.DustyRose
import com.memoar.app.presentation.util.DateUtils

@Composable
fun DayStoryCard(
    entry: JournalEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    Surface(
        shape = MemoarTheme.shapes.large,
        color = MemoarTheme.colors.surface,
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = entry.mood.color.copy(alpha = 0.2f),
                shape = MemoarTheme.shapes.large
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Location and date
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.location != null) {
                    Text(
                        text = "\uD83D\uDCCD ${entry.location}",
                        style = MemoarTheme.typography.label,
                        color = MemoarTheme.colors.onSurfaceVariant
                    )
                    Text(
                        text = "  \u2022  ",
                        style = MemoarTheme.typography.label,
                        color = MemoarTheme.colors.onSurfaceVariant
                    )
                }
                Text(
                    text = DateUtils.formatFullDate(entry.date),
                    style = MemoarTheme.typography.label,
                    color = MemoarTheme.colors.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mood
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.mood.emoji,
                    style = MemoarTheme.typography.title
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.mood.label,
                    style = MemoarTheme.typography.title,
                    color = entry.mood.color
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.15f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Highlights
            entry.highlights.forEach { highlight ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "\u2B50",
                        style = MemoarTheme.typography.body,
                        color = DustyRose
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = highlight.text,
                            style = MemoarTheme.typography.body,
                            color = MemoarTheme.colors.onBackground,
                            maxLines = if (compact) 1 else Int.MAX_VALUE,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (highlight.category != null) {
                            Text(
                                text = "${highlight.category.emoji} ${highlight.category.label}",
                                style = MemoarTheme.typography.caption,
                                color = MemoarTheme.colors.onSurfaceVariant
                            )
                        }
                    }
                    if (highlight.photoUri != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        AsyncImage(
                            model = highlight.photoUri,
                            contentDescription = "Highlight photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(MemoarTheme.shapes.small)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.15f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Gratitude
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "\uD83D\uDE4F",
                    style = MemoarTheme.typography.body
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.gratitudeText,
                    style = MemoarTheme.typography.body,
                    color = MemoarTheme.colors.onSurface,
                    maxLines = if (compact) 2 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
