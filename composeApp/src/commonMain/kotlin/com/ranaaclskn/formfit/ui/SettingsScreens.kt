package com.ranaaclskn.formfit.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ranaaclskn.formfit.data.Badge
import com.ranaaclskn.formfit.data.Goal
import com.ranaaclskn.formfit.data.HistoryRepository
import com.ranaaclskn.formfit.data.Level
import com.ranaaclskn.formfit.data.SettingsRepository
import com.ranaaclskn.formfit.data.badges

/** Günlük hatırlatma: aç/kapat ve saat seçimi. Ayarlar ve ilk açılış rehberinde kullanılır. */
@Composable
fun ReminderSettings(modifier: Modifier = Modifier) {
    val settings by SettingsRepository.settings.collectAsState()
    val reminders = rememberReminderController()
    var note by remember { mutableStateOf<String?>(null) }

    fun apply(enabled: Boolean, hour: Int, minute: Int) {
        SettingsRepository.update { it.copy(reminderHour = hour, reminderMinute = minute) }
        if (!enabled) {
            reminders.disable()
            SettingsRepository.update { it.copy(reminderEnabled = false) }
            note = null
            return
        }
        reminders.enable(hour, minute) { granted ->
            SettingsRepository.update { it.copy(reminderEnabled = granted) }
            note = if (granted) "Her gün ${twoDigits(hour)}:${twoDigits(minute)}'de hatırlatacağız."
            else "Bildirim izni verilmedi ya da bu cihazda desteklenmiyor."
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(FfColors.Card)
            .border(1.dp, FfColors.Border, RoundedCornerShape(22.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ANTRENMAN HATIRLATICISI", style = MaterialTheme.typography.titleLarge, color = FfColors.Text)
                Text("Her gün seçtiğin saatte bildirim gelir.", style = MaterialTheme.typography.bodySmall, color = FfColors.TextMuted)
            }
            Switch(
                checked = settings.reminderEnabled,
                onCheckedChange = { apply(it, settings.reminderHour, settings.reminderMinute) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = FfColors.OnAccent,
                    checkedTrackColor = FfColors.Accent,
                    uncheckedThumbColor = FfColors.TextMuted,
                    uncheckedTrackColor = FfColors.SurfaceHigh,
                    uncheckedBorderColor = FfColors.Border,
                ),
            )
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(FfColors.SurfaceHigh).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TimeStep("−") {
                val total = (settings.reminderHour * 60 + settings.reminderMinute - 15 + 1440) % 1440
                apply(settings.reminderEnabled, total / 60, total % 60)
            }
            Text(
                "${twoDigits(settings.reminderHour)}:${twoDigits(settings.reminderMinute)}",
                style = MaterialTheme.typography.displayMedium,
                color = if (settings.reminderEnabled) FfColors.Text else FfColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            TimeStep("+") {
                val total = (settings.reminderHour * 60 + settings.reminderMinute + 15) % 1440
                apply(settings.reminderEnabled, total / 60, total % 60)
            }
        }
        note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = FfColors.TextSecondary) }
    }
}

private fun twoDigits(n: Int) = n.toString().padStart(2, '0')

@Composable
private fun TimeStep(text: String, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape).background(FfColors.Card).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.headlineMedium, color = FfColors.Text) }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val settings by SettingsRepository.settings.collectAsState()
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
            RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Geri", onBack)
        }
        ScreenHeader("FormFit", "Ayarlar")

        Overline("Profil", Modifier.padding(start = 20.dp, top = 8.dp, bottom = 8.dp), color = FfColors.Text)
        OutlinedTextField(
            value = settings.name,
            onValueChange = { v -> SettingsRepository.update { it.copy(name = v) } },
            label = { Text("Adın") },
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
        Overline("Hedef", Modifier.padding(start = 20.dp, top = 14.dp))
        LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Goal.entries) { g -> PillOption(g.title, settings.goal == g) { SettingsRepository.update { it.copy(goal = g) } } }
        }
        Overline("Seviye", Modifier.padding(start = 20.dp, top = 6.dp))
        LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Level.entries) { l -> PillOption(l.title, settings.level == l) { SettingsRepository.update { it.copy(level = l) } } }
        }

        Spacer(Modifier.height(16.dp))
        ReminderSettings(Modifier.padding(horizontal = 20.dp))

        Spacer(Modifier.height(24.dp))
        Overline("Telefon yerleşimi", Modifier.padding(start = 20.dp, bottom = 8.dp), color = FfColors.Text)
        PlacementGuide()

        SecondaryButton(
            "Tanıtımı yeniden göster",
            { SettingsRepository.update { it.copy(onboardingDone = false) } },
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

/** Kazanılan ve kilitli rozetler. */
@Composable
fun BadgesScreen(onBack: () -> Unit) {
    val sessions by HistoryRepository.sessions.collectAsState()
    val list = badges(sessions)
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
            RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Geri", onBack)
        }
        ScreenHeader("Başarılar", "Rozetler", "${list.count { it.earned }}/${list.size} rozet kazandın. Antrenman yaptıkça yenileri açılır.")
        list.forEach { BadgeRow(it) }
    }
}

@Composable
private fun BadgeRow(b: Badge) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(FfColors.Card)
            .border(1.dp, if (b.earned) FfColors.Accent else FfColors.Border, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BadgeMedal(b, 52)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(b.title.trUpper(), style = MaterialTheme.typography.titleLarge, color = if (b.earned) FfColors.Text else FfColors.TextMuted)
            Text(b.description, style = MaterialTheme.typography.bodySmall, color = FfColors.TextMuted)
        }
        Overline(b.progressText, color = if (b.earned) FfColors.Text else FfColors.TextMuted)
    }
}

/** Rozetin yuvarlak simgesi: kazanılmışsa beyaz, değilse sönük. */
@Composable
fun BadgeMedal(b: Badge, sizeDp: Int) {
    Box(
        Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(if (b.earned) FfColors.Accent else FfColors.SurfaceHigh)
            .border(1.dp, if (b.earned) FfColors.Accent else FfColors.Border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            BADGE_SYMBOLS[b.id] ?: "★",
            style = if (sizeDp >= 48) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
            color = if (b.earned) FfColors.OnAccent else FfColors.TextMuted,
        )
    }
}

private val BADGE_SYMBOLS = mapOf(
    "first" to "1", "ten" to "10", "fifty" to "50", "reps100" to "✓", "reps1000" to "✓✓",
    "perfect" to "★", "streak3" to "3🔥", "streak7" to "7🔥", "variety" to "◆", "program" to "▤",
)
