package com.ranaaclskn.formfit.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Kullanıcı tercihleri: ilk açılış rehberi, profil ve antrenman hatırlatıcısı. */
@Serializable
data class UserSettings(
    val onboardingDone: Boolean = false,
    val name: String = "",
    val goal: Goal? = null,
    val level: Level? = null,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
)

object SettingsRepository {
    private const val FILE = "settings.json"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()
    private var loaded = false

    fun load() {
        if (loaded) return
        loaded = true
        val text = runCatching { readAppFile(FILE) }.getOrNull() ?: return
        runCatching { json.decodeFromString<UserSettings>(text) }.getOrNull()?.let { _settings.value = it }
    }

    fun update(change: (UserSettings) -> UserSettings) {
        load()
        _settings.value = change(_settings.value)
        runCatching { writeAppFile(FILE, json.encodeToString(_settings.value)) }
    }
}
