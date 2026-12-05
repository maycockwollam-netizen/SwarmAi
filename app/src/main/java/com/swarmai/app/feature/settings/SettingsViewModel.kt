package com.swarmai.app.feature.settings

import androidx.lifecycle.ViewModel
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.model.AiProvider
import com.swarmai.app.core.data.repository.AgentRepository
import com.swarmai.app.core.data.repository.ProviderRepository
import com.swarmai.app.core.data.repository.SettingsRepository
import com.swarmai.app.core.data.repository.ThemeMode
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    val settingsRepository: SettingsRepository,
    private val providerRepository: ProviderRepository,
    private val agentRepository: AgentRepository,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
    val agents: StateFlow<List<Agent>> = agentRepository.agents

    val autoAssign: StateFlow<Boolean> = settingsRepository.agentAutoAssign
    val cursorEffects: StateFlow<Boolean> = settingsRepository.cursorEffects
    val preferSplitView: StateFlow<Boolean> = settingsRepository.preferSplitView

    fun setThemeMode(mode: ThemeMode) = settingsRepository.setThemeMode(mode)

    fun setAutoAssign(enabled: Boolean) = settingsRepository.setAgentAutoAssign(enabled)

    fun setCursorEffects(enabled: Boolean) = settingsRepository.setCursorEffects(enabled)

    fun setPreferSplitView(prefer: Boolean) = settingsRepository.setPreferSplitView(prefer)

    // ── AI Providers (Phase 3 sẽ nối backend thật) ──
    val providers: StateFlow<List<AiProvider>> = providerRepository.providers

    fun saveProviderConfig(id: String, baseUrl: String?, model: String?, apiKey: String?) =
        providerRepository.saveConfiguration(id, baseUrl, model, apiKey)
}