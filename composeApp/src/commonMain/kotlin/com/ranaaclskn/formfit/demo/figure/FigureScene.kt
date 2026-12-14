package com.ranaaclskn.formfit.demo.figure

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.max
import kotlin.math.min

/** Uygulamadaki egzersiz id'si → figür animasyonu. */
object FigureLibrary {
    private val all: Map<String, FigEx> by lazy {
        buildFigureExercises().onEach { ex ->
            ex.dual?.let { d -> d.hs = ex.hs; d.he = ex.he; d.ecc = ex.ecc; d.ms = ex.ms }
        }.associateBy { it.id }
    }
    fun get(id: String): FigEx? = all[id]
    val ids: Set<String> get() = all.keys
}

/** Bir döngünün süresi (ms). */
val FigEx.cycleMs: Float get() = ms ?: 3000f

/** Döngü konumu → (ilerleme 0..1, bitişe doğru mu). */
fun FigEx.progressAt(cycle: Float): Pair<Float, Boolean> = prog(this, cycle)

/** Kadraj, zemin ve hareket yolunu bir kez hesaplar (HTML'deki bounds()). */
internal fun prepare(ex: FigEx): FloatArray {
    ex.bd?.let { return it }
    val b = bounds0(ex)
    ex.j0 = joints(ex, 0f); ex.j1 = joints(ex, 1f)
    val q = EQ[ex.id]
    ex.floorY = q?.floor?.invoke(ex.j0!!, ex.j1!!) ?: (b[3] - 8)
    if (q != null) {
        val e = Eq(null, null)
        for (p in listOf(0f, .5f, 1f)) { val j = joints(ex, p); q.back?.invoke(e, j, ex); q.front?.invoke(e, j, ex) }
        for (v in e.m) { b[0] = min(b[0], v.x - 6); b[1] = min(b[1], v.y - 6); b[2] = max(b[2], v.x + 6) }
    }
    b[3] = max(b[3], ex.floorY + 8)
    ex.trackPts = (0..30).map { joints(ex, it / 30f).getValue(ex.track) }
    ex.bd = b
    return b
}

/** Figürün arkasındaki salon sahnesinin renkleri. */
data class GymStyle(
    val name: String,
    val wallTop: Color, val wallBottom: Color,
    /** Duvar çizgileri ve pencere dolgusu. */
    val wallLine: Color, val window: Color, val windowFrame: Color,
    /** Duvar alt bandı (lambri) ve üstündeki ince şerit. */
    val stripe: Color, val lowerWall: Color,
    val rack: Color, val weight: Color,
    val floorTop: Color, val floorBottom: Color, val floorLine: Color, val floorEdge: Color,
    val shadow: Float, val divider: Color,
    /** Sahne üstündeki "Önden / Yandan" yazıları. */
    val label: Color = Color(59 / 255f, 31 / 255f, 43 / 255f, .6f),
)

object GymStyles {
    /** İlk sürümdeki koyu salon. */
    val Dark = GymStyle(
        "Koyu salon",
        wallTop = hex(0x323236), wallBottom = hex(0x262629),
        wallLine = Color(1f, 1f, 1f, .035f), window = Color(1f, 1f, 1f, .035f), windowFrame = Color(1f, 1f, 1f, .05f),
        stripe = Color(1f, 138 / 255f, 61 / 255f, .10f), lowerWall = Color(0f, 0f, 0f, .18f),
        rack = Color(120 / 255f, 122 / 255f, 128 / 255f, .16f), weight = Color(20 / 255f, 20 / 255f, 22 / 255f, .45f),
        floorTop = hex(0x1d1d1f), floorBottom = hex(0x141415), floorLine = Color(1f, 1f, 1f, .04f), floorEdge = Color(1f, 1f, 1f, .07f),
        shadow = .65f, divider = Color(0f, 0f, 0f, .35f), label = Color(1f, 1f, 1f, .55f),
    )

    /** Açık gri, sade fotoğraf stüdyosu. */
    val Studio = GymStyle(
        "Aydınlık stüdyo",
        wallTop = hex(0xF4F2F0), wallBottom = hex(0xE9E5E1),
        wallLine = Color(0f, 0f, 0f, .03f), window = Color(1f, 1f, 1f, .7f), windowFrame = Color(0f, 0f, 0f, .06f),
        stripe = Color(232 / 255f, 120 / 255f, 58 / 255f, .25f), lowerWall = Color(0f, 0f, 0f, .03f),
        rack = Color(0f, 0f, 0f, .12f), weight = Color(40 / 255f, 40 / 255f, 44 / 255f, .30f),
        floorTop = hex(0xDCD6D0), floorBottom = hex(0xCFC8C1), floorLine = Color(0f, 0f, 0f, .05f), floorEdge = Color(0f, 0f, 0f, .08f),
        shadow = .28f, divider = Color(0f, 0f, 0f, .10f),
    )

    /** Uygulamanın şeftali rengiyle sıcak salon. */
    val Peach = GymStyle(
        "Şeftali salon",
        wallTop = hex(0xFDEDE2), wallBottom = hex(0xF8DFCF),
        wallLine = Color(232 / 255f, 120 / 255f, 58 / 255f, .06f), window = Color(1f, 1f, 1f, .65f), windowFrame = Color(232 / 255f, 120 / 255f, 58 / 255f, .15f),
        stripe = Color(232 / 255f, 120 / 255f, 58 / 255f, .35f), lowerWall = Color(232 / 255f, 120 / 255f, 58 / 255f, .05f),
        rack = Color(59 / 255f, 31 / 255f, 43 / 255f, .14f), weight = Color(59 / 255f, 31 / 255f, 43 / 255f, .30f),
        floorTop = hex(0xEBCDB8), floorBottom = hex(0xE0BCA3), floorLine = Color(59 / 255f, 31 / 255f, 43 / 255f, .06f), floorEdge = Color(59 / 255f, 31 / 255f, 43 / 255f, .10f),
        shadow = .25f, divider = Color(59 / 255f, 31 / 255f, 43 / 255f, .12f),
    )

    /** Gün ışığı alan salon: beyaz duvar, mavi gökyüzü pencereleri, açık ahşap zemin. */
    val Daylight = GymStyle(
        "Gün ışığı salon",
        wallTop = hex(0xFAFAF8), wallBottom = hex(0xEEEEEA),
        wallLine = Color(0f, 0f, 0f, .025f), window = hex(0xCFE6F6), windowFrame = hex(0xB9C4CC),
        stripe = Color(232 / 255f, 120 / 255f, 58 / 255f, .30f), lowerWall = Color(0f, 0f, 0f, .03f),
        rack = Color(0f, 0f, 0f, .14f), weight = Color(40 / 255f, 40 / 255f, 44 / 255f, .35f),
        floorTop = hex(0xE6CCA6), floorBottom = hex(0xD5B58A), floorLine = Color(120 / 255f, 80 / 255f, 40 / 255f, .10f), floorEdge = Color(120 / 255f, 80 / 255f, 40 / 255f, .15f),
        shadow = .30f, divider = Color(0f, 0f, 0f, .10f),
    )

    /** Orta açıklıkta, gri tonlu modern salon. */
    val SoftGray = GymStyle(
        "Yumuşak gri salon",
        wallTop = hex(0xD9DBDE), wallBottom = hex(0xC9CCD0),
        wallLine = Color(1f, 1f, 1f, .25f), window = Color(1f, 1f, 1f, .45f), windowFrame = Color(1f, 1f, 1f, .6f),
        stripe = Color(232 / 255f, 120 / 255f, 58 / 255f, .45f), lowerWall = Color(0f, 0f, 0f, .05f),
        rack = Color(0f, 0f, 0f, .18f), weight = Color(30 / 255f, 30 / 255f, 34 / 255f, .45f),
        floorTop = hex(0xA9ADB3), floorBottom = hex(0x9A9EA5), floorLine = Color(1f, 1f, 1f, .10f), floorEdge = Color(1f, 1f, 1f, .25f),
        shadow = .35f, divider = Color(0f, 0f, 0f, .15f),
    )

    val all = listOf(Dark, Studio, Peach, Daylight, SoftGray)
}

/** Kartlarda kullanılan salon sahnesi. */
var gymStyle: GymStyle = GymStyles.Daylight

/** Sade spor salonu arka planı. */
private fun DrawScope.gymBg(w: Float, h: Float, fy: Float, u: Float) {
    val g = gymStyle
    drawRect(Brush.verticalGradient(listOf(g.wallTop, g.wallBottom), 0f, fy), Offset.Zero, Size(w, fy))
    var x = 40 * u
    while (x < w) { drawLine(g.wallLine, Offset(x, 0f), Offset(x, fy), u); x += 70 * u }
    val wy = fy * .18f; val wh = fy * .32f
    for (i in 0 until 3) {
        val px = w * .08f + i * w * .12f
        drawRect(g.window, Offset(px, wy), Size(w * .1f, wh))
        drawRect(g.windowFrame, Offset(px, wy), Size(w * .1f, wh), style = Stroke(u))
    }
    drawRect(g.stripe, Offset(0f, fy * .62f), Size(w, 3 * u))
    drawRect(g.lowerWall, Offset(0f, fy * .62f + 3 * u), Size(w, fy * .38f - 3 * u))
    // dambıl rafı (sağ köşe)
    val rx = w * .80f; val rw = w * .17f; val ry = fy - 46 * u; val rack = g.rack
    drawRect(rack, Offset(rx, ry), Size(rw, 3 * u)); drawRect(rack, Offset(rx, ry + 20 * u), Size(rw, 3 * u))
    drawRect(rack, Offset(rx + 3 * u, ry), Size(3 * u, 46 * u)); drawRect(rack, Offset(rx + rw - 6 * u, ry), Size(3 * u, 46 * u))
    val db = g.weight
    for (yy in listOf(ry - 5 * u, ry + 15 * u)) {
        var xx = rx + 10 * u
        while (xx < rx + rw - 10 * u) {
            drawRoundRect(db, Offset(xx, yy), Size(4 * u, 8 * u), CornerRadius(u))
            drawRoundRect(db, Offset(xx + 6 * u, yy), Size(4 * u, 8 * u), CornerRadius(u))
            drawRect(db, Offset(xx + 3 * u, yy + 3 * u), Size(4 * u, 2 * u))
            xx += 12 * u
        }
    }
    // plaka ağacı (sol köşe)
    val px = w * .06f
    drawRect(rack, Offset(px, fy - 40 * u), Size(3 * u, 40 * u))
    for ((yy, r) in listOf(fy - 32 * u to 9 * u, fy - 14 * u to 11 * u)) drawCircle(db, r, Offset(px + 1.5f * u, yy))
    // zemin
    drawRect(Brush.verticalGradient(listOf(g.floorTop, g.floorBottom), fy, h), Offset(0f, fy), Size(w, h - fy))
    val tile = g.floorLine
    for (i in -12..12) drawLine(tile, Offset(w / 2 + i * 40 * u, fy), Offset(w / 2 + i * 90 * u, h), u)
    for (t in listOf(.35f, .75f)) { val y = fy + (h - fy) * t; drawLine(tile, Offset(0f, y), Offset(w, y), u) }
}

/**
 * Tek görünümü [w]x[h] alanına çizer. [u] = 1 CSS pikselinin karşılığı (dp→px), [top] üstte bırakılan boşluk.
 */
internal fun DrawScope.drawFigureView(ex: FigEx, p: Float, w: Float, h: Float, u: Float, top: Float, pad: Float, compact: Boolean = false) {
    val bd = prepare(ex)
    val k = min((w - 2 * pad) / (bd[2] - bd[0]), (h - pad - top) / (bd[3] - bd[1]))
    val ox = (w - (bd[2] - bd[0]) * k) / 2 - bd[0] * k; val oy = h - pad - bd[3] * k
    val tx = Tx(k, ox, oy)
    val fy = ex.floorY * k + oy
    gymBg(w, h, fy, u)
    val q = EQ[ex.id]; val e = Eq(this, tx)
    val j = joints(ex, p)
    // gölge
    val xs = j.filterKeys { !it.startsWith("_") }.values.filter { it.y > ex.floorY - 8 }.map { it.x }
    if (xs.isNotEmpty()) {
        val a = xs.min(); val b = xs.max(); val cx = (a + b) / 2 * k + ox; val rx = ((b - a) / 2 + 18) * k; val ry = 5 * k
        drawOval(Brush.radialGradient(listOf(Color(0f, 0f, 0f, gymStyle.shadow), Color.Transparent), Offset(cx, fy), rx), Offset(cx - rx, fy - ry), Size(2 * rx, 2 * ry))
    }
    drawLine(gymStyle.floorEdge, Offset(0f, fy), Offset(w, fy), u)
    q?.back?.invoke(e, j, ex)
    // hareket yolu (küçük önizlemede çizilmez)
    if (!compact) drawTrack(ex, tx, u)
    // figür
    val curl = ex.curl * (if (ex.curlFix) 1f else p) + ex.curl0 * (1 - p)
    val noDb = ex.pin?.pts?.keys ?: emptySet()
    val ha = min(.78f, (.25f + .6f * p) * .95f)
    FigurePainter(this, tx, ex.hi, ha, ex.backView, curl, noDb).human(j, ex.view, ex.db)
    if (!compact) {
        val cp = tx.s(j.getValue(ex.track))
        drawCircle(HI_COLOR, 4.5f * u, cp); drawCircle(hex(0x0E0E0E), 4.5f * u, cp, style = Stroke(1.5f * u))
    }
    q?.front?.invoke(e, j, ex)
}

private fun DrawScope.drawTrack(ex: FigEx, tx: Tx, u: Float) {
    val tr = ex.trackPts!!.map(tx::s)
    val path = Path().apply { moveTo(tr[0].x, tr[0].y); for (t in tr.drop(1)) lineTo(t.x, t.y) }
    drawPath(path, HI_COLOR.copy(alpha = .55f), style = Stroke(2 * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4 * u, 6 * u))))
    for (t in listOf(tr.first(), tr.last())) drawCircle(HI_COLOR.copy(alpha = .5f), 3 * u, t)
}

/** Kartın tamamını çizer; iki görünümlü hareketlerde alan ikiye bölünür. */
internal fun DrawScope.drawFigureCard(ex: FigEx, p: Float, u: Float, top: Float, pad: Float, compact: Boolean = false) {
    val w = size.width; val h = size.height
    val d = ex.dual
    // Küçük önizlemede iki görünümlü hareketlerin yalnızca ilk görünümü gösterilir
    if (d == null || compact) { clipRect { drawFigureView(ex, p, w, h, u, top, pad, compact) }; return }
    val half = (w / 2).toInt().toFloat()
    clipRect(0f, 0f, half, h) { drawFigureView(ex, p, half, h, u, top, pad, compact) }
    translate(half, 0f) {
        clipRect(0f, 0f, w - half, h) {
            if (d.mirror) scale(-1f, 1f, pivot = Offset((w - half) / 2, h / 2)) { drawFigureView(d, p, w - half, h, u, top, pad, compact) }
            else drawFigureView(d, p, w - half, h, u, top, pad, compact)
        }
    }
    drawRect(gymStyle.divider, Offset(half - .5f, 0f), Size(1f, h))
}

