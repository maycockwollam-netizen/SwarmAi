package com.swarmai.app.core.common.model

/** Loại nhà cung cấp AI mà SWARM AI hỗ trợ. */
enum class ProviderKind(val label: String) {
    Gemini("Google Gemini"),
    OpenAiCompatible("OpenAI-compatible"),
    Custom("Custom Base URL"),
}

/**
 * Cấu hình một nhà cung cấp AI.
 *
 * Ghi chú bảo mật: [apiKey] chỉ được giữ trong bộ nhớ phiên làm việc (in-memory),
 * không bao giờ ghi xuống đĩa ở Phase 1. Kho lưu trữ mã hóa (Android Keystore +
 * trường encrypted) sẽ được triển khai trong Phase 3 — AI Connection Center.
 */
data class AiProvider(
    val id: String,
    val name: String,
    val kind: ProviderKind,
    val defaultBaseUrl: String,
    val availableModels: List<String>,
    val baseUrl: String? = null,
    val apiKey: String? = null,
    val selectedModel: String? = null,
) {
    val effectiveBaseUrl: String get() = baseUrl ?: defaultBaseUrl

    val isConfigured: Boolean
        get() = !apiKey.isNullOrBlank() && effectiveBaseUrl.isNotBlank()

    fun withConfiguration(baseUrl: String?, model: String?, key: String?): AiProvider =
        copy(
            baseUrl = baseUrl?.takeIf { it.isNotBlank() },
            selectedModel = model?.takeIf { it.isNotBlank() },
            apiKey = key?.takeIf { it.isNotBlank() },
        )
}