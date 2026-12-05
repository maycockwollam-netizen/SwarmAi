package com.swarmai.app

import com.swarmai.app.core.data.repository.SettingsStorage

/** Bộ nhớ cài đặt thuần JVM dùng trong unit test. */
class InMemorySettingsStorage : SettingsStorage {
    private val strings = mutableMapOf<String, String>()
    private val booleans = mutableMapOf<String, Boolean>()

    override fun putString(key: String, value: String) {
        strings[key] = value
    }

    override fun getString(key: String, default: String?): String? = strings[key] ?: default

    override fun putBoolean(key: String, value: Boolean) {
        booleans[key] = value
    }

    override fun getBoolean(key: String, default: Boolean): Boolean = booleans[key] ?: default
}