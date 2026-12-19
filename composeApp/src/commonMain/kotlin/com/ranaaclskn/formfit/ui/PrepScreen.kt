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
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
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

    // Her şey tek ekrana sığar: gösterim kalan alanı doldurur, uzun anlatım ayrı pencerede açılır
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    BoxWithConstraints(Modifier.fillMaxSize().background(FfColors.Background)) {
        val compact = maxHeight < 780.dp
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = if (compact) 6.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Geri", onBack)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Overline(
                        if (familiar) "Hazırlık · bu hareketi $timesDone kez yaptın" else "Hazırlık · ${exercise.category.title}",
                    )
                    Text(
                        exercise.titleUpper(),
                        style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                        color = FfColors.Text,
                        maxLines = 1,
                    )
                }
            }
            Text(
                exercise.muscles.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = FfColors.TextMuted,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            // Döngüde oynayan hareket gösterimi: kalan alanı doldurur
            Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp, vertical = 8.dp)) {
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

            // Anlatım: tek dokunuşla açılan kısa listeler
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoButton("Doğru form", "${exercise.steps.size} adım", Modifier.weight(1f)) { sheet = "form" }
                InfoButton("Sık hatalar", "${exercise.cautions.size} madde", Modifier.weight(1f)) { sheet = "faults" }
            }

            // Hedef: set ve tekrar sayısı
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Stepper("Set", sets, 1..10, { sets = it }, Modifier.weight(1f), compact)
                Stepper("Tekrar", reps, 1..50, { reps = it }, Modifier.weight(1f), compact)
            }

            // Kamera ipucu (kısa) + başla
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FfColors.SurfaceHigh)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.PhoneAndroid, null, tint = FfColors.Accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "${exercise.cameraAngle.title} · telefonu 2-3 m uzağa, bel hizasına koy",
                    style = MaterialTheme.typography.bodySmall,
                    color = FfColors.TextSecondary,
                    maxLines = 2,
                )
            }
            PrimaryButton(
                if (familiar) "Hemen başla" else "Antrenmana başla",
                { onStart(sets, reps) },
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
                icon = Icons.Filled.Videocam,
            )
        }
    }

    sheet?.let { which ->
        androidx.compose.ui.window.Dialog(onDismissRequest = { sheet = null }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(FfColors.Surface)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
            ) {
                Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        exercise.titleUpper(),
                        style = MaterialTheme.typography.titleLarge,
                        color = FfColors.Text,
                        modifier = Modifier.weight(1f),
                    )
                    RoundIconButton(Icons.Filled.Close, "Kapat", { sheet = null })
                }
                Spacer(Modifier.height(8.dp))
                if (which == "form") SectionCard("Doğru form", exercise.steps, Bullet.NUMBER)
                else SectionCard("Sık yapılan hatalar", exercise.cautions, Bullet.CAUTION)
                Text(
                    "Tüm anlatım ve püf noktaları  ›",
                    style = MaterialTheme.typography.titleSmall,
                    color = FfColors.Accent,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { sheet = null; onFullGuide() }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun InfoButton(title: String, detail: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(FfColors.Card)
            .border(1.dp, FfColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title.trUpper(), style = MaterialTheme.typography.titleSmall, color = FfColors.Text, maxLines = 1)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = FfColors.TextMuted, maxLines = 1)
        }
        Text("›", style = MaterialTheme.typography.titleLarge, color = FfColors.Accent)
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit, modifier: Modifier, compact: Boolean = false) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(FfColors.Card)
            .border(1.dp, FfColors.Border, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 10.dp),
    ) {
        Overline(label, Modifier.padding(start = 4.dp))
        Spacer(Modifier.height(if (compact) 2.dp else 4.dp))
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
