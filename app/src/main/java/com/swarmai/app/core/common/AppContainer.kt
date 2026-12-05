package com.swarmai.app.core.common

import android.content.Context
import com.swarmai.app.core.data.repository.AgentEventBus
import com.swarmai.app.core.data.repository.AgentRepository
import com.swarmai.app.core.data.repository.InMemoryAgentRepository
import com.swarmai.app.core.data.repository.InMemoryProviderRepository
import com.swarmai.app.core.data.repository.InMemoryTaskRepository
import com.swarmai.app.core.data.repository.ProviderRepository
import com.swarmai.app.core.data.repository.SharedPreferencesSettingsStorage
import com.swarmai.app.core.data.repository.SettingsRepository
import com.swarmai.app.core.data.repository.TaskRepository

/**
 * Chứa các dependency dùng chung của ứng dụng (service locator nhẹ).
 * Hoàn toàn có thể thay bằng DI framework khi dự án lớn lên.
 */
class AppContainer(context: Context) {
    val storage = SharedPreferencesSettingsStorage(context)
    val settingsRepository = SettingsRepository(storage)
    val agentRepository: AgentRepository = InMemoryAgentRepository()
    val providerRepository: ProviderRepository = InMemoryProviderRepository(storage)
    val taskRepository: TaskRepository = InMemoryTaskRepository()
    val eventBus = AgentEventBus()

    /** Các provider tích hợp mặc định (Phase 3 sẽ thêm backend thật). */
    val builtInProviderIds: List<String> = listOf("gemini", "openai", "custom")
}