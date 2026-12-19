package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.ranaaclskn.formfit.analysis.Vec
import com.ranaaclskn.formfit.demo.Joint
import com.ranaaclskn.formfit.model.exerciseById

/** Telefonun nasıl yerleştirileceğini gösteren çizim: tripod/destek, bel hizası, 2-3 metre mesafe. */
@Composable
fun PlacementIllustration(modifier: Modifier = Modifier) {
    Box(modifier) {
        PlacementDrawing()
        Text(
            "2–3 METRE · BEL HİZASI",
            style = MaterialTheme.typography.labelSmall,
            color = FfColors.Text,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp),
        )
    }
}

@Composable
private fun PlacementDrawing() {
    val person = exerciseById("squat")!!.demo.jointsAt(0f)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(FfColors.Card),
    ) {
        val floor = size.height - 40.dp.toPx()
        val ink = FfColors.Text
        val muted = ink.copy(alpha = 0.35f)
        drawLine(muted, Offset(16.dp.toPx(), floor), Offset(size.width - 16.dp.toPx(), floor), 2.dp.toPx())

        // Telefon tripod üzerinde, bel hizasında
        val phoneX = size.width * 0.18f
        val phoneTop = floor - 118.dp.toPx()
        val legW = 2.5.dp.toPx()
        drawLine(ink, Offset(phoneX, phoneTop + 38.dp.toPx()), Offset(phoneX - 16.dp.toPx(), floor), legW, StrokeCap.Round)
        drawLine(ink, Offset(phoneX, phoneTop + 38.dp.toPx()), Offset(phoneX + 16.dp.toPx(), floor), legW, StrokeCap.Round)
        drawLine(ink, Offset(phoneX, phoneTop + 38.dp.toPx()), Offset(phoneX, floor), legW, StrokeCap.Round)
        drawRoundRect(
            ink,
            topLeft = Offset(phoneX - 12.dp.toPx(), phoneTop),
            size = Size(24.dp.toPx(), 40.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx()),
        )
        drawCircle(FfColors.Card, 3.dp.toPx(), Offset(phoneX + 6.dp.toPx(), phoneTop + 7.dp.toPx()))

        // Kişi (yandan, ayakta)
        val px = size.width * 0.74f
        val scale = (floor - 20.dp.toPx()) / 160f
        fun p(j: Joint): Offset { val v: Vec = person.getValue(j); return Offset(px + v.x * scale, floor + v.y * scale) }
        val w = 5.dp.toPx()
        listOf(
            Joint.HIP_C to Joint.NECK, Joint.HIP_L to Joint.KN_L, Joint.KN_L to Joint.AN_L, Joint.AN_L to Joint.TOE_L,
            Joint.SH_L to Joint.EL_L, Joint.EL_L to Joint.WR_L,
        ).forEach { (a, b) -> drawLine(ink, p(a), p(b), w, StrokeCap.Round) }
        drawCircle(ink, 9f * scale, p(Joint.HEAD))

        // Görüş alanı ve mesafe oku
        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
        val lens = Offset(phoneX + 12.dp.toPx(), phoneTop + 20.dp.toPx())
        drawLine(muted, lens, Offset(px + 30.dp.toPx(), p(Joint.HEAD).y - 14.dp.toPx()), 1.5.dp.toPx(), pathEffect = dash)
        drawLine(muted, lens, Offset(px + 30.dp.toPx(), floor), 1.5.dp.toPx(), pathEffect = dash)
        val arrowY = floor + 14.dp.toPx()
        drawLine(ink, Offset(phoneX, arrowY), Offset(px, arrowY), 2.dp.toPx())
        drawLine(ink, Offset(phoneX, arrowY), Offset(phoneX + 8.dp.toPx(), arrowY - 6.dp.toPx()), 2.dp.toPx())
        drawLine(ink, Offset(px, arrowY), Offset(px - 8.dp.toPx(), arrowY - 6.dp.toPx()), 2.dp.toPx())
    }
}

/** Salonda ve evde telefonu yerleştirmek için pratik öneriler. */
val PLACEMENT_TIPS = listOf(
    "Telefonu bel hizasında, 2-3 metre uzağa koy; baştan ayağa tüm vücudun görünsün.",
    "Bir telefon tripodu ya da tutucu en iyisi. Yoksa telefonu su şişesine, bir kutuya ya da duvara yasla.",
    "Salonda dambıl rafı, sehpa ya da bir step tahtası iyi bir dayanak olur.",
    "Arka kamera daha geniş açı ve daha net görüntü verir; ekranı görmen gerekmiyorsa arka kamerayı kullan.",
    "Işık arkandan değil önünden gelsin; karanlık ortamda takip zayıflar.",
)

@Composable
fun PlacementGuide(modifier: Modifier = Modifier, compact: Boolean = false) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 12.dp)) {
        PlacementIllustration(Modifier.padding(horizontal = 20.dp))
        // Kısa ekranda en önemli 3 ipucu
        SectionCard("Telefonu nereye koymalıyım?", if (compact) PLACEMENT_TIPS.take(3) else PLACEMENT_TIPS, Bullet.TIP)
    }
}
