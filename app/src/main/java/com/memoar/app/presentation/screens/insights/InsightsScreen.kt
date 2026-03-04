package com.memoar.app.presentation.screens.insights

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.memoar.app.domain.model.Mood
import com.memoar.app.domain.model.MoodCount
import com.memoar.app.presentation.components.MoodIcon
import com.memoar.app.presentation.theme.MemoarTheme

@Composable
fun InsightsScreen(
    onNavigateBack: () -> Unit,
    viewModel: InsightsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MemoarTheme.colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MemoarTheme.colors.onBackground)
            }
            Text("Mood Insights", style = MemoarTheme.typography.headline, color = MemoarTheme.colors.onBackground)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InsightsPeriod.entries.forEach { period ->
                val isSelected = uiState.period == period
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) MemoarTheme.colors.primary.copy(alpha = 0.15f)
                            else MemoarTheme.colors.surfaceVariant
                        )
                        .clickable { viewModel.setPeriod(period) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = period.label,
                        style = MemoarTheme.typography.caption,
                        color = if (isSelected) MemoarTheme.colors.primary else MemoarTheme.colors.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.distribution.isEmpty() && !uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No entries yet for this period.",
                    style = MemoarTheme.typography.body,
                    color = MemoarTheme.colors.onSurfaceVariant
                )
            }
        } else {
            Text(
                text = "${uiState.totalEntries} ${if (uiState.totalEntries == 1) "entry" else "entries"}",
                style = MemoarTheme.typography.label,
                color = MemoarTheme.colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            uiState.distribution.forEach { moodCount ->
                MoodBarRow(
                    moodCount = moodCount,
                    total = uiState.totalEntries,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            val shown = uiState.distribution.map { it.mood }.toSet()
            Mood.entries.filter { it !in shown }.forEach { mood ->
                MoodBarRow(
                    moodCount = MoodCount(mood = mood, count = 0),
                    total = uiState.totalEntries,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun MoodBarRow(
    moodCount: MoodCount,
    total: Int,
    modifier: Modifier = Modifier
) {
    val fraction = if (total > 0) moodCount.count.toFloat() / total.toFloat() else 0f
    var triggered by remember { mutableStateOf(false) }
    val animatedFraction by animateFloatAsState(
        targetValue = if (triggered) fraction else 0f,
        animationSpec = tween(600),
        label = "bar_anim"
    )
    LaunchedEffect(moodCount) { triggered = true }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.width(100.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MoodIcon(mood = moodCount.mood, size = 20.dp)
            Text(
                text = moodCount.mood.label,
                style = MemoarTheme.typography.caption,
                color = MemoarTheme.colors.onSurface
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MemoarTheme.colors.surfaceVariant)
        ) {
            if (animatedFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(moodCount.mood.color, moodCount.mood.gradientEnd)
                            )
                        )
                )
            }
        }

        Text(
            text = "${moodCount.count}",
            style = MemoarTheme.typography.caption,
            color = MemoarTheme.colors.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 8.dp).width(28.dp)
        )
    }
}
