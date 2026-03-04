package com.memoar.app.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.memoar.app.presentation.components.DayStoryCard
import com.memoar.app.presentation.screens.home.HomeViewModel
import com.memoar.app.presentation.theme.MemoarTheme
import com.memoar.app.presentation.util.DateUtils

@Composable
fun EntryDetailScreen(
    entryId: Long,
    onNavigateBack: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val entry = uiState.allEntries.find { it.id == entryId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MemoarTheme.colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MemoarTheme.colors.onBackground,
                    modifier = Modifier.size(24.dp)
                )
            }
            if (entry != null) {
                Text(
                    text = DateUtils.formatFullDate(entry.date),
                    style = MemoarTheme.typography.headline,
                    color = MemoarTheme.colors.onBackground
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (entry != null) {
            DayStoryCard(
                entry = entry,
                onClick = { },
                compact = false,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        } else {
            Text(
                text = "Entry not found",
                style = MemoarTheme.typography.body,
                color = MemoarTheme.colors.onSurfaceVariant,
                modifier = Modifier.padding(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
