package com.memoar.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.memoar.app.domain.model.JournalEntry
import com.memoar.app.presentation.theme.MemoarTheme
import com.memoar.app.presentation.util.DateUtils

@Composable
fun DayPostCard(
    entry: JournalEntry,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val mood = entry.mood
    val frameAlpha = MemoarTheme.colors.moodFrameAlpha
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            mood.color.copy(alpha = frameAlpha),
            mood.gradientEnd.copy(alpha = frameAlpha)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 2.dp,
                brush = gradientBrush,
                shape = RoundedCornerShape(20.dp)
            )
            .background(MemoarTheme.colors.surface)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                mood.color.copy(alpha = 0.25f),
                                mood.color.copy(alpha = 0.10f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                MoodIcon(mood = mood, size = 20.dp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = mood.label,
                    style = MemoarTheme.typography.label,
                    color = mood.color,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = buildString {
                        entry.location?.let { append("$it • ") }
                        append(DateUtils.formatFullDate(entry.date))
                    },
                    style = MemoarTheme.typography.caption,
                    color = MemoarTheme.colors.onSurfaceVariant
                )
            }
        }

        // Highlight Carousel
        val highlights = entry.highlights
        if (highlights.isNotEmpty()) {
            val pagerState = rememberPagerState { highlights.size }

            HorizontalPager(state = pagerState) { page ->
                val highlight = highlights[page]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 5f)
                ) {
                    if (highlight.photoUri != null) {
                        AsyncImage(
                            model = highlight.photoUri,
                            contentDescription = highlight.text,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.6f)
                                        ),
                                        startY = 0.4f * Float.MAX_VALUE
                                    )
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            mood.color.copy(alpha = 0.15f),
                                            mood.gradientEnd.copy(alpha = 0.08f)
                                        )
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "★",
                                style = MemoarTheme.typography.caption,
                                color = MemoarTheme.colors.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = highlight.text,
                                style = MemoarTheme.typography.body,
                                color = if (highlight.photoUri != null) Color.White
                                        else MemoarTheme.colors.onBackground,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        highlight.category?.let { cat ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(mood.color.copy(alpha = 0.25f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${cat.emoji} ${cat.name.lowercase().replaceFirstChar { it.uppercase() }}",
                                    style = MemoarTheme.typography.caption,
                                    color = if (highlight.photoUri != null) Color.White
                                            else mood.color
                                )
                            }
                        }
                    }
                }
            }

            if (highlights.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(highlights.size) { index ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(
                                    width = if (pagerState.currentPage == index) 16.dp else 6.dp,
                                    height = 6.dp
                                )
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (pagerState.currentPage == index)
                                        MemoarTheme.colors.primary
                                    else
                                        MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Gratitude
        if (entry.gratitudeText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MemoarTheme.colors.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "🙏  ${entry.gratitudeText}",
                    style = MemoarTheme.typography.body,
                    color = MemoarTheme.colors.onSurface
                )
            }
        }
    }
}
