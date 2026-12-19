package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ranaaclskn.formfit.data.Goal
import com.ranaaclskn.formfit.data.Level
import com.ranaaclskn.formfit.data.SettingsRepository
import com.ranaaclskn.formfit.model.exerciseById

/** Uygulama ilk açıldığında gösterilen kısa tanıtım ve kurulum. */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableStateOf<Goal?>(null) }
    var level by rememberSaveable { mutableStateOf<Level?>(null) }
    val steps = ONBOARDING_STEPS

    fun finish() {
        SettingsRepository.update { it.copy(onboardingDone = true, name = name.trim(), goal = goal, level = level) }
        onDone()
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(FfColors.Background)) {
        val compact = maxHeight < 800.dp
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 120.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(steps) { i ->
                        Box(
                            Modifier
                                .height(4.dp)
                                .width(if (i == step) 28.dp else 12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (i <= step) FfColors.Accent else FfColors.Border),
                        )
                    }
                }
                if (step < steps - 1) {
                    Text(
                        "ATLA",
                        style = MaterialTheme.typography.labelMedium,
                        color = FfColors.TextMuted,
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { finish() }.padding(8.dp),
                    )
                }
            }
            when (step) {
                0 -> WelcomeStep(compact)
                1 -> ProfileStep(name, { name = it }, goal, { goal = it }, level, { level = it }, compact)
                2 -> {
                    ScreenHeader("Kurulum · 3/$steps", "Telefonu yerleştir", "Doğru sayım için kameranın seni tam ve doğru açıdan görmesi gerekiyor.")
                    PlacementGuide(compact = compact)
                }
                else -> {
                    ScreenHeader("Kurulum · 4/$steps", "Hatırlatıcı kur", "Düzenli antrenman en büyük fark yaratan şey. İstersen her gün aynı saatte hatırlatalım.")
                    ReminderSettings(Modifier.padding(horizontal = 20.dp))
                }
            }
        }
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(FfColors.Background)
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (step > 0) SecondaryButton("Geri", { step-- }, Modifier.weight(1f))
            PrimaryButton(
                when (step) {
                    0 -> "Başlayalım"
                    steps - 1 -> "Uygulamaya geç"
                    else -> "Devam"
                },
                onClick = { if (step < steps - 1) step++ else finish() },
                modifier = Modifier.weight(if (step > 0) 1.5f else 1f),
            )
        }
    }
}

/** Rehberdeki adım sayısı. */
const val ONBOARDING_STEPS = 4

@Composable
private fun WelcomeStep(compact: Boolean) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        ExerciseDemoView(
            exerciseById("squat")!!.demo,
            playing = true,
            speed = 1f,
            showCue = false,
            modifier = Modifier.fillMaxWidth().height(if (compact) 170.dp else 260.dp),
        )
        Spacer(Modifier.height(24.dp))
        Overline("FORMFIT'e hoş geldin")
        Spacer(Modifier.height(6.dp))
        Text(
            "FORMUNU\nKAMERA İZLESİN",
            style = if (compact) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayLarge,
            color = FfColors.Text,
        )
        Spacer(Modifier.height(18.dp))
        listOf(
            "Kamera hareketini izler, her tekrarı doğru ya da yanlış sayar.",
            "Sesli koç hatalarını anında söyler; ekrana bakman gerekmez.",
            "Programını oluştur, kilonu ve gelişimini takip et.",
            "Görüntün telefonundan hiçbir yere gönderilmez.",
        ).forEach { line ->
            Row(Modifier.padding(vertical = if (compact) 3.dp else 6.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.padding(top = 7.dp).size(6.dp).clip(CircleShape).background(FfColors.Accent))
                Spacer(Modifier.width(12.dp))
                Text(
                    line,
                    style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                    color = FfColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun ProfileStep(
    name: String,
    onName: (String) -> Unit,
    goal: Goal?,
    onGoal: (Goal) -> Unit,
    level: Level?,
    onLevel: (Level) -> Unit,
    compact: Boolean = false,
) {
    ScreenHeader("Kurulum · 2/$ONBOARDING_STEPS", "Seni tanıyalım", "Önerileri sana göre ayarlamak için. İstediğin zaman değiştirebilirsin.")
    OutlinedTextField(
        value = name,
        onValueChange = onName,
        label = { Text("Adın (isteğe bağlı)") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.titleMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = FfColors.Accent,
            unfocusedBorderColor = FfColors.Border,
            focusedLabelColor = FfColors.Text,
            unfocusedLabelColor = FfColors.TextMuted,
            cursorColor = FfColors.Accent,
            focusedContainerColor = FfColors.Card,
            unfocusedContainerColor = FfColors.Card,
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
    )
    Spacer(Modifier.height(18.dp))
    Overline("Hedefin", Modifier.padding(horizontal = 20.dp))
    Goal.entries.forEach { g -> ChoiceCard(g.title, g.description.takeUnless { compact }, g == goal) { onGoal(g) } }
    Spacer(Modifier.height(12.dp))
    Overline("Seviyen", Modifier.padding(horizontal = 20.dp))
    Level.entries.forEach { l -> ChoiceCard(l.title, l.description.takeUnless { compact }, l == level) { onLevel(l) } }
}

@Composable
fun ChoiceCard(title: String, description: String?, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) FfColors.Accent else FfColors.Card)
            .border(1.dp, if (selected) FfColors.Accent else FfColors.Border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = if (description == null) 10.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title.trUpper(), style = MaterialTheme.typography.titleLarge, color = if (selected) FfColors.OnAccent else FfColors.Text)
            if (description != null) {
                Text(description, style = MaterialTheme.typography.bodySmall, color = if (selected) FfColors.OnAccent.copy(alpha = 0.7f) else FfColors.TextMuted)
            }
        }
    }
}
