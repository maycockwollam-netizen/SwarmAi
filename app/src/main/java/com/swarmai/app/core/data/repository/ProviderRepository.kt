package com.swarmai.app.core.data.repository

import com.swarmai.app.core.common.model.AiProvider
import com.swarmai.app.core.common.model.ProviderKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface ProviderRepository {
    val providers: StateFlow<List<AiProvider>>
    fun getProvider(id: String): AiProvider?
    fun saveConfiguration(id: String, baseUrl: String?, model: String?, apiKey: String?)
}

/**
 * Kho cấu hình nhà cung cấp AI.
 *
 * baseUrl và model được lưu bền vững trên SharedPreferences; API key chỉ nằm
 * trong bộ nhớ phiên, không ghi xuống đĩa ở Phase 1 (xem [AiProvider]).
 */
class InMemoryProviderRepository(
    private val storage: SettingsStorage,
) : ProviderRepository {

    private val _providers = MutableStateFlow(
        defaultProviders().map { provider ->
            val baseUrl = storage.getString("${SharedPreferencesSettingsStorage.Keys.PROVIDER_BASE_URL_PREFIX}${provider.id}")
            val model = storage.getString("${SharedPreferencesSettingsStorage.Keys.PROVIDER_MODEL_PREFIX}${provider.id}")
            when {
                baseUrl != null || model != null -> provider.copy(baseUrl = baseUrl, selectedModel = model)
                else -> provider
            }
        },
    )

    override val providers: StateFlow<List<AiProvider>> = _providers.asStateFlow()

    override fun getProvider(id: String): AiProvider? = _providers.value.firstOrNull { it.id == id }

    override fun saveConfiguration(id: String, baseUrl: String?, model: String?, apiKey: String?) {
        storage.putString("${SharedPreferencesSettingsStorage.Keys.PROVIDER_BASE_URL_PREFIX}$id", baseUrl.orEmpty())
        storage.putString("${SharedPreferencesSettingsStorage.Keys.PROVIDER_MODEL_PREFIX}$id", model.orEmpty())
        _providers.update { list ->
            list.map { provider -> if (provider.id == id) provider.withConfiguration(baseUrl, model, apiKey) else provider }
        }
    }

    private companion object {
        fun defaultProviders(): List<AiProvider> = listOf(
            AiProvider(
                id = "gemini",
                name = "Google Gemini",
                kind = ProviderKind.Gemini,
                defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
                availableModels = listOf("gemini-2.0-flash", "gemini-2.0-flash-lite", "gemini-2.0-pro"),
            ),
            AiProvider(
                id = "openai",
                name = "OpenAI-compatible",
                kind = ProviderKind.OpenAiCompatible,
                defaultBaseUrl = "https://api.openai.com/v1",
                availableModels = listOf("gpt-4o", "gpt-4o-mini", "gpt-4.1"),
            ),
            AiProvider(
                id = "custom",
                name = "Custom Base URL",
                kind = ProviderKind.Custom,
                defaultBaseUrl = "",
                availableModels = listOf("Tùy chỉnh"),
            ),
        )
    }
}