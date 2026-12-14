package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ranaaclskn.formfit.analysis.Vec
import com.ranaaclskn.formfit.demo.DemoAnimation
import com.ranaaclskn.formfit.demo.DemoView
import com.ranaaclskn.formfit.demo.Joint
import com.ranaaclskn.formfit.demo.figure.FigEx
import com.ranaaclskn.formfit.demo.figure.FigureLibrary
import com.ranaaclskn.formfit.demo.figure.cycleMs
import com.ranaaclskn.formfit.demo.figure.drawFigureCard
import com.ranaaclskn.formfit.demo.figure.gymStyle
import com.ranaaclskn.formfit.demo.figure.progressAt
import com.ranaaclskn.formfit.model.EXERCISES
import com.ranaaclskn.formfit.model.Exercise
import kotlin.math.min

/**
 * Hareketin nasıl yapıldığını gösteren animasyonlu video. [playing] false iken durur,
 * [speed] 0.5 = yarı hız.
 */
@Composable
fun ExerciseDemoView(
    demo: DemoAnimation,
    playing: Boolean,
    speed: Float,
    modifier: Modifier = Modifier,
    showCue: Boolean = true,
    /** Durdurulmuşken gösterilecek poz (0 = başlangıç, 1 = bitiş). */
    stillProgress: Float = 0f,
) {
    val figure = remember(demo) { EXERCISES.firstOrNull { it.demo === demo }?.let { FigureLibrary.get(it.id) } }
    DemoOrFigure(demo, figure, playing, speed, modifier, showCue, stillProgress)
}

/** Egzersizin figür animasyonu (yoksa eski çubuk figür). */
@Composable
fun ExerciseDemoView(
    exercise: Exercise,
    playing: Boolean,
    speed: Float,
    modifier: Modifier = Modifier,
    showCue: Boolean = true,
    /** Durdurulmuşken gösterilecek poz (0 = başlangıç, 1 = bitiş). */
    stillProgress: Float = 0f,
) {
    val figure = remember(exercise.id) { FigureLibrary.get(exercise.id) }
    DemoOrFigure(exercise.demo, figure, playing, speed, modifier, showCue, stillProgress)
}

@Composable
private fun DemoOrFigure(
    demo: DemoAnimation,
    figure: FigEx?,
    playing: Boolean,
    speed: Float,
    modifier: Modifier,
    showCue: Boolean,
    stillProgress: Float,
) {
    if (figure != null) ExerciseFigureView(figure, playing, speed, modifier, showCue, stillProgress)
    else StickFigureDemoView(demo, playing, speed, modifier, showCue, stillProgress)
}

/**
 * Spor salonunda, kıyafetli kadın figürüyle hareket animasyonu. Çalışan kaslar turuncu,
 * hareket yolu kesikli çizgi. İki görünümlü hareketlerde kart ikiye bölünür.
 */
@Composable
fun ExerciseFigureView(
    figure: FigEx,
    playing: Boolean,
    speed: Float,
    modifier: Modifier = Modifier,
    showCue: Boolean = true,
    stillProgress: Float = 0f,
) {
    var cycle by remember(figure) { mutableFloatStateOf(0f) }
    LaunchedEffect(figure, playing, speed) {
        if (!playing) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            cycle += (now - last) / 1_000_000f / figure.cycleMs * speed
            if (cycle > 1000f) cycle -= 1000f
            last = now
        }
    }
    val (progress, towardEnd) = if (!playing && cycle == 0f) stillProgress to true else figure.progressAt(cycle)
    val labels = figure.dual?.let { figure.dualLabels ?: listOf("Önden", "Yandan") }

    Box(modifier.clip(RoundedCornerShape(if (showCue) 24.dp else 12.dp)).background(gymStyle.wallBottom)) {
        Canvas(Modifier.fillMaxSize()) {
            val u = 1.dp.toPx()
            // Küçük önizlemede kenar boşlukları da küçülür
            val compact = size.minDimension < 120 * u
            drawFigureCard(
                figure, progress, u,
                top = if (showCue) 46 * u else if (compact) 2 * u else 10 * u,
                pad = if (compact) 2 * u else if (labels != null) 18 * u else 16 * u,
                compact = compact,
            )
        }
        if (labels != null && showCue) Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)) {
            for (l in labels) Text(
                l, color = gymStyle.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
            )
        }
        if (showCue) Text(
            if (towardEnd) figure.to else figure.back,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.6f))
                .border(1.dp, FfColors.Border, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

/** Eski çubuk figür: figür verisi olmayan hareketler için yedek. */
@Composable
private fun StickFigureDemoView(
    demo: DemoAnimation,
    playing: Boolean,
    speed: Float,
    modifier: Modifier = Modifier,
    showCue: Boolean = true,
    /** Durdurulmuşken gösterilecek poz (0 = başlangıç, 1 = bitiş). */
    stillProgress: Float = 0f,
) {
    var cycle by remember(demo) { mutableFloatStateOf(0f) }
    LaunchedEffect(demo, playing, speed) {
        if (!playing) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            cycle += (now - last) / 1_000_000f / demo.cycleMs * speed
            if (cycle > 1000f) cycle -= 1000f
            last = now
        }
    }
    val (progress, towardEnd) = if (!playing && cycle == 0f) stillProgress to true else demo.progressAt(cycle)

    // Kadrajı tüm döngüye göre bir kez hesapla ki figür zıplamasın
    val bounds = remember(demo) {
        var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
        for (i in 0..20) {
            for (v in demo.jointsAt(i / 20f).values) {
                minX = min(minX, v.x); minY = min(minY, v.y)
                maxX = maxOf(maxX, v.x); maxY = maxOf(maxY, v.y)
            }
        }
        floatArrayOf(minX - 14f, minY - 14f, maxX + 14f, maxY + 6f)
    }

    Box(
        modifier
            .clip(RoundedCornerShape(if (showCue) 24.dp else 16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF1E1E1E), Color(0xFF0E0E0E)))),
    ) {
        Canvas(Modifier.fillMaxSize().padding(if (showCue) 16.dp else 6.dp)) {
            val (bx0, by0, bx1, by1) = bounds.toList()
            val scale = min(size.width / (bx1 - bx0), (size.height - (if (showCue) 28.dp.toPx() else 0f)) / (by1 - by0))
            val ox = (size.width - (bx1 - bx0) * scale) / 2f - bx0 * scale
            val oy = size.height - 4.dp.toPx() - by1 * scale
            fun p(v: Vec) = Offset(v.x * scale + ox, v.y * scale + oy)

            // Zemin
            drawLine(
                Color.White.copy(alpha = 0.14f),
                Offset(0f, (by1 - 6f) * scale + oy),
                Offset(size.width, (by1 - 6f) * scale + oy),
                strokeWidth = 2.dp.toPx(),
            )

            val j = demo.jointsAt(progress)
            val near = Color.White
            val far = if (demo.view == DemoView.SIDE) Color(0xFF5A5A5A) else Color.White
            // Çizgi kalınlığı figürün boyuna göre; küçük önizlemede de orantılı görünsün
            val w = (5f * scale).coerceIn(2.5.dp.toPx(), 7.dp.toPx())
            fun bone(a: Joint, b: Joint, c: Color) =
                drawLine(c, p(j.getValue(a)), p(j.getValue(b)), strokeWidth = w, cap = StrokeCap.Round)

            // Arkada kalan taraf önce çizilir
            bone(Joint.HIP_C, Joint.HIP_R, far); bone(Joint.HIP_R, Joint.KN_R, far)
            bone(Joint.KN_R, Joint.AN_R, far); bone(Joint.AN_R, Joint.TOE_R, far)
            bone(Joint.NECK, Joint.SH_R, far); bone(Joint.SH_R, Joint.EL_R, far); bone(Joint.EL_R, Joint.WR_R, far)
            if (demo.dumbbells) drawDumbbell(p(j.getValue(Joint.WR_R)), far, w)

            bone(Joint.HIP_C, Joint.NECK, near)
            bone(Joint.HIP_C, Joint.HIP_L, near); bone(Joint.HIP_L, Joint.KN_L, near)
            bone(Joint.KN_L, Joint.AN_L, near); bone(Joint.AN_L, Joint.TOE_L, near)
            bone(Joint.NECK, Joint.SH_L, near); bone(Joint.SH_L, Joint.EL_L, near); bone(Joint.EL_L, Joint.WR_L, near)
            if (demo.dumbbells) drawDumbbell(p(j.getValue(Joint.WR_L)), near, w)

            drawCircle(near, radius = 9f * scale, center = p(j.getValue(Joint.HEAD)))
            for (k in listOf(Joint.KN_L, Joint.EL_L, Joint.HIP_C)) {
                drawCircle(Color(0xFF0E0E0E), radius = w * 0.4f, center = p(j.getValue(k)))
            }
        }
        if (showCue) Text(
            if (towardEnd) demo.toEndCue else demo.toStartCue,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.6f))
                .border(1.dp, FfColors.Border, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDumbbell(at: Offset, color: Color, w: Float) {
    drawLine(color, at.copy(x = at.x - w * 1.6f), at.copy(x = at.x + w * 1.6f), strokeWidth = w * 0.6f)
    drawCircle(color, radius = w * 0.9f, center = at.copy(x = at.x - w * 1.6f))
    drawCircle(color, radius = w * 0.9f, center = at.copy(x = at.x + w * 1.6f))
}
