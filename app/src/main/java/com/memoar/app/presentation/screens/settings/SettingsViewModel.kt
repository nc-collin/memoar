package com.memoar.app.presentation.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.memoar.app.notification.ReminderWorker
import com.memoar.app.presentation.theme.AppTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class SettingsUiState(
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 21,
    val reminderMinute: Int = 0,
    val appTheme: AppTheme = AppTheme.DARK,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    companion object {
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR    = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE  = intPreferencesKey("reminder_minute")
        val APP_THEME        = stringPreferencesKey("app_theme")
        const val REMINDER_WORK_NAME = "evening_reminder"
    }

    init {
        viewModelScope.launch {
            val prefs = context.dataStore.data.first()
            _uiState.update {
                it.copy(
                    reminderEnabled = prefs[REMINDER_ENABLED] ?: true,
                    reminderHour    = prefs[REMINDER_HOUR] ?: 21,
                    reminderMinute  = prefs[REMINDER_MINUTE] ?: 0,
                    appTheme        = AppTheme.fromString(prefs[APP_THEME] ?: "dark"),
                )
            }
            if (_uiState.value.reminderEnabled) scheduleReminder()
        }
    }

    fun toggleReminder(enabled: Boolean) {
        viewModelScope.launch {
            context.dataStore.edit { prefs -> prefs[REMINDER_ENABLED] = enabled }
            _uiState.update { it.copy(reminderEnabled = enabled) }
            if (enabled) scheduleReminder() else cancelReminder()
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                prefs[REMINDER_HOUR]   = hour
                prefs[REMINDER_MINUTE] = minute
            }
            _uiState.update { it.copy(reminderHour = hour, reminderMinute = minute) }
            if (_uiState.value.reminderEnabled) scheduleReminder()
        }
    }

    fun setAppTheme(theme: AppTheme) {
        viewModelScope.launch {
            context.dataStore.edit { prefs -> prefs[APP_THEME] = theme.toStorageString() }
            _uiState.update { it.copy(appTheme = theme) }
        }
    }

    private fun scheduleReminder() {
        val state = _uiState.value
        val now = LocalDateTime.now()
        val targetTime = LocalTime.of(state.reminderHour, state.reminderMinute)
        val targetDateTime = if (now.toLocalTime().isBefore(targetTime)) {
            now.toLocalDate().atTime(targetTime)
        } else {
            now.toLocalDate().plusDays(1).atTime(targetTime)
        }
        val initialDelay = Duration.between(now, targetDateTime).toMillis()

        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            REMINDER_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun cancelReminder() {
        WorkManager.getInstance(context).cancelUniqueWork(REMINDER_WORK_NAME)
    }
}
