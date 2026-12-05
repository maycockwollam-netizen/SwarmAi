package com.swarmai.app.feature.workspace

import com.swarmai.app.InMemorySettingsStorage
import com.swarmai.app.core.common.model.AgentActivityEvent
import com.swarmai.app.core.common.model.AgentEventType
import com.swarmai.app.core.common.model.AgentRole
import com.swarmai.app.core.common.model.AgentStatus
import com.swarmai.app.core.common.model.TaskType
import com.swarmai.app.core.data.repository.AgentEventBus
import com.swarmai.app.core.data.repository.AgentRepository
import com.swarmai.app.core.data.repository.InMemoryAgentRepository
import com.swarmai.app.core.data.repository.InMemoryTaskRepository
import com.swarmai.app.core.data.repository.SettingsRepository
import com.swarmai.app.core.data.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkspaceViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Environment(
        val viewModel: WorkspaceViewModel,
        val tasks: TaskRepository,
        val agents: AgentRepository,
        val bus: AgentEventBus,
    )

    private fun createEnvironment(): Environment {
        val tasks = InMemoryTaskRepository()
        val agents = InMemoryAgentRepository()
        val bus = AgentEventBus()
        val settings = SettingsRepository(InMemorySettingsStorage())
        val viewModel = WorkspaceViewModel(tasks, agents, bus, settings)
        return Environment(viewModel, tasks, agents, bus)
    }

    @Test
    fun `idle workspace has no cursors and no timeline`() = runTest(dispatcher) {
        val env = createEnvironment()
        advanceUntilIdle()

        assertTrue(env.viewModel.uiState.value.cursors.isEmpty())
        assertTrue(env.viewModel.uiState.value.timeline.isEmpty())
        assertEquals(null, env.viewModel.uiState.value.activeTask)
    }

    @Test
    fun `agent event produces a cursor and timeline entry`() = runTest(dispatcher) {
        val env = createEnvironment()
        advanceUntilIdle()

        env.tasks.createTask("Nhiệm vụ demo", TaskType.Presentation)
        advanceUntilIdle()

        env.bus.emit(
            AgentActivityEvent(
                taskId = "task_1",
                type = AgentEventType.PlanningStarted,
                agentRole = AgentRole.Planner,
                label = "Planner đang lập kế hoạch",
                posX = 0.2f,
                posY = 0.3f,
            ),
        )
        advanceUntilIdle()

        val state = env.viewModel.uiState.value
        assertEquals(1, state.cursors.size)
        assertEquals(AgentRole.Planner, state.cursors.first().agentRole)
        assertTrue(state.timeline.isNotEmpty())
    }

    @Test
    fun `task completed removes all cursors`() = runTest(dispatcher) {
        val env = createEnvironment()
        advanceUntilIdle()

        env.tasks.createTask("Nhiệm vụ demo", TaskType.Presentation)
        advanceUntilIdle()

        env.bus.emit(
            AgentActivityEvent(
                taskId = "task_1",
                type = AgentEventType.ArtifactStarted,
                agentRole = AgentRole.Builder,
                label = "Builder đang tạo tệp",
                posX = 0.5f,
                posY = 0.5f,
            ),
        )
        advanceUntilIdle()
        assertTrue(env.viewModel.uiState.value.cursors.isNotEmpty())

        env.bus.emit(
            AgentActivityEvent(
                taskId = "task_1",
                type = AgentEventType.TaskCompleted,
                label = "Nhiệm vụ hoàn thành",
            ),
        )
        advanceUntilIdle()

        assertEquals(0, env.viewModel.uiState.value.cursors.size)
        assertTrue(
            env.viewModel.uiState.value.timeline.any { it.message.contains("Nhiệm vụ hoàn thành") },
        )
    }

    @Test
    fun `events without position never create cursors`() = runTest(dispatcher) {
        val env = createEnvironment()
        advanceUntilIdle()

        env.tasks.createTask("Nhiệm vụ demo", TaskType.Presentation)
        advanceUntilIdle()

        env.bus.emit(
            AgentActivityEvent(
                taskId = "task_1",
                type = AgentEventType.AgentAssigned,
                agentRole = AgentRole.Researcher,
            ),
        )
        advanceUntilIdle()

        assertTrue(env.viewModel.uiState.value.cursors.isEmpty())
    }

    @Test
    fun `preview publishes events and stops cleanly`() = runTest(dispatcher) {
        val env = createEnvironment()
        advanceUntilIdle()

        env.viewModel.startPreview()
        advanceUntilIdle()
        env.viewModel.stopPreview()

        assertTrue(env.viewModel.uiState.value.timeline.isNotEmpty())
        assertEquals(
            AgentStatus.Idle,
            env.agents.getAgent(AgentRole.Planner.id)?.status,
        )
    }
}