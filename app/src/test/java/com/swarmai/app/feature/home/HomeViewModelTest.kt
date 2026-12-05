package com.swarmai.app.feature.home

import com.swarmai.app.InMemorySettingsStorage
import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.common.model.TaskType
import com.swarmai.app.core.data.repository.AgentEventBus
import com.swarmai.app.core.data.repository.InMemoryProviderRepository
import com.swarmai.app.core.data.repository.InMemoryTaskRepository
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
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel {
        val tasks = InMemoryTaskRepository()
        val bus = AgentEventBus()
        val providers = InMemoryProviderRepository(InMemorySettingsStorage())
        return HomeViewModel(tasks, bus, providers)
    }

    @Test
    fun `inferType detects common keywords`() {
        assertEquals(TaskType.Presentation, HomeViewModel.inferType("tạo slide thuyết trình"))
        assertEquals(TaskType.Image, HomeViewModel.inferType("vẽ logo cho shop"))
        assertEquals(TaskType.Code, HomeViewModel.inferType("viết code quản lý sinh viên"))
        assertEquals(TaskType.Research, HomeViewModel.inferType("nghiên cứu thị trường"))
        assertEquals(TaskType.Document, HomeViewModel.inferType("soạn báo cáo tuần"))
    }

    @Test
    fun `submitPrompt creates a queued task and clears prompt`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()
        vm.onPromptChange("Làm slide giới thiệu dự án")
        vm.submitPrompt()
        advanceUntilIdle()

        val task = vm.tasks.value.first()
        assertEquals(TaskStatus.Queued, task.status)
        assertTrue(vm.prompt.isBlank())
    }

    @Test
    fun `blank prompt is ignored`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()
        vm.onPromptChange("   ")
        vm.submitPrompt()
        advanceUntilIdle()

        assertTrue(vm.tasks.value.isEmpty())
    }
}