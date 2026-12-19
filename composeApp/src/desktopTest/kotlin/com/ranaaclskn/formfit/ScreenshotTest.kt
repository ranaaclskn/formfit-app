package com.ranaaclskn.formfit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import com.ranaaclskn.formfit.model.exerciseById
import com.ranaaclskn.formfit.data.ProPrices
import com.ranaaclskn.formfit.ui.AccountScreen
import com.ranaaclskn.formfit.ui.AccountSummary
import com.ranaaclskn.formfit.ui.BadgesScreen
import com.ranaaclskn.formfit.ui.LoginScreen
import com.ranaaclskn.formfit.ui.ProScreen
import com.ranaaclskn.formfit.ui.FfColors
import com.ranaaclskn.formfit.ui.FormFitTheme
import com.ranaaclskn.formfit.ui.OnboardingScreen
import com.ranaaclskn.formfit.ui.PrepScreen
import com.ranaaclskn.formfit.ui.SettingsScreen
import com.ranaaclskn.formfit.ui.WorkoutHomeScreen
import com.ranaaclskn.formfit.ui.WorkoutScreen
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Ekranları pencere ya da emülatör açmadan PNG olarak çizer (telefon boyutu 1080×2400).
 * Görsel kontrol için: SHOT_DIR=/klasör ./gradlew :composeApp:desktopTest
 */
@OptIn(ExperimentalComposeUiApi::class)
class ScreenshotTest {
    private val dir = File(System.getenv("SHOT_DIR") ?: "build/screenshots").apply { mkdirs() }

    /** Varsayılan: 411×914 dp telefon. small = 360×740 dp (küçük telefon). */
    private fun shot(name: String, small: Boolean = false, content: @Composable () -> Unit) {
        val scene = ImageComposeScene(width = 1080, height = if (small) 2220 else 2400, density = Density(if (small) 3f else 2.625f)) {
            FormFitTheme { Box(Modifier.fillMaxSize().background(FfColors.Background)) { content() } }
        }
        // Birkaç kare çiz ki yüklenen yazı tipleri ve efektler otursun
        for (i in 0..5) scene.render(i * 100_000_000L)
        val bytes = scene.render(700_000_000L).encodeToData()!!.bytes
        scene.close()
        val file = File(dir, "$name.png")
        file.writeBytes(bytes)
        assertTrue(file.length() > 10_000, "$name boş çizildi")
    }

    @Test
    fun renderScreens() {
        shot("1-tanitim") { OnboardingScreen(onDone = {}) }
        shot("2-anasayfa") { WorkoutHomeScreen(onStart = {}, onSettings = {}, onBadges = {}) }
        shot("3-hazirlik-kilo") { WorkoutScreen(exerciseById("bench-press")!!, onClose = {}, onShowHowTo = {}) }
        shot("4-ayarlar") { SettingsScreen(onBack = {}) }
        shot("5-rozetler") { BadgesScreen(onBack = {}) }
        val account = AccountSummary(
            name = "Rana", email = "ornek@formfit.app", isPro = false, proUntil = null, usedToday = 2,
            workouts = 12, reps = 340, programs = 3, lastSync = "Tüm geçmişin hesabına kaydedildi · 2 dk önce",
        )
        val prices = ProPrices(monthly = "₺79,99", yearly = "₺599,99", yearlyPerMonth = "₺50,00", yearlySaving = "%37 tasarruf")
        for (small in listOf(false, true)) {
            val k = if (small) "-kucuk" else ""
            shot("7-giris$k", small) { LoginScreen(onGoogle = {}, onSubmit = { _, _, _ -> }, onForgotPassword = {}) }
            shot("8-kayit$k", small) { LoginScreen(onGoogle = {}, onSubmit = { _, _, _ -> }, onForgotPassword = {}, initialRegister = true) }
            shot("9-pro$k", small) { ProScreen(prices, onClose = {}, onBuy = {}, onRestore = {}, reason = "Bugünkü 3 ücretsiz hareketini kullandın.") }
            shot("10-hesap$k", small) {
                AccountScreen(account, onBack = {}, onUpgrade = {}, onManageSubscription = {}, onChangePassword = {}, onSignOut = {}, onDeleteAccount = {})
            }
        }
        shot("6-hazirlik") { PrepScreen(exerciseById("squat")!!, timesDone = 0, onBack = {}, onFullGuide = {}, onStart = { _, _ -> }) }
        // Küçük telefonda (360×740 dp) sığıyor mu?
        shot("1-tanitim-kucuk", small = true) { OnboardingScreen(onDone = {}) }
        shot("3-hazirlik-kilo-kucuk", small = true) { WorkoutScreen(exerciseById("bench-press")!!, onClose = {}, onShowHowTo = {}) }
        shot("6-hazirlik-kucuk", small = true) { PrepScreen(exerciseById("squat")!!, timesDone = 0, onBack = {}, onFullGuide = {}, onStart = { _, _ -> }) }
        shot("6-hazirlik-tanidik-kucuk", small = true) { PrepScreen(exerciseById("squat")!!, timesDone = 5, onBack = {}, onFullGuide = {}, onStart = { _, _ -> }) }
    }
}
