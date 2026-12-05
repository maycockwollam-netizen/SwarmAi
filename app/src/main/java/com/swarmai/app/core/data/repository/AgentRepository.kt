package com.swarmai.app.core.data.repository

import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.model.AgentRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface AgentRepository {
    val agents: StateFlow<List<Agent>>
    fun getAgent(id: String): Agent?
    fun setEnabled(id: String, enabled: Boolean)
    fun setModel(id: String, model: String)
    fun setStatus(id: String, status: com.swarmai.app.core.common.model.AgentStatus)
}

/**
 * Kho Agent trong bộ nhớ. Phase 1 chỉ phục vụ hiển thị và cấu hình cục bộ;
 * trạng thái thực do Agent Runtime (Phase 4) cập nhật.
 */
class InMemoryAgentRepository : AgentRepository {

    private val _agents = MutableStateFlow(
        AgentRole.entries.map { role -> Agent(id = role.id, role = role) },
    )

    override val agents: StateFlow<List<Agent>> = _agents.asStateFlow()

    override fun getAgent(id: String): Agent? = _agents.value.firstOrNull { it.id == id }

    override fun setEnabled(id: String, enabled: Boolean) {
        _agents.update { list ->
            list.map { agent -> if (agent.id == id) agent.copy(enabled = enabled) else agent }
        }
    }

    override fun setModel(id: String, model: String) {
        _agents.update { list ->
            list.map { agent -> if (agent.id == id) agent.copy(model = model) else agent }
        }
    }

    override fun setStatus(id: String, status: com.swarmai.app.core.common.model.AgentStatus) {
        _agents.update { list ->
            list.map { agent -> if (agent.id == id) agent.copy(status = status) else agent }
        }
    }
}