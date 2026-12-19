package com.ranaaclskn.formfit.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Ücretsiz kullanıcının günde deneyebileceği farklı hareket sayısı. */
const val FREE_DAILY_EXERCISES = 3

data class UserInfo(val uid: String, val email: String, val name: String?)

/** Kullanıcıya olduğu gibi gösterilebilecek (Türkçe) hata. */
class AccountException(message: String) : Exception(message)

enum class ProPlan { MONTHLY, YEARLY }

/** Mağazadan gelen fiyatlar. */
data class ProPrices(val monthly: String, val yearly: String, val yearlyPerMonth: String, val yearlySaving: String?)

/** Sunucunun günlük hak cevabı. */
data class ClaimResponse(val allowed: Boolean, val exerciseIds: List<String>)

/**
 * Hesap, bulut kaydı ve ödeme altyapısı. Android'de Firebase + RevenueCat;
 * yapılandırılmamış derlemelerde (google-services.json yoksa) ve şimdilik iOS'ta yoktur.
 */
interface AccountBackend {
    fun currentUser(): UserInfo?
    suspend fun signInEmail(email: String, password: String): UserInfo
    suspend fun register(email: String, password: String): UserInfo
    suspend fun signInGoogle(): UserInfo
    suspend fun sendPasswordReset(email: String)
    suspend fun signOut()
    /** Sunucu tüm verileri ve hesabı siler. */
    suspend fun deleteAccount()

    suspend fun fetchSessions(): List<WorkoutSession>
    suspend fun putSessions(sessions: List<WorkoutSession>)
    suspend fun deleteSession(id: String)
    suspend fun fetchPlans(): String?
    suspend fun putPlans(json: String)

    /** Bugün bu hareketi açmaya izin var mı? Sunucu sayar. */
    suspend fun claimExercise(exerciseId: String): ClaimResponse
    /** Sunucunun bugün saydığı hareketler. */
    suspend fun todaysExercises(): List<String>

    /** Ödeme altyapısı yapılandırıldı mı (RevenueCat anahtarı var mı)? */
    val billingReady: Boolean
    suspend fun isPro(): Boolean
    suspend fun prices(): ProPrices?
    /** Satın alma tamamlanırsa true; kullanıcı vazgeçerse false. */
    suspend fun buy(plan: ProPlan): Boolean
    suspend fun restorePurchases(): Boolean
    fun openSubscriptionSettings()
}

/** Platformun hesap altyapısı; yapılandırılmamışsa null (uygulama 1.0 gibi hesapsız çalışır). */
expect fun createAccountBackend(): AccountBackend?

sealed interface AccountState {
    /** Hesap altyapısı yok: giriş istenmez. */
    data object Disabled : AccountState
    data object Loading : AccountState
    data object SignedOut : AccountState
    data class SignedIn(
        val user: UserInfo,
        val isPro: Boolean,
        /** Bugün açılan farklı hareketler (ücretsiz hak). */
        val todaysExercises: List<String>,
        val lastSync: Long?,
        val syncing: Boolean = false,
    ) : AccountState
}

/** Türkiye saatiyle (UTC+3, yaz saati yok) bugünün tarihi: "2026-12-14". Sunucu da aynı kuralı kullanır. */
fun turkeyDay(epochMillis: Long): String {
    val days = (epochMillis + 3L * 60 * 60 * 1000).floorDiv(86_400_000L)
    // Gün sayısından takvim tarihine (Howard Hinnant'ın algoritması)
    val z = days + 719468
    val era = z.floorDiv(146097)
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = if (mp < 10) mp + 3 else mp - 9
    val y = yoe + era * 400 + (if (m <= 2) 1 else 0)
    return "$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
}

/** Ücretsiz kullanıcı bu hareketi bugün açabilir mi? Bugün zaten açtığı hareketler her zaman serbest. */
fun canOpenFree(todays: List<String>, exerciseId: String): Boolean =
    exerciseId in todays || todays.distinct().size < FREE_DAILY_EXERCISES

/** Telefondaki veri hangi hesaba ait? */
sealed interface LocalOwner {
    /** 1.0'dan kalan, henüz hiçbir hesaba bağlanmamış veri: ilk girişte o hesaba aktarılır. */
    data object Unclaimed : LocalOwner
    /** Çıkış yapıldı, telefondaki veri temizlendi. */
    data object Cleared : LocalOwner
    data class Account(val uid: String) : LocalOwner
}

fun parseOwner(text: String?): LocalOwner = when {
    text == null -> LocalOwner.Unclaimed
    text.isBlank() || text == "-" -> LocalOwner.Cleared
    else -> LocalOwner.Account(text.trim())
}

/** Girişte telefondaki veriyle buluttakini ne yapacağız? */
fun keepLocalOnSignIn(owner: LocalOwner, uid: String): Boolean = when (owner) {
    LocalOwner.Unclaimed -> true
    LocalOwner.Cleared -> false
    is LocalOwner.Account -> owner.uid == uid
}

@Serializable
internal data class CloudPlans(val plans: List<WorkoutPlan> = emptyList(), val programOrder: List<String> = emptyList())

@Serializable
private data class QuotaCache(val uid: String = "", val day: String = "", val exercises: List<String> = emptyList())

@Serializable
private data class PendingDeletes(val ids: List<String> = emptyList())

/** Hesap durumu, bulut eşitlemesi, günlük hak ve Pro. */
object AccountManager {
    private const val OWNER_FILE = "account_owner.txt"
    private const val QUOTA_FILE = "quota_cache.json"
    private const val DELETES_FILE = "sync_pending_deletes.json"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val syncLock = Mutex()
    private var backend: AccountBackend? = null
    private var started = false
    private var planPush: Job? = null

    private val _state = MutableStateFlow<AccountState>(AccountState.Loading)
    val state: StateFlow<AccountState> = _state.asStateFlow()

    val billingReady: Boolean get() = backend?.billingReady == true

    /** Uygulama açılınca bir kez. */
    fun start(backendFactory: () -> AccountBackend? = ::createAccountBackend) {
        if (started) return
        started = true
        val b = runCatching(backendFactory).getOrNull()
        backend = b
        if (b == null) {
            _state.value = AccountState.Disabled
            return
        }
        HistoryRepository.onAdded = { s -> pushSessions(listOf(s)) }
        HistoryRepository.onDeleted = { id -> pushDelete(id) }
        HistoryRepository.onReplaced = { scope.launch { runCatching { b.putSessions(HistoryRepository.sessions.value) } } }
        PlanRepository.onChanged = { schedulePlanPush() }
        val user = b.currentUser()
        if (user == null) _state.value = AccountState.SignedOut
        else scope.launch { afterSignIn(user) }
    }

    // ---------------------------------------------------------------- giriş

    suspend fun signInEmail(email: String, password: String) = signIn { requireBackend().signInEmail(email, password) }
    suspend fun register(email: String, password: String) = signIn { requireBackend().register(email, password) }
    suspend fun signInGoogle() = signIn { requireBackend().signInGoogle() }
    suspend fun sendPasswordReset(email: String) = requireBackend().sendPasswordReset(email)

    private suspend fun signIn(block: suspend () -> UserInfo) {
        val user = block()
        afterSignIn(user)
    }

    private suspend fun afterSignIn(user: UserInfo) {
        val b = requireBackend()
        val quota = readQuota(user.uid)
        _state.value = AccountState.SignedIn(user, isPro = false, todaysExercises = quota, lastSync = null, syncing = true)
        syncAll(user)
        val pro = runCatching { b.isPro() }.getOrDefault(false)
        val todays = runCatching { b.todaysExercises() }.getOrNull()?.also { writeQuota(user.uid, it) } ?: quota
        update { it.copy(isPro = pro, todaysExercises = todays) }
    }

    suspend fun signOut() {
        val b = requireBackend()
        // Bekleyen program kaydını bitir, sonra telefondaki veriyi temizle: başka biri girerse görmesin
        planPush?.cancel()
        runCatching { pushPlansNow() }
        runCatching { b.signOut() }
        clearLocal()
        _state.value = AccountState.SignedOut
    }

    suspend fun deleteAccount() {
        requireBackend().deleteAccount()
        clearLocal()
        runCatching { backend?.signOut() }
        _state.value = AccountState.SignedOut
    }

    private fun clearLocal() {
        HistoryRepository.restore(emptyList(), notify = false)
        PlanRepository.resetToTemplates()
        writeAppFile(OWNER_FILE, "-")
        writeAppFile(QUOTA_FILE, json.encodeToString(QuotaCache()))
        writeAppFile(DELETES_FILE, json.encodeToString(PendingDeletes()))
    }

    // ---------------------------------------------------------------- eşitleme

    /** Telefondaki ve buluttaki veriyi birleştirir; iki tarafta da eksik olanı tamamlar. */
    suspend fun syncAll(user: UserInfo? = (state.value as? AccountState.SignedIn)?.user) {
        val u = user ?: return
        val b = requireBackend()
        syncLock.withLock {
            update { it.copy(syncing = true) }
            HistoryRepository.load()
            PlanRepository.load()
            val keepLocal = keepLocalOnSignIn(parseOwner(readAppFile(OWNER_FILE)), u.uid)
            if (!keepLocal) {
                HistoryRepository.restore(emptyList(), notify = false)
                PlanRepository.resetToTemplates()
            }
            val ok = runCatching {
                // Çevrimdışıyken silinenleri buluttan da sil
                val pending = readPendingDeletes()
                pending.forEach { b.deleteSession(it) }
                writeAppFile(DELETES_FILE, json.encodeToString(PendingDeletes()))

                val remoteSessions = b.fetchSessions().filterNot { it.id in pending }
                val remotePlans = b.fetchPlans()?.let { runCatching { json.decodeFromString<CloudPlans>(it) }.getOrNull() }
                val local = HistoryRepository.sessions.value
                val remoteIds = remoteSessions.map { it.id }.toSet()
                val merged = mergeBackup(
                    local, PlanRepository.plans.value, PlanRepository.programOrder.value,
                    BackupFile(sessions = remoteSessions, plans = remotePlans?.plans.orEmpty(), programOrder = remotePlans?.programOrder.orEmpty()),
                )
                // Buluttaki program listesi varsa ve telefondaki yeni değilse, hazır programlar iki kez eklenmesin
                val plans = if (remotePlans != null && !keepLocal) remotePlans.plans else merged.plans
                val order = if (remotePlans != null && !keepLocal) remotePlans.programOrder else merged.programOrder
                HistoryRepository.restore(merged.sessions, notify = false)
                PlanRepository.restore(plans, order, notify = false)
                b.putSessions(local.filter { it.id !in remoteIds })
                b.putPlans(json.encodeToString(CloudPlans(plans, order)))
                writeAppFile(OWNER_FILE, u.uid)
            }.isSuccess
            update { it.copy(syncing = false, lastSync = if (ok) nowMillis() else it.lastSync) }
        }
    }

    private fun pushSessions(sessions: List<WorkoutSession>) {
        val b = backend ?: return
        if (state.value !is AccountState.SignedIn) return
        // Başarısız olursa sorun yok: bir sonraki eşitlemede telefonda olup bulutta olmayanlar gönderilir
        scope.launch { if (runCatching { b.putSessions(sessions) }.isSuccess) update { it.copy(lastSync = nowMillis()) } }
    }

    private fun pushDelete(id: String) {
        val b = backend ?: return
        if (state.value !is AccountState.SignedIn) return
        scope.launch {
            if (runCatching { b.deleteSession(id) }.isFailure) {
                writeAppFile(DELETES_FILE, json.encodeToString(PendingDeletes(readPendingDeletes() + id)))
            }
        }
    }

    private fun schedulePlanPush() {
        if (state.value !is AccountState.SignedIn) return
        planPush?.cancel()
        // Art arda değişiklikleri (sıralama, silme) tek yazmada topla
        planPush = scope.launch {
            delay(1500)
            runCatching { pushPlansNow() }
        }
    }

    private suspend fun pushPlansNow() {
        val b = backend ?: return
        if (state.value !is AccountState.SignedIn) return
        b.putPlans(json.encodeToString(CloudPlans(PlanRepository.plans.value, PlanRepository.programOrder.value)))
        update { it.copy(lastSync = nowMillis()) }
    }

    private fun readPendingDeletes(): List<String> =
        readAppFile(DELETES_FILE)?.let { runCatching { json.decodeFromString<PendingDeletes>(it).ids }.getOrNull() }.orEmpty()

    // ---------------------------------------------------------------- günlük hak ve Pro

    /**
     * Hareket açılmadan önce çağrılır. Hesap yoksa ya da Pro ise her zaman true.
     * İnternet yoksa telefondaki sayaçla karar verilir.
     */
    suspend fun requestExercise(exerciseId: String): Boolean {
        val s = state.value as? AccountState.SignedIn ?: return state.value !is AccountState.SignedOut
        if (s.isPro) return true
        if (exerciseId in s.todaysExercises && readQuotaDay(s.user.uid) == turkeyDay(nowMillis())) return true
        val b = requireBackend()
        val response = runCatching { b.claimExercise(exerciseId) }.getOrNull()
        val (allowed, todays) = if (response != null) {
            response.allowed to response.exerciseIds
        } else {
            val local = readQuota(s.user.uid)
            val ok = canOpenFree(local, exerciseId)
            ok to (if (ok) (local + exerciseId).distinct() else local)
        }
        writeQuota(s.user.uid, todays)
        update { it.copy(todaysExercises = todays) }
        return allowed
    }

    /** Ana ekran için: bugün kaç farklı hareket açıldı (gün dönünce sıfır). */
    fun usedToday(s: AccountState.SignedIn): Int =
        if (readQuotaDay(s.user.uid) == turkeyDay(nowMillis())) s.todaysExercises.distinct().size else 0

    suspend fun prices(): ProPrices? = runCatching { backend?.prices() }.getOrNull()

    suspend fun buy(plan: ProPlan): Boolean {
        val ok = requireBackend().buy(plan)
        if (ok) refreshPro()
        return ok
    }

    suspend fun restorePurchases(): Boolean {
        val ok = requireBackend().restorePurchases()
        refreshPro()
        return ok
    }

    suspend fun refreshPro() {
        val b = backend ?: return
        val pro = runCatching { b.isPro() }.getOrNull() ?: return
        update { it.copy(isPro = pro) }
    }

    fun openSubscriptionSettings() { backend?.openSubscriptionSettings() }

    private fun readQuotaFile(): QuotaCache? =
        readAppFile(QUOTA_FILE)?.let { runCatching { json.decodeFromString<QuotaCache>(it) }.getOrNull() }

    private fun readQuotaDay(uid: String): String? = readQuotaFile()?.takeIf { it.uid == uid }?.day

    private fun readQuota(uid: String): List<String> {
        val q = readQuotaFile() ?: return emptyList()
        return if (q.uid == uid && q.day == turkeyDay(nowMillis())) q.exercises else emptyList()
    }

    private fun writeQuota(uid: String, exercises: List<String>) {
        runCatching { writeAppFile(QUOTA_FILE, json.encodeToString(QuotaCache(uid, turkeyDay(nowMillis()), exercises.distinct()))) }
    }

    private fun requireBackend(): AccountBackend =
        backend ?: throw AccountException("Hesap sistemi bu sürümde kullanılamıyor.")

    private fun update(f: (AccountState.SignedIn) -> AccountState.SignedIn) {
        val s = _state.value
        if (s is AccountState.SignedIn) _state.value = f(s)
    }
}
