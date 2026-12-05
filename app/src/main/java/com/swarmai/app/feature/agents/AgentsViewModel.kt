package com.swarmai.app.feature.agents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.model.Task
import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.common.model.TimelineEntry
import com.swarmai.app.core.data.repository.AgentEventBus
import com.swarmai.app.core.data.repository.AgentRepository
import com.swarmai.app.core.data.repository.ProviderRepository
import com.swarmai.app.core.data.repository.SettingsRepository
import com.swarmai.app.core.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AgentsViewModel(
    private val agentRepository: AgentRepository,
    private val settingsRepository: SettingsRepository,
    providerRepository: ProviderRepository,
    taskRepository: TaskRepository,
    eventBus: AgentEventBus,
) : ViewModel() {

    init {
        collectActivity(eventBus)
    }

    val agents: StateFlow<List<Agent>> = agentRepository.agents
    val enableAutoAssign: StateFlow<Boolean> = settingsRepository.agentAutoAssign

    /** Nhiệm vụ thật (dùng cho team overview — không phải số liệu giả). */
    val tasks: StateFlow<List<Task>> = taskRepository.tasks

    /** Số Agent đang ở trạng thái làm việc thật (không phải Idle/Completed/Failed). */
    val activeAgentCount: StateFlow<Int> = agentRepository.agents
        .map { list -> list.count { it.status == com.swarmai.app.core.common.model.AgentStatus.Planning || it.status == com.swarmai.app.core.common.model.AgentStatus.Working || it.status == com.swarmai.app.core.common.model.AgentStatus.Waiting } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    /** Số nhiệm vụ chưa kết thúc. */
    val processingTaskCount: StateFlow<Int> = taskRepository.tasks
        .map { list -> list.count { !it.status.isFinal } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    /** Hoạt động gần đây thật của từng Agent (từ EventBus), tối đa 5 mục. */
    private val _recentActivity = MutableStateFlow<Map<String, List<TimelineEntry>>>(emptyMap())
    val recentActivity: StateFlow<Map<String, List<TimelineEntry>>> = _recentActivity.asStateFlow()

    private fun collectActivity(eventBus: AgentEventBus) {
        viewModelScope.launch {
            eventBus.events.collect { event ->
                val roleId = event.agentRole?.id ?: return@collect
                val entry = TimelineEntry(
                    id = "${event.timestamp}-${System.nanoTime()}",
                    message = event.label ?: event.type.label,
                    agentRole = event.agentRole,
                    timestamp = event.timestamp,
                )
                _recentActivity.update { map ->
                    map + (roleId to (listOf(entry) + (map[roleId] ?: emptyList())).take(5))
                }
            }
        }
    }

    /** Danh sách model khả dụng từ các nhà cung cấp đã tích hợp. */

    val availableModels: StateFlow<List<String>> = providerRepository.providers
        .map { providers -> providers.flatMap { it.availableModels }.distinct() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun getAgent(id: String): Agent? = agentRepository.getAgent(id)

    fun setEnabled(id: String, enabled: Boolean) = agentRepository.setEnabled(id, enabled)

    fun setModel(id: String, model: String) = agentRepository.setModel(id, model)

    fun setAutoAssign(enabled: Boolean) = settingsRepository.setAgentAutoAssign(enabled)
}