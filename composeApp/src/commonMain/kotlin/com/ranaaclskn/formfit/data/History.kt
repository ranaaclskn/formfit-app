package com.ranaaclskn.formfit.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RepRecord(
    val index: Int,
    val correct: Boolean,
    val faults: List<String> = emptyList(),
    val durationMs: Long,
)

@Serializable
data class WorkoutSession(
    val id: String,
    val exerciseId: String,
    val exerciseName: String,
    val startedAt: Long,
    val durationMs: Long,
    val reps: List<RepRecord>,
    /** Bir programın parçası olarak yapıldıysa program bilgileri. */
    val planId: String? = null,
    val planName: String? = null,
    /** Programın aynı gün yapılan tek bir uygulaması; setler bununla gruplanır. */
    val planRunId: String? = null,
    /** 1'den başlayan set numarası. */
    val setNumber: Int? = null,
    /** Kullanılan ağırlık (kg); dambılda tek dambılın ağırlığı. */
    val weightKg: Float? = null,
) {
    val correctCount: Int get() = reps.count { it.correct }
    val incorrectCount: Int get() = reps.size - correctCount
    /** 0..100 */
    val accuracy: Int get() = if (reps.isEmpty()) 0 else correctCount * 100 / reps.size

    /** En sık yapılan hatalar, çoktan aza. */
    fun topFaults(): List<Pair<String, Int>> =
        reps.flatMap { it.faults }.groupingBy { it }.eachCount().toList().sortedByDescending { it.second }
}

@Serializable
private data class HistoryFile(val version: Int = 1, val sessions: List<WorkoutSession> = emptyList())

/** Antrenman geçmişi; cihazda tek bir JSON dosyasında tutulur. */
object HistoryRepository {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val _sessions = MutableStateFlow<List<WorkoutSession>>(emptyList())
    val sessions: StateFlow<List<WorkoutSession>> = _sessions.asStateFlow()
    private const val FILE = "history.json"
    private var loaded = false

    /** Hesap eşitlemesi için: eklenen ve silinen antrenmanlar buluta da yazılır. */
    var onAdded: ((WorkoutSession) -> Unit)? = null
    var onDeleted: ((String) -> Unit)? = null
    /** Liste toptan değiştiğinde (yedekten geri yükleme). */
    var onReplaced: (() -> Unit)? = null

    fun load() {
        if (loaded) return
        loaded = true
        val text = runCatching { readAppFile(FILE) }.getOrNull() ?: return
        val file = runCatching { json.decodeFromString<HistoryFile>(text) }.getOrNull()
        if (file == null) {
            // Okunamayan dosyanın üzerine yazmadan önce bir kopyasını sakla: geçmiş kaybolmasın
            preserveUnreadableFile(FILE, text)
            return
        }
        _sessions.value = file.sessions.sortedByDescending { it.startedAt }
    }

    fun add(session: WorkoutSession) {
        load()
        _sessions.value = (listOf(session) + _sessions.value).sortedByDescending { it.startedAt }
        save()
        onAdded?.invoke(session)
    }

    fun delete(id: String) {
        _sessions.value = _sessions.value.filterNot { it.id == id }
        save()
        onDeleted?.invoke(id)
    }

    fun find(id: String): WorkoutSession? = _sessions.value.firstOrNull { it.id == id }

    /** Yedekten geri yüklenen listeyle değiştirir. */
    fun restore(sessions: List<WorkoutSession>, notify: Boolean = true) {
        loaded = true
        _sessions.value = sessions.sortedByDescending { it.startedAt }
        save()
        if (notify) onReplaced?.invoke()
    }

    private fun save() {
        runCatching { writeAppFile(FILE, json.encodeToString(HistoryFile(sessions = _sessions.value))) }
    }
}
