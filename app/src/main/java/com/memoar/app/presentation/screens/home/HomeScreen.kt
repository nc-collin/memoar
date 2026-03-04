package com.memoar.app.presentation.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.memoar.app.domain.model.Mood
import com.memoar.app.presentation.components.DayPostCard
import com.memoar.app.presentation.components.MoodIcon
import com.memoar.app.presentation.theme.ColorStreakFire
import com.memoar.app.presentation.theme.MemoarTheme

@Composable
fun HomeScreen(
    onNavigateToEntry: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToInsights: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MemoarTheme.colors.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToEntry,
                containerColor = MemoarTheme.colors.primary,
                contentColor = MemoarTheme.colors.background,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "New entry")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Memoar",
                    style = MemoarTheme.typography.display,
                    color = MemoarTheme.colors.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Row {
                    IconButton(onClick = { viewModel.toggleSearch() }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MemoarTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(onClick = onNavigateToCalendar) {
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = MemoarTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(onClick = onNavigateToInsights) {
                        Icon(
                            Icons.Outlined.ShowChart,
                            contentDescription = "Insights",
                            tint = MemoarTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = MemoarTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            if (uiState.streakCount > 0) {
                Text(
                    text = if (uiState.streakCount == 1) "Start your streak tonight \u2728"
                           else "\uD83D\uDD25 ${uiState.streakCount} day streak",
                    style = MemoarTheme.typography.label,
                    color = if (uiState.streakCount > 1) ColorStreakFire else MemoarTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            AnimatedVisibility(
                visible = uiState.isSearchActive,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                SearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::setSearchQuery,
                    onClose = {
                        viewModel.toggleSearch()
                        viewModel.setSearchQuery("")
                    }
                )
            }

            AnimatedVisibility(visible = uiState.isSearchActive) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    items(Mood.entries) { mood ->
                        MoodFilterChip(
                            mood = mood,
                            isSelected = mood in uiState.selectedMoods,
                            onClick = { viewModel.toggleMoodFilter(mood) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val entries = if (uiState.isSearchActive) uiState.filteredEntries else uiState.allEntries
            if (entries.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "\u2728", style = MemoarTheme.typography.display)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (uiState.isSearchActive) "No entries match your search."
                                   else "Your story starts tonight.",
                            style = MemoarTheme.typography.headline,
                            color = MemoarTheme.colors.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (uiState.isSearchActive) "Try different keywords or filters."
                                   else "Tap the + button to log your first day.",
                            style = MemoarTheme.typography.body,
                            color = MemoarTheme.colors.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(
                        items = entries,
                        key = { _, entry -> entry.id }
                    ) { _, entry ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
                        ) {
                            DayPostCard(
                                entry = entry,
                                onClick = { onNavigateToDetail(entry.id) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(96.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MemoarTheme.colors.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, null, tint = MemoarTheme.colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(8.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            textStyle = MemoarTheme.typography.body.copy(color = MemoarTheme.colors.onBackground),
            cursorBrush = SolidColor(MemoarTheme.colors.primary),
            decorationBox = { inner ->
                if (query.isEmpty()) Text("Search highlights & gratitude...", style = MemoarTheme.typography.body, color = MemoarTheme.colors.onSurfaceVariant)
                inner()
            }
        )
        IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Close, null, tint = MemoarTheme.colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun MoodFilterChip(mood: Mood, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) mood.color.copy(alpha = 0.2f) else MemoarTheme.colors.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MoodIcon(mood = mood, size = 16.dp)
        Text(
            text = mood.label,
            style = MemoarTheme.typography.caption,
            color = if (isSelected) mood.color else MemoarTheme.colors.onSurfaceVariant,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
