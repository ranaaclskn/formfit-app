package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ranaaclskn.formfit.data.AccountException
import com.ranaaclskn.formfit.data.AccountManager
import com.ranaaclskn.formfit.data.AccountState
import com.ranaaclskn.formfit.data.HistoryRepository
import com.ranaaclskn.formfit.data.PRESET_GROUP
import com.ranaaclskn.formfit.data.PlanRepository
import com.ranaaclskn.formfit.data.programName
import com.ranaaclskn.formfit.data.ProPrices
import com.ranaaclskn.formfit.data.formatDateTime
import com.ranaaclskn.formfit.data.nowMillis
import com.ranaaclskn.formfit.resources.Res
import com.ranaaclskn.formfit.resources.app_logo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private fun Throwable.userMessage(): String =
    (this as? AccountException)?.message ?: "Bir sorun oluştu, lütfen tekrar dene."

/** Açılışta hesap durumu okunurken. */
@Composable
fun AccountLoading() {
    Box(Modifier.fillMaxSize().background(FfColors.Background), contentAlignment = Alignment.Center) {
        Image(painterResource(Res.drawable.app_logo), null, Modifier.size(96.dp))
    }
}

/** Giriş yapılmamışsa uygulama yerine bu ekran açılır. */
@Composable
fun LoginRoute() {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }

    fun run(block: suspend () -> Unit) {
        if (busy) return
        busy = true; error = null; info = null
        scope.launch {
            try { block() } catch (e: Throwable) { error = e.userMessage() } finally { busy = false }
        }
    }

    LoginScreen(
        onGoogle = { run { AccountManager.signInGoogle() } },
        onSubmit = { email, password, register ->
            when {
                email.isBlank() || !email.contains('@') -> error = "Geçerli bir e-posta adresi yaz."
                register && password.length < 8 -> error = "Şifre en az 8 karakter olmalı."
                password.isEmpty() -> error = "Şifreni yaz."
                else -> run { if (register) AccountManager.register(email, password) else AccountManager.signInEmail(email, password) }
            }
        },
        onForgotPassword = { email ->
            run {
                AccountManager.sendPasswordReset(email)
                info = "Şifre yenileme bağlantısı $email adresine gönderildi."
            }
        },
        error = error,
        info = info,
        busy = busy,
    )
}

/** Pro ekranının açılma nedeni. */
enum class ProReason(val text: String?) {
    LIMIT("Bugünkü 3 ücretsiz hareket hakkını kullandın."),
    AI("Yapay zekâ ile kişisel program Pro üyelere özel."),
    MENU(null),
}

@Composable
fun ProRoute(reason: ProReason, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var prices by remember { mutableStateOf<ProPrices?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val state by AccountManager.state.collectAsState()

    LaunchedEffect(Unit) {
        prices = AccountManager.prices()
        if (prices == null) {
            message = if (AccountManager.billingReady) "Fiyatlar yüklenemedi. İnternet bağlantını kontrol et."
            else "Pro abonelik çok yakında açılıyor."
        }
    }
    // Satın alma başarılı olunca ekranı kapat
    LaunchedEffect(state) { if ((state as? AccountState.SignedIn)?.isPro == true) onClose() }

    ProScreen(
        prices = prices,
        onClose = onClose,
        onBuy = { plan ->
            if (!AccountManager.billingReady) {
                message = "Pro abonelik çok yakında açılıyor."
            } else {
                busy = true; message = null
                scope.launch {
                    try {
                        if (!AccountManager.buy(plan)) message = null
                    } catch (e: Throwable) {
                        message = e.userMessage()
                    } finally { busy = false }
                }
            }
        },
        onRestore = {
            busy = true; message = null
            scope.launch {
                try {
                    if (!AccountManager.restorePurchases()) message = "Bu Google hesabında etkin bir Pro abonelik bulunamadı."
                } catch (e: Throwable) {
                    message = e.userMessage()
                } finally { busy = false }
            }
        },
        reason = reason.text,
        message = message,
        busy = busy,
    )
}

private fun syncText(s: AccountState.SignedIn): Pair<String, Boolean> {
    if (s.syncing) return "Geçmişin eşitleniyor…" to false
    val at = s.lastSync ?: return "İnternete bağlanınca geçmişin hesabına kaydedilecek." to false
    val minutes = (nowMillis() - at) / 60_000
    val ago = when {
        minutes < 1 -> "az önce"
        minutes < 60 -> "$minutes dk önce"
        else -> formatDateTime(at)
    }
    return "Tüm geçmişin hesabına kaydedildi · $ago" to true
}

@Composable
fun AccountRoute(onBack: () -> Unit, onUpgrade: () -> Unit) {
    val state by AccountManager.state.collectAsState()
    val s = state as? AccountState.SignedIn ?: return
    val sessions by HistoryRepository.sessions.collectAsState()
    val plans by PlanRepository.plans.collectAsState()
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }
    var confirm by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        AccountManager.refreshPro()
        AccountManager.syncAll()
    }

    val (syncLine, synced) = syncText(s)
    AccountScreen(
        account = AccountSummary(
            name = s.user.name,
            email = s.user.email,
            isPro = s.isPro,
            proUntil = null,
            usedToday = AccountManager.usedToday(s),
            workouts = sessions.size,
            reps = sessions.sumOf { it.reps.size },
            programs = plans.filter { it.group != PRESET_GROUP }.map { it.programName }.distinct().size,
            lastSync = syncLine,
            synced = synced,
        ),
        onBack = onBack,
        onUpgrade = onUpgrade,
        onManageSubscription = { AccountManager.openSubscriptionSettings() },
        onChangePassword = {
            scope.launch {
                message = try {
                    AccountManager.sendPasswordReset(s.user.email)
                    "Şifre belirleme bağlantısı ${s.user.email} adresine gönderildi."
                } catch (e: Throwable) { e.userMessage() }
            }
        },
        onSignOut = { confirm = "signout" },
        onDeleteAccount = { confirm = "delete" },
        message = message,
    )

    when (confirm) {
        "signout" -> AlertDialog(
            onDismissRequest = { confirm = null },
            containerColor = FfColors.Surface,
            title = { Text("ÇIKIŞ YAPILSIN MI?", style = MaterialTheme.typography.headlineMedium) },
            text = { Text("Geçmişin hesabında kalır; tekrar giriş yapınca geri gelir.", color = FfColors.TextSecondary) },
            confirmButton = {
                TextButton({
                    confirm = null
                    scope.launch { AccountManager.signOut() }
                }) { Text("ÇIKIŞ YAP", color = FfColors.Text) }
            },
            dismissButton = { TextButton({ confirm = null }) { Text("VAZGEÇ", color = FfColors.TextSecondary) } },
        )
        "delete" -> AlertDialog(
            onDismissRequest = { if (!busy) confirm = null },
            containerColor = FfColors.Surface,
            title = { Text("HESABIN SİLİNSİN Mİ?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "Hesabın, antrenman geçmişin ve programların kalıcı olarak silinir. Bu işlem geri alınamaz." +
                        if (s.isPro) " Pro aboneliğini Google Play › Abonelikler'den ayrıca iptal etmeyi unutma." else "",
                    color = FfColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton({
                    busy = true
                    scope.launch {
                        try {
                            AccountManager.deleteAccount()
                        } catch (e: Throwable) {
                            message = e.userMessage()
                        } finally {
                            busy = false
                            confirm = null
                        }
                    }
                }) { Text(if (busy) "SİLİNİYOR…" else "KALICI OLARAK SİL", color = FfColors.Bad) }
            },
            dismissButton = { TextButton({ if (!busy) confirm = null }) { Text("VAZGEÇ", color = FfColors.TextSecondary) } },
        )
    }
}

/** Ücretsiz hak bitince açılan kutu (ekranın altında). */
@Composable
fun DailyLimitOverlay(onUpgrade: () -> Unit, onDismiss: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickableNoRipple(onDismiss),
    ) {
        // Kutunun içine dokunmak kapatmasın
        Box(Modifier.align(Alignment.BottomCenter).padding(12.dp).navigationBarsPadding().clickableNoRipple {}) {
            DailyLimitCard(onUpgrade, onDismiss)
        }
    }
}

@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.then(
        Modifier.clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        ),
    )
