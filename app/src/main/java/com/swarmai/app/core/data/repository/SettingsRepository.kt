package com.swarmai.app.core.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Chế độ giao diện do người dùng chọn. */
enum class ThemeMode(val label: String) {
    System("Hệ thống"),
    Light("Sáng"),
    Dark("Tối"),
}

class SettingsRepository(private val storage: SettingsStorage) {

    private val _themeMode = MutableStateFlow(
        runCatching {
            ThemeMode.valueOf(
                storage.getString(SharedPreferencesSettingsStorage.Keys.THEME_MODE, ThemeMode.System.name)
                    ?: ThemeMode.System.name,
            )
        }.getOrDefault(ThemeMode.System),
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _agentAutoAssign = MutableStateFlow(
        storage.getBoolean(SharedPreferencesSettingsStorage.Keys.AGENT_AUTO_ASSIGN, true),
    )
    val agentAutoAssign: StateFlow<Boolean> = _agentAutoAssign.asStateFlow()

    private val _cursorEffects = MutableStateFlow(
        storage.getBoolean(SharedPreferencesSettingsStorage.Keys.CURSOR_EFFECTS, true),
    )
    val cursorEffects: StateFlow<Boolean> = _cursorEffects.asStateFlow()

    private val _preferSplitView = MutableStateFlow(
        storage.getBoolean(SharedPreferencesSettingsStorage.Keys.PREFER_SPLIT_VIEW, false),
    )
    val preferSplitView: StateFlow<Boolean> = _preferSplitView.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        storage.putString(SharedPreferencesSettingsStorage.Keys.THEME_MODE, mode.name)
    }

    fun setAgentAutoAssign(enabled: Boolean) {
        _agentAutoAssign.value = enabled
        storage.putBoolean(SharedPreferencesSettingsStorage.Keys.AGENT_AUTO_ASSIGN, enabled)
    }

    fun setCursorEffects(enabled: Boolean) {
        _cursorEffects.value = enabled
        storage.putBoolean(SharedPreferencesSettingsStorage.Keys.CURSOR_EFFECTS, enabled)
    }

    fun setPreferSplitView(prefer: Boolean) {
        _preferSplitView.value = prefer
        storage.putBoolean(SharedPreferencesSettingsStorage.Keys.PREFER_SPLIT_VIEW, prefer)
    }

    /** Xác định theme tối theo lựa chọn của người dùng và trạng thái hệ thống. */
    fun isDarkThemeFor(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
}