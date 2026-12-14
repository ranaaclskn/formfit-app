package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ranaaclskn.formfit.model.Exercise

/** Bu kadar kez yapılan hareketin anlatımı kısaltılır; kullanıcı her seferinde okumak zorunda kalmasın. */
const val FAMILIAR_AFTER = 3

/**
 * Antrenman öncesi hazırlık ekranı: hareketi döngüde gösterir, doğru formu ve sık hataları
 * özetler, set/tekrar ayarlatır. Kamera ancak "Antrenmana başla"ya basınca açılır.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrepScreen(
    exercise: Exercise,
    timesDone: Int,
    onBack: () -> Unit,
    onFullGuide: () -> Unit,
    onStart: (sets: Int, reps: Int) -> Unit,
) {
    var playing by rememberSaveable { mutableStateOf(true) }
    var speed by rememberSaveable { mutableFloatStateOf(1f) }
    var sets by rememberSaveable { mutableIntStateOf(exercise.sets) }
    var reps by rememberSaveable { mutableIntStateOf(exercise.reps) }
    val familiar = timesDone >= FAMILIAR_AFTER
    var guideOpen by rememberSaveable { mutableStateOf(!familiar) }

    Box(Modifier.fillMaxSize().background(FfColors.Background)) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 190.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Geri", onBack)
                Spacer(Modifier.weight(1f))
                Overline("Hazırlık · ${exercise.category.title}")
            }
            Text(
                exercise.titleUpper(),
                style = MaterialTheme.typography.displayMedium,
                color = FfColors.Text,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )

            // Döngüde oynayan hareket gösterimi
            Box(Modifier.fillMaxWidth().height(300.dp).padding(horizontal = 20.dp, vertical = 8.dp)) {
                ExerciseDemoView(exercise, playing = playing, speed = speed, modifier = Modifier.fillMaxSize())
                Row(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(42.dp).clip(CircleShape).background(FfColors.Accent).clickable { playing = !playing },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            if (playing) "Durdur" else "Oynat",
                            tint = FfColors.OnAccent,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    SpeedToggle(speed) { speed = it }
                }
            }

            FlowRow(
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                exercise.muscles.forEach { Chip(it) }
            }

            if (guideOpen) {
                SectionCard("Doğru form", exercise.steps, Bullet.NUMBER)
                SectionCard("Sık yapılan hatalar", exercise.cautions.take(3), Bullet.CAUTION)
                Text(
                    "Tüm anlatım ve püf noktaları  ›",
                    style = MaterialTheme.typography.titleSmall,
                    color = FfColors.Accent,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onFullGuide)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                )
            } else {
                // Hareketi tanıyan kullanıcı: anlatım kapalı gelir, isterse tek dokunuşla açar
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(FfColors.Card)
                        .border(1.dp, FfColors.Border, RoundedCornerShape(20.dp))
                        .clickable { guideOpen = true }
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("BU HAREKETİ $timesDone KEZ YAPTIN", style = MaterialTheme.typography.titleMedium, color = FfColors.Text)
                        Spacer(Modifier.height(2.dp))
                        Text("Anlatımı kısalttık. Hatırlamak istersen dokun.", style = MaterialTheme.typography.bodySmall, color = FfColors.TextMuted)
                    }
                    Text("Göster ›", style = MaterialTheme.typography.titleSmall, color = FfColors.Accent)
                }
            }

            // Hedef: set ve tekrar sayısı
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Stepper("Set", sets, 1..10, { sets = it }, Modifier.weight(1f))
                Stepper("Tekrar", reps, 1..50, { reps = it }, Modifier.weight(1f))
            }
        }

        // Sabit alt kısım: kamera ipucu + başla
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, FfColors.Background, FfColors.Background)))
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FfColors.SurfaceHigh)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.PhoneAndroid, null, tint = FfColors.Accent, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Overline("Kamera · ${exercise.cameraAngle.title}")
                    Text(exercise.setup, style = MaterialTheme.typography.bodySmall, color = FfColors.TextSecondary)
                }
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                if (familiar) "Hemen başla" else "Antrenmana başla",
                { onStart(sets, reps) },
                Modifier.fillMaxWidth(),
                icon = Icons.Filled.Videocam,
            )
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(FfColors.Card)
            .border(1.dp, FfColors.Border, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Overline(label, Modifier.padding(start = 4.dp))
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepButton(Icons.Filled.Remove, "$label azalt", value > range.first) { onChange(value - 1) }
            Text(
                "$value",
                style = MaterialTheme.typography.headlineMedium,
                color = FfColors.Text,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            StepButton(Icons.Filled.Add, "$label artır", value < range.last) { onChange(value + 1) }
        }
    }
}

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (enabled) FfColors.SurfaceHigh else FfColors.SurfaceHigh.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = if (enabled) FfColors.Text else FfColors.TextMuted, modifier = Modifier.size(20.dp))
    }
}
