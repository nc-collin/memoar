package com.memoar.app.presentation.screens.settings

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.memoar.app.presentation.theme.MemoarTheme

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MemoarTheme.colors.background)
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Top bar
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
            Text(
                text = "Settings",
                style = MemoarTheme.typography.headline,
                color = MemoarTheme.colors.onBackground
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Evening Reminder section
        SectionHeader("Evening Reminder")

        // Toggle
        SettingsRow(
            title = "Daily reminder",
            subtitle = "Get notified to journal each evening",
            trailing = {
                Switch(
                    checked = uiState.reminderEnabled,
                    onCheckedChange = viewModel::toggleReminder,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MemoarTheme.colors.background,
                        checkedTrackColor = MemoarTheme.colors.primary,
                        uncheckedThumbColor = MemoarTheme.colors.onSurfaceVariant,
                        uncheckedTrackColor = MemoarTheme.colors.surfaceVariant
                    )
                )
            }
        )

        // Time picker
        if (uiState.reminderEnabled) {
            val timeString = String.format("%02d:%02d", uiState.reminderHour, uiState.reminderMinute)
            val amPm = if (uiState.reminderHour < 12) "AM" else "PM"
            val displayHour = when {
                uiState.reminderHour == 0 -> 12
                uiState.reminderHour > 12 -> uiState.reminderHour - 12
                else -> uiState.reminderHour
            }
            val displayTime = String.format("%d:%02d %s", displayHour, uiState.reminderMinute, amPm)

            SettingsRow(
                title = "Reminder time",
                subtitle = displayTime,
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            viewModel.setReminderTime(hour, minute)
                        },
                        uiState.reminderHour,
                        uiState.reminderMinute,
                        false
                    ).show()
                }
            )
        }

        SettingsDivider()

        // Theme section
        SectionHeader("Appearance")
        SettingsRow(
            title = "Theme",
            subtitle = "Dark mode (Light mode coming soon)"
        )

        SettingsDivider()

        // About section
        SectionHeader("About")
        SettingsRow(
            title = "About Memoar",
            subtitle = "Memoar helps you end each day by remembering what went great. Built with \u2764\uFE0F"
        )
        SettingsRow(
            title = "Version",
            subtitle = "1.0.0"
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MemoarTheme.typography.label,
        color = MemoarTheme.colors.primary,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
    )
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MemoarTheme.typography.body,
                color = MemoarTheme.colors.onBackground
            )
            Text(
                text = subtitle,
                style = MemoarTheme.typography.caption,
                color = MemoarTheme.colors.onSurfaceVariant
            )
        }
        trailing?.invoke()
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        color = MemoarTheme.colors.onSurfaceVariant.copy(alpha = 0.15f)
    )
}
