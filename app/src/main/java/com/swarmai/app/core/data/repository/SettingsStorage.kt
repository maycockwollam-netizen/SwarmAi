package com.swarmai.app.core.data.repository

import android.content.Context

/** Bộ nhớ khóa-giá trị cho tùy chọn cài đặt. Không dùng để chứa bí mật. */
interface SettingsStorage {
    fun putString(key: String, value: String)
    fun getString(key: String, default: String? = null): String?
    fun putBoolean(key: String, value: Boolean)
    fun getBoolean(key: String, default: Boolean): Boolean
}

/** Triển khai bằng SharedPreferences trên Android. */
class SharedPreferencesSettingsStorage(context: Context) : SettingsStorage {

    private val prefs =
        context.applicationContext.getSharedPreferences("swarm_ai_settings", Context.MODE_PRIVATE)

    override fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()

    override fun getString(key: String, default: String?): String? = prefs.getString(key, default)

    override fun putBoolean(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()

    override fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)

    object Keys {
        const val THEME_MODE = "theme_mode"
        const val AGENT_AUTO_ASSIGN = "agent_auto_assign"
        const val CURSOR_EFFECTS = "cursor_effects"
        const val PREFER_SPLIT_VIEW = "prefer_split_view"
        const val PROVIDER_BASE_URL_PREFIX = "provider_base_url_"
        const val PROVIDER_MODEL_PREFIX = "provider_model_"
    }
}