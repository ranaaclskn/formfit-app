package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ranaaclskn.formfit.data.FREE_DAILY_EXERCISES
import com.ranaaclskn.formfit.data.ProPlan
import com.ranaaclskn.formfit.data.ProPrices
import com.ranaaclskn.formfit.resources.Res
import com.ranaaclskn.formfit.resources.app_logo
import org.jetbrains.compose.resources.painterResource


// ---------------------------------------------------------------- Giriş / kayıt

/**
 * Giriş ekranı: Google ile tek dokunuş ya da e-posta + şifre.
 * [register] true ise aynı ekran "Hesap oluştur" olarak çalışır.
 */
@Composable
fun LoginScreen(
    onGoogle: () -> Unit,
    onSubmit: (email: String, password: String, register: Boolean) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    error: String? = null,
    info: String? = null,
    busy: Boolean = false,
    initialRegister: Boolean = false,
    initialEmail: String = "",
    initialPassword: String = "",
) {
    var register by rememberSaveable { mutableStateOf(initialRegister) }
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var password by rememberSaveable { mutableStateOf(initialPassword) }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    // Kısa ekranlarda (küçük telefon, açık klavye) her şey kaydırmadan sığsın diye sıkışır
    BoxWithConstraints(Modifier.fillMaxSize().background(FfColors.Background)) {
    val compact = maxHeight < 800.dp
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(if (compact) 14.dp else 36.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(Res.drawable.app_logo), null, Modifier.size(if (compact) 44.dp else 64.dp))
            Spacer(Modifier.width(12.dp))
            Overline("FORMFIT")
        }
        Spacer(Modifier.height(if (compact) 10.dp else 18.dp))
        Text(
            if (register) "HESABINI OLUŞTUR" else "TEKRAR HOŞ GELDİN",
            style = if (compact) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayMedium,
            color = FfColors.Text,
        )
        if (!compact) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Antrenmanların, tekrarların ve programların hesabında saklanır. Telefon değiştirsen de hepsi seninle gelir.",
                style = MaterialTheme.typography.bodyMedium,
                color = FfColors.TextSecondary,
            )
        }
        Spacer(Modifier.height(if (compact) 14.dp else 22.dp))

        GoogleButton(onGoogle)

        Row(Modifier.padding(vertical = if (compact) 10.dp else 16.dp), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = FfColors.Border)
            Overline("ya da e-posta ile", Modifier.padding(horizontal = 12.dp))
            HorizontalDivider(Modifier.weight(1f), color = FfColors.Border)
        }

        FfTextField(email, { email = it }, "E-posta adresin", Icons.Filled.Mail, KeyboardType.Email)
        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
        FfTextField(
            password, { password = it }, "Şifren", Icons.Filled.Lock, KeyboardType.Password,
            hidden = !showPassword,
            trailing = {
                Icon(
                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    if (showPassword) "Şifreyi gizle" else "Şifreyi göster",
                    tint = FfColors.TextMuted,
                    modifier = Modifier.clip(CircleShape).clickable { showPassword = !showPassword }.padding(8.dp),
                )
            },
        )
        if (register) {
            Text(
                "En az 8 karakter.",
                style = MaterialTheme.typography.bodySmall,
                color = FfColors.TextMuted,
                modifier = Modifier.padding(start = 6.dp, top = 6.dp),
            )
        } else {
            Text(
                "Şifremi unuttum",
                style = MaterialTheme.typography.labelMedium,
                color = FfColors.Accent,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) { onForgotPassword(email) }
                    .padding(8.dp),
            )
        }
        if (!error.isNullOrBlank()) {
            Text(
                error,
                style = MaterialTheme.typography.bodySmall,
                color = FfColors.Bad,
                modifier = Modifier.padding(top = 8.dp, start = 6.dp),
            )
        }
        if (!info.isNullOrBlank()) {
            Text(
                info,
                style = MaterialTheme.typography.bodySmall,
                color = FfColors.Good,
                modifier = Modifier.padding(top = 8.dp, start = 6.dp),
            )
        }
        Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
        PrimaryButton(
            if (busy) "Lütfen bekle…" else if (register) "Hesap oluştur" else "Giriş yap",
            { if (!busy) onSubmit(email.trim(), password, register) },
            Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(if (compact) 6.dp else 18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (register) "Zaten hesabın var mı?" else "Hesabın yok mu?",
                style = MaterialTheme.typography.bodyMedium,
                color = FfColors.TextSecondary,
            )
            Text(
                if (register) "Giriş yap" else "Kayıt ol",
                style = MaterialTheme.typography.labelLarge,
                color = FfColors.Accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) { register = !register }
                    .padding(8.dp),
            )
        }
        Spacer(Modifier.weight(1f, fill = false))
        Spacer(Modifier.height(if (compact) 8.dp else 20.dp))
        Text(
            "Devam ederek Kullanım Koşulları'nı ve Gizlilik Politikası'nı kabul etmiş olursun. Kamera görüntün telefonundan hiçbir zaman çıkmaz.",
            style = MaterialTheme.typography.bodySmall,
            color = FfColors.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = if (compact) 8.dp else 20.dp),
        )
    }
    }
}

@Composable
private fun GoogleButton(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(FfColors.Background)
            .border(1.dp, FfColors.Border, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GoogleG()
        Spacer(Modifier.width(12.dp))
        Text("GOOGLE İLE DEVAM ET", style = MaterialTheme.typography.labelLarge, color = FfColors.Text)
    }
}

/** Google'ın renkli "G" harfi (marka kuralına uygun: beyaz zemin, renkli G). */
@Composable
private fun GoogleG() {
    Text(
        "G",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF4285F4),
    )
}

@Composable
private fun FfTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboard: KeyboardType,
    hidden: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(label, color = FfColors.TextMuted) },
        leadingIcon = { Icon(icon, null, tint = FfColors.TextMuted) },
        trailingIcon = trailing,
        singleLine = true,
        visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.titleMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FfColors.Accent,
            unfocusedBorderColor = FfColors.Border,
            cursorColor = FfColors.Accent,
            focusedContainerColor = FfColors.Card,
            unfocusedContainerColor = FfColors.Card,
            focusedTextColor = FfColors.Text,
            unfocusedTextColor = FfColors.Text,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

// ---------------------------------------------------------------- Pro

/**
 * Pro satın alma ekranı. [reason] kullanıcının buraya neden geldiğini söyler
 * (ör. günlük hak bitti ya da yapay zekâ programı istendi).
 */
@Composable
fun ProScreen(
    prices: ProPrices?,
    onClose: () -> Unit,
    onBuy: (ProPlan) -> Unit,
    onRestore: () -> Unit,
    reason: String? = null,
    message: String? = null,
    busy: Boolean = false,
) {
    var plan by rememberSaveable { mutableStateOf(ProPlan.YEARLY) }
    // Kısa ekranda iki plan seçeneği de kaydırmadan görünsün
    BoxWithConstraints(Modifier.fillMaxSize().background(FfColors.Background)) {
    val compact = maxHeight < 800.dp
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                ProBadge()
                Spacer(Modifier.weight(1f))
                RoundIconButton(Icons.Filled.Close, "Kapat", onClose)
            }
            Spacer(Modifier.height(if (compact) 6.dp else 12.dp))
            Text(
                "FORMUNU\nSINIRSIZ ÇALIŞ",
                style = if (compact) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge,
                color = FfColors.Text,
            )
            if (reason != null) {
                Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
                Text(
                    reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FfColors.Text,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(FfColors.SurfaceHigh)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
            Spacer(Modifier.height(if (compact) 10.dp else 20.dp))
            Benefit(Icons.Filled.AllInclusive, "Sınırsız hareket", "Günde $FREE_DAILY_EXERCISES hareket sınırı kalkar; 33 hareketin hepsini dilediğin kadar çalış.", compact)
            Benefit(Icons.Filled.AutoAwesome, "Yapay zekâ ile kişisel program", "Hedefine, seviyene ve ekipmanına göre haftalık program hazırlanır.", compact)
            Benefit(Icons.Filled.History, "Tüm geçmişin bulutta", "Antrenmanların ve hatalarının detaylı geçmişi, her cihazda.", compact)
            Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
            PlanOption(
                selected = plan == ProPlan.YEARLY,
                title = "Yıllık",
                price = (prices?.yearly ?: "…") + " / yıl",
                note = prices?.let { "Ayda yalnızca ${it.yearlyPerMonth}" } ?: "Yılda bir ödeme",
                badge = prices?.yearlySaving,
            ) { plan = ProPlan.YEARLY }
            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
            PlanOption(
                selected = plan == ProPlan.MONTHLY,
                title = "Aylık",
                price = (prices?.monthly ?: "…") + " / ay",
                note = "İstediğin zaman iptal et",
                badge = null,
            ) { plan = ProPlan.MONTHLY }
            Spacer(Modifier.height(if (compact) 4.dp else 16.dp))
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = if (compact) 6.dp else 12.dp)) {
            if (!message.isNullOrBlank()) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = FfColors.Text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                )
            }
            PrimaryButton(if (busy) "Lütfen bekle…" else "Pro'ya geç", { if (!busy) onBuy(plan) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Text(
                "Abonelik Google Play hesabından ödenir ve dönem bitmeden 24 saat önce iptal edilmezse kendiliğinden yenilenir. Play Store › Abonelikler'den istediğin zaman iptal edebilirsin.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                color = FfColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Satın alımları geri yükle",
                style = MaterialTheme.typography.labelMedium,
                color = FfColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onRestore)
                    .padding(if (compact) 6.dp else 10.dp),
            )
        }
    }
    }
}

@Composable
fun ProBadge(modifier: Modifier = Modifier) {
    Text(
        "PRO",
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.ExtraBold),
        color = FfColors.OnAccent,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(FfColors.Accent)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

@Composable
private fun Benefit(icon: ImageVector, title: String, text: String, compact: Boolean = false) {
    Row(Modifier.padding(vertical = if (compact) 3.dp else 8.dp), verticalAlignment = if (compact) Alignment.CenterVertically else Alignment.Top) {
        Box(
            Modifier.size(if (compact) 32.dp else 40.dp).clip(RoundedCornerShape(12.dp)).background(FfColors.Surface),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = FfColors.Accent, modifier = Modifier.size(22.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = FfColors.Text)
            if (!compact) Text(text, style = MaterialTheme.typography.bodySmall, color = FfColors.TextSecondary)
        }
    }
}

@Composable
private fun PlanOption(selected: Boolean, title: String, price: String, note: String, badge: String?, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) FfColors.Surface else FfColors.Background)
            .border(if (selected) 2.dp else 1.dp, if (selected) FfColors.Accent else FfColors.Border, RoundedCornerShape(18.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) FfColors.Accent else Color.Transparent)
                .border(2.dp, if (selected) FfColors.Accent else FfColors.Border, CircleShape),
            contentAlignment = Alignment.Center,
        ) { if (selected) Icon(Icons.Filled.Check, null, tint = FfColors.OnAccent, modifier = Modifier.size(16.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title.trUpper(), style = MaterialTheme.typography.titleLarge, color = FfColors.Text)
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = FfColors.Good,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(FfColors.Good.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Text(note, style = MaterialTheme.typography.bodySmall, color = FfColors.TextSecondary)
        }
        Text(price, style = MaterialTheme.typography.titleSmall, color = FfColors.Text)
    }
}

// ---------------------------------------------------------------- Günlük hak

/** Antrenman ana sayfasında ücretsiz kullanıcıya kalan günlük hakkı gösterir. */
@Composable
fun FreeQuotaStrip(usedToday: Int, onUpgrade: () -> Unit, modifier: Modifier = Modifier) {
    val left = (FREE_DAILY_EXERCISES - usedToday).coerceAtLeast(0)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FfColors.Surface)
            .border(1.dp, FfColors.Border, RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onUpgrade)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                if (left == 0) "Bugünkü ücretsiz hakların bitti" else "Bugün $left ücretsiz hareket hakkın var",
                style = MaterialTheme.typography.titleSmall,
                color = FfColors.Text,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(FREE_DAILY_EXERCISES) { i ->
                    Box(
                        Modifier
                            .width(34.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (i < usedToday) FfColors.Border else FfColors.Accent),
                    )
                }
            }
        }
        ProBadge()
        Icon(Icons.Filled.ChevronRight, null, tint = FfColors.TextMuted)
    }
}

/** Ücretsiz hak bitince yeni bir hareket seçildiğinde açılan kutu. */
@Composable
fun DailyLimitCard(onUpgrade: () -> Unit, onLater: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(FfColors.Background)
            .padding(24.dp),
    ) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(FfColors.Surface),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Lock, null, tint = FfColors.Accent, modifier = Modifier.size(26.dp)) }
        Spacer(Modifier.height(16.dp))
        Text("BUGÜNLÜK BU KADAR", style = MaterialTheme.typography.headlineLarge, color = FfColors.Text)
        Spacer(Modifier.height(8.dp))
        Text(
            "Bugün $FREE_DAILY_EXERCISES farklı hareket denedin. Bu hareketleri tekrar çalışabilirsin; yenileri yarın açılır. Pro ile hepsi şimdi açık.",
            style = MaterialTheme.typography.bodyMedium,
            color = FfColors.TextSecondary,
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Pro'yu incele", onUpgrade, Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        SecondaryButton("Yarın devam ederim", onLater, Modifier.fillMaxWidth())
    }
}

// ---------------------------------------------------------------- Hesap

data class AccountSummary(
    val name: String?,
    val email: String,
    val isPro: Boolean,
    val proUntil: String?,
    val usedToday: Int,
    val workouts: Int,
    val reps: Int,
    val programs: Int,
    /** "Tüm geçmişin hesabına kaydedildi · 2 dk önce" gibi. */
    val lastSync: String,
    val synced: Boolean = true,
)

@Composable
fun AccountScreen(
    account: AccountSummary,
    onBack: () -> Unit,
    onUpgrade: () -> Unit,
    onManageSubscription: () -> Unit,
    onChangePassword: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    message: String? = null,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(FfColors.Background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Geri", onBack)
        }
        Row(Modifier.padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(FfColors.Accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    (account.name ?: account.email).take(1).trUpper(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = FfColors.OnAccent,
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Overline("Hesabım")
                Text(
                    (account.name ?: "Sporcu").trUpper(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = FfColors.Text,
                )
                Text(account.email, style = MaterialTheme.typography.bodyMedium, color = FfColors.TextSecondary)
            }
        }

        // Üyelik kartı
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (account.isPro) FfColors.Accent else FfColors.Surface)
                .border(1.dp, if (account.isPro) FfColors.Accent else FfColors.Border, RoundedCornerShape(22.dp))
                .padding(18.dp),
        ) {
            val onCard = if (account.isPro) FfColors.OnAccent else FfColors.Text
            Overline("Üyelik", color = onCard.copy(alpha = 0.6f))
            Spacer(Modifier.height(4.dp))
            if (account.isPro) {
                Text("FORMFIT PRO", style = MaterialTheme.typography.headlineLarge, color = onCard)
                Text(
                    "Sınırsız hareket ve yapay zekâ programı açık." + (account.proUntil?.let { " Yenilenme: $it" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = onCard.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "ABONELİĞİ YÖNET",
                    style = MaterialTheme.typography.labelLarge,
                    color = onCard,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onManageSubscription).padding(vertical = 6.dp),
                )
            } else {
                Text("ÜCRETSİZ", style = MaterialTheme.typography.headlineLarge, color = onCard)
                Text(
                    "Bugün ${account.usedToday}/$FREE_DAILY_EXERCISES hareket kullandın.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FfColors.TextSecondary,
                )
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Pro'ya geç", onUpgrade, Modifier.fillMaxWidth())
            }
        }

        Spacer(Modifier.height(18.dp))
        StatsRow(listOf("Seans" to account.workouts.toString(), "Tekrar" to account.reps.toString(), "Program" to account.programs.toString()))
        Row(
            Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.CloudDone, null, tint = if (account.synced) FfColors.Good else FfColors.TextMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                account.lastSync,
                style = MaterialTheme.typography.bodySmall,
                color = FfColors.TextSecondary,
            )
        }

        if (!message.isNullOrBlank()) {
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = FfColors.Text,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FfColors.SurfaceHigh)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(FfColors.Card)
                .border(1.dp, FfColors.Border, RoundedCornerShape(20.dp)),
        ) {
            AccountRow(Icons.Filled.Key, "Şifreyi değiştir", FfColors.Text, onChangePassword)
            HorizontalDivider(color = FfColors.Border)
            AccountRow(Icons.AutoMirrored.Filled.Logout, "Çıkış yap", FfColors.Text, onSignOut)
            HorizontalDivider(color = FfColors.Border)
            AccountRow(Icons.Filled.DeleteOutline, "Hesabımı ve verilerimi sil", FfColors.Bad, onDeleteAccount)
        }
        Text(
            "Hesabını silersen antrenman geçmişin ve programların kalıcı olarak silinir. Pro aboneliğin varsa Google Play'den ayrıca iptal etmen gerekir.",
            style = MaterialTheme.typography.bodySmall,
            color = FfColors.TextMuted,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun AccountRow(icon: ImageVector, text: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(text, style = MaterialTheme.typography.titleSmall, color = color, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, null, tint = FfColors.TextMuted)
    }
}
