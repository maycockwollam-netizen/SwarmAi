package com.swarmai.app.feature.agents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.data.repository.AgentRepository
import com.swarmai.app.core.data.repository.ProviderRepository
import com.swarmai.app.core.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AgentsViewModel(
    private val agentRepository: AgentRepository,
    private val settingsRepository: SettingsRepository,
    providerRepository: ProviderRepository,
) : ViewModel() {

    val agents: StateFlow<List<Agent>> = agentRepository.agents
    val enableAutoAssign: StateFlow<Boolean> = settingsRepository.agentAutoAssign

    /** Danh sách model khả dụng từ các nhà cung cấp đã tích hợp. */
    val availableModels: StateFlow<List<String>> = providerRepository.providers
        .map { providers -> providers.flatMap { it.availableModels }.distinct() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun getAgent(id: String): Agent? = agentRepository.getAgent(id)

    fun setEnabled(id: String, enabled: Boolean) = agentRepository.setEnabled(id, enabled)

    fun setModel(id: String, model: String) = agentRepository.setModel(id, model)

    fun setAutoAssign(enabled: Boolean) = settingsRepository.setAgentAutoAssign(enabled)
}