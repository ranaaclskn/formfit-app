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
import com.ranaaclskn.formfit.ui.BadgesScreen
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

    private fun shot(name: String, content: @Composable () -> Unit) {
        val scene = ImageComposeScene(width = 1080, height = 2400, density = Density(2.625f)) {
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
        shot("6-hazirlik") { PrepScreen(exerciseById("squat")!!, timesDone = 0, onBack = {}, onFullGuide = {}, onStart = { _, _ -> }) }
    }
}
