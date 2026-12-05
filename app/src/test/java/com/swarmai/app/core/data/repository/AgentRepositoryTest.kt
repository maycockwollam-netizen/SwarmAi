package com.swarmai.app.core.data.repository

import com.swarmai.app.core.common.model.AgentRole
import com.swarmai.app.core.common.model.AgentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentRepositoryTest {

    private val repository = InMemoryAgentRepository()

    @Test
    fun `default team has one agent per role and all idle`() {
        val agents = repository.agents.value

        assertEquals(AgentRole.entries.size, agents.size)
        assertTrue(agents.all { it.status == AgentStatus.Idle })
        assertTrue(agents.all { it.enabled })
    }

    @Test
    fun `setEnabled toggles agent`() {
        repository.setEnabled("planner", false)
        assertFalse(repository.getAgent("planner")?.enabled ?: true)
    }

    @Test
    fun `setModel updates agent model`() {
        repository.setModel("builder", "gpt-4o")
        assertEquals("gpt-4o", repository.getAgent("builder")?.model)
    }
}