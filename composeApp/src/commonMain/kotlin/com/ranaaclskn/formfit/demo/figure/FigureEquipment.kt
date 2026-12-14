package com.ranaaclskn.formfit.demo.figure

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val MET = hex(0x7c7f86)
private val MET2 = hex(0x5d6067)
private val PAD = hex(0x3a4150)
private val PADT = hex(0x4b5366)
private val PLATE = hex(0x1b1b1d)
private val RIM = hex(0x5a5c62)
private val CAB = hex(0xb9bcc2)
private val DARK = hex(0x2a2a2e)
private val DISC = hex(0x151517)
private val DBW = hex(0x3b3c41)

/**
 * Ekipman çizici. [ds] null ise sadece ölçüm yapar (kadraj için kapladığı alan [m]'e eklenir).
 */
internal class Eq(val ds: DrawScope?, val tx: Tx?) {
    val m = ArrayList<V>()
    private val k get() = tx!!.k
    private fun s(v: V) = tx!!.s(v)
    private fun meas(pts: List<V>, r: Float = 0f) { for (q in pts) { m.add(V(q.x - r, q.y - r)); m.add(V(q.x + r, q.y + r)) } }

    fun tube(a: V, b: V, w: Float, col: Color, round: Boolean = true) {
        val d = ds ?: return meas(listOf(a, b), w / 2)
        d.drawLine(col, s(a), s(b), strokeWidth = w * k, cap = if (round) StrokeCap.Round else StrokeCap.Butt)
    }
    fun metal(a: V, b: V, w: Float) {
        tube(a, b, w, MET2)
        if (ds != null) { val n = perp(nrm(b - a)); tube(a + n * (-w * .22f), b + n * (-w * .22f), w * .3f, Color(1f, 1f, 1f, .16f)) }
    }
    fun pad(a: V, b: V, th: Float) {
        tube(a, b, th, PAD); if (ds == null) return
        val d = nrm(b - a); var n = perp(d); if (n.y > 0) n = n * -1f
        tube(a + n * (th * .2f) + d * (th * .3f), b + n * (th * .2f) + d * (-th * .3f), th * .35f, PADT)
    }
    fun disc(c: V, r: Float, col: Color, al: Float = 1f, rim: Color = RIM) {
        val d = ds ?: return meas(listOf(c), r)
        val cc = s(c)
        d.drawCircle(col, r * k, cc, alpha = al)
        d.drawCircle(rim, r * .88f * k, cc, alpha = al, style = Stroke(max(1f, r * .12f * k)))
    }
    fun cable(a: V, b: V) = tube(a, b, .9f, CAB)
    fun box(x0: Float, y0: Float, x1: Float, y1: Float, col: Color) {
        val d = ds ?: return meas(listOf(V(x0, y0), V(x1, y1)))
        val a = s(V(x0, y0)); val b = s(V(x1, y1))
        d.drawRoundRect(col, a, Size(b.x - a.x, b.y - a.y), CornerRadius(1.5f * k))
    }
    /** Ayaklı bank: üst yüzey x0..x1, y = top, zemin fl. */
    fun bench(x0: Float, x1: Float, top: Float, fl: Float, th: Float = 6f) {
        for (x in listOf(x0 + 7, x1 - 7)) { metal(V(x, top + th / 2), V(x, fl - 1), 3f); metal(V(x - 6, fl - 1), V(x + 6, fl - 1), 2.4f) }
        pad(V(x0 + th / 2, top + th / 2), V(x1 - th / 2, top + th / 2), th)
    }
    /** Ağırlık kolonu (kablo makinesi gövdesi). */
    fun stack(x: Float, top: Float, fl: Float, w: Float = 16f) {
        metal(V(x - w / 2, top), V(x - w / 2, fl), 3.2f); metal(V(x + w / 2, top), V(x + w / 2, fl), 3.2f)
        metal(V(x - w / 2 - 2, top), V(x + w / 2 + 2, top), 3.2f); metal(V(x - w / 2 - 6, fl - 1), V(x + w / 2 + 6, fl - 1), 2.6f)
        for (i in 0 until 7) { val y = fl - 5 - i * 4.2f; box(x - w / 2 + 2.6f, y - 3.4f, x + w / 2 - 2.6f, y, if (i % 2 == 1) DARK else hex(0x323237)) }
    }
    fun pulley(c: V) = disc(c, 3.2f, DARK, 1f, MET)
    fun vDumbbell(c: V, len: Float = 13f) {
        val a = c + V(0f, -len / 2); val b = c + V(0f, len / 2); tube(a, b, 1.8f, MET)
        for (q in listOf(a, b)) tube(q + V(-4.2f, 0f), q + V(4.2f, 0f), 3.6f, DBW, false)
    }
}

private fun Joints.g(k: String) = getValue(k)
private fun up(j: Joints) = nrm(j.g("NECK") - j.g("HIP_C"))

private fun mat(e: Eq, ex: FigEx) {
    val xs = ArrayList<Float>()
    for (i in 0..8) for ((key, v) in joints(ex, i / 8f)) if (!key.startsWith("_") && v.y > ex.floorY - 12) xs.add(v.x)
    if (xs.isEmpty()) return
    val x0 = xs.min() - 10; val x1 = xs.max() + 10; val fl = ex.floorY
    e.box(x0, fl - 2.2f, x1, fl + .6f, hex(0x2f4a4a))
    if (e.ds != null) e.box(x0 + 1, fl - 2.2f, x1 - 1, fl - 1.4f, Color(1f, 1f, 1f, .08f))
}
private fun lePad(j: Joints): V { val sd = nrm(j.g("AN_L") - j.g("KN_L")); val n = sideN(sd, j.g("TOE_L") - j.g("AN_L")); return j.g("AN_L") + sd * -5f + n * 10f }
private fun lcPad(j: Joints): V { val sd = nrm(j.g("AN_L") - j.g("KN_L")); return j.g("AN_L") + sd * -4f + perp(sd) * 10f }
private fun hammerDB(e: Eq, j: Joints) {
    val u = up(j); val w = j.g("WR_L") + u * -6f; val fd = nrm(j.g("WR_L") - j.g("EL_L")); val c = w + fd * 3.2f; val d = perp(fd)
    e.tube(c + d * -5f, c + d * 5f, 1.8f, MET)
    for (z in listOf(-1f, 1f)) { val q = c + d * (z * 7); e.tube(q + d * -2.4f, q + d * 2.4f, 5.4f, DBW, false) }
}

/** Bir hareketin ekipmanı: arka katman (figürün arkasında), ön katman ve zemin hesabı. */
internal class EqDef(
    val floor: ((Joints, Joints) -> Float)? = null,
    val back: ((Eq, Joints, FigEx) -> Unit)? = null,
    val front: ((Eq, Joints, FigEx) -> Unit)? = null,
)

private val matDef = EqDef(back = { e, _, ex -> mat(e, ex) })

internal val EQ: Map<String, EqDef> = mapOf(
    "hammer-curl" to EqDef(front = { e, j, _ -> hammerDB(e, j) }),
    "goblet-squat" to EqDef(front = { e, j, _ ->
        val u = up(j); val w = j.g("WR_L"); e.tube(w + u * 7f, w + u * -5f, 1.8f, MET)
        for (q in listOf(w + u * 8f, w + u * -6f)) e.tube(q + fwdOf(u) * -4.5f, q + fwdOf(u) * 4.5f, 3.8f, DBW, false)
    }),
    "goblet-squat-front" to EqDef(front = { e, j, _ -> e.vDumbbell((j.g("WR_L") + j.g("WR_R")) * .5f + V(0f, -3f), 14f) }),
    "barbell-deadlift-front" to EqDef(front = { e, j, _ ->
        val y = j.g("WR_L").y + 6; val cx = (j.g("WR_L").x + j.g("WR_R").x) / 2
        e.tube(V(cx - 46, y), V(cx + 46, y), 2f, MET)
        for (z in listOf(-1f, 1f)) { e.tube(V(cx + z * 36, y - 19), V(cx + z * 36, y + 19), 5f, DISC, false); e.tube(V(cx + z * 41, y - 19), V(cx + z * 41, y + 19), 4f, hex(0x1d1d20), false) }
    }),
    "sumo-squat" to EqDef(front = { e, j, _ -> e.vDumbbell((j.g("WR_L") + j.g("WR_R")) * .5f + V(0f, 6f), 14f) }),
    "hip-thrust" to EqDef(
        back = { e, j, ex ->
            val jj = ex.j0!!; val fl = ex.floorY; val u0 = nrm(jj.g("HIP_C") - jj.g("NECK")); val c = jj.g("NECK") + u0 * 11f; val top = c.y + 6.5f
            e.bench(c.x - 42, c.x + 3, top, fl, 7f); j["_BAR"]?.let { e.disc(it + V(-1.5f, 0f), 15f, DISC, .95f) }
        },
        front = { e, j, _ -> j["_BAR"]?.let { e.disc(it, 15f, PLATE, .45f); e.disc(it, 3.6f, PAD, 1f, PADT) } },
    ),
    "dumbbell-row" to EqDef(back = { e, _, ex -> val b = ex.bench!!; e.bench(b.x0, b.x1, b.top, ex.floorY, 6f) }),
    "pushup" to matDef, "glute-bridge" to matDef, "sit-up" to matDef, "leg-raise" to matDef,
    "leg-press" to EqDef(floor = { jj, _ -> jj.g("HIP_C").y + 30 }, back = { e, j, ex ->
        val jj = ex.j0!!; val u = up(j); val bk = fwdOf(u) * -1f; val fl = ex.floorY
        val h0 = j.g("HIP_C") + bk * 8f
        e.metal(h0 + V(-4f, 4f), V(h0.x - 14, fl - 1), 3.4f); e.metal(h0 + V(18f, 6f), V(h0.x + 22, fl - 1), 3.4f); e.metal(V(h0.x - 24, fl - 1), V(h0.x + 32, fl - 1), 2.6f)
        e.pad(h0 + u * 4f, j.g("NECK") + bk * 8f + u * 10f, 8f); e.pad(h0 + u * -1f, h0 + V(22f, 3f), 8f)
        val dir = nrm(jj.g("AN_L") - jj.g("HIP_C")); val sdF = nrm(jj.g("TOE_L") - jj.g("AN_L")); val pF = jj.g("AN_L") + sdF * 4f + dir * 3.5f
        fun rl(t: Float) = pF + dir * 8f + sdF * -13f + dir * t
        val r0 = rl(-62f); val r1 = rl(16f)
        e.metal(r0, r1, 4f); e.metal(r0 + sdF * -1f, V(r0.x, fl - 1), 3.4f); e.metal(r1, V(r1.x, fl - 1), 3.6f); e.metal(V(h0.x - 24, fl - 1), V(r1.x + 8, fl - 1), 3f)
        val a = j.g("AN_L"); val sd = nrm(j.g("TOE_L") - a); val pc = a + sd * 4f + dir * 3.5f
        e.tube(pc + dir * 7f + sd * -14f, pc + dir * 7f + sd * 14f, 9f, hex(0x2c2e33))
        e.disc(pc + dir * 10f + sd * -3f, 9f, PLATE)
        e.tube(pc + sd * -17f, pc + sd * 19f, 5f, hex(0x4a4d55)); e.tube(pc + sd * -16f + dir * -1.3f, pc + sd * 18f + dir * -1.3f, 1.4f, Color(1f, 1f, 1f, .22f))
    }),
    "leg-extension" to EqDef(floor = { jj, _ -> jj.g("TOE_L").y + 10 }, back = { e, j, ex ->
        val fl = ex.floorY; val u = up(j); val bk = fwdOf(u) * -1f
        e.metal(V(6f, 8f), V(6f, fl - 1), 4f); e.metal(V(-18f, fl - 1), V(28f, fl - 1), 2.6f); e.metal(V(-12f, 8f), V(-12f, fl - 1), 3f)
        e.pad(V(-14f, 10f), V(36f, 10f), 7f); val b0 = j.g("HIP_C") + bk * 8f + u * 2f; e.pad(b0, b0 + u * 46f, 8f)
        e.metal(V(4f, 12f), V(4f, 16f), 3f); e.metal(V(4f, 16f), V(8f, 10f), 2.4f)
        e.metal(j.g("KN_L"), lePad(j), 3.2f); e.disc(j.g("KN_L"), 3.6f, DARK, 1f, MET)
    }, front = { e, j, _ -> e.disc(lePad(j), 6.2f, PAD, 1f, PADT) }),
    "leg-curl" to EqDef(floor = { jj, _ -> jj.g("NECK").y + 46 }, back = { e, j, ex ->
        val fl = ex.floorY; val top = j.g("NECK").y + 8
        e.bench(j.g("KN_L").x - 2, j.g("NECK").x + 10, top, fl, 7f)
        e.metal(j.g("KN_L"), lcPad(j), 3.2f); e.disc(j.g("KN_L"), 3.6f, DARK, 1f, MET)
        e.metal(V(j.g("NECK").x + 4, top + 6), V(j.g("NECK").x + 12, top + 12), 2.4f)
    }, front = { e, j, _ -> e.disc(lcPad(j), 6.2f, PAD, 1f, PADT) }),
    "lat-pulldown" to EqDef(back = { e, j, ex ->
        val jj = ex.j0!!; val fl = ex.floorY; val cx = jj.g("WR_L").x; val top = jj.g("WR_L").y - 16; val post = jj.g("KN_L").x + 13; val stk = post + 20
        e.stack(stk, top + 10, fl, 14f); e.metal(V(post, fl - 1), V(post, top), 4f); e.metal(V(post - 14, fl - 1), V(stk + 12, fl - 1), 2.8f)
        e.metal(V(post, top), V(cx - 4, top), 3.4f); e.metal(V(post, top), V(stk, top + 10), 2.6f); e.pulley(V(cx, top + 2.5f)); e.cable(V(cx, top + 2.5f), j.g("WR_L"))
        e.metal(V(post, 16f), V(4f, 16f), 3f); e.metal(V(4f, 16f), V(4f, 10f), 3f); e.pad(V(-14f, 10f), V(26f, 10f), 7f)
        e.metal(V(post, -9f), V(jj.g("KN_L").x + 3, -9f), 2.6f); e.pad(V(jj.g("KN_L").x - 6, -8.6f), V(jj.g("KN_L").x + 4, -8.6f), 6.5f)
    }, front = { e, j, _ -> e.disc(j.g("WR_L") + up(j) * -6f, 2.6f, hex(0x2a2b30), 1f, MET) }),
    "lat-pulldown-back" to EqDef(floor = { jj, _ -> jj.g("HIP_C").y + 52 }, back = { e, j, ex ->
        val jj = ex.j0!!; val fl = ex.floorY; val top = jj.g("WR_L").y - 16; val cx = jj.g("HIP_C").x
        for (x in listOf(cx - 34, cx + 34)) e.metal(V(x, fl - 1), V(x, top), 3.6f)
        e.metal(V(cx - 38, top), V(cx + 38, top), 3.4f); e.metal(V(cx - 40, fl - 1), V(cx + 40, fl - 1), 2.6f)
        e.stack(cx, top + 16, fl, 16f); e.pulley(V(cx, top + 3))
        val bc = (j.g("WR_L") + j.g("WR_R")) * .5f + up(j) * -6.5f; e.cable(V(cx, top + 3), bc)
        val w = abs(j.g("WR_L").x - j.g("WR_R").x) / 2 + 10; e.metal(V(bc.x - w, bc.y), V(bc.x + w, bc.y), 2.6f)
    }, front = { e, _, ex -> e.pad(V(-22f, 14f), V(22f, 14f), 8f); e.metal(V(0f, 18f), V(0f, ex.floorY - 1), 3.6f); e.metal(V(-14f, ex.floorY - 1), V(14f, ex.floorY - 1), 2.6f) }),
    "seated-cable-row" to EqDef(floor = { jj, _ -> jj.g("HIP_C").y + 22 }, back = { e, j, ex ->
        val jj = ex.j0!!; val fl = ex.floorY; val fx = jj.g("TOE_L").x + 3; val pul = V(fx + 5, -21f); val col = fx + 22
        e.metal(V(-30f, fl - 1.5f), V(col + 12, fl - 1.5f), 3.4f)
        e.stack(col, pul.y - 40, fl); e.metal(V(col - 8, pul.y - 40), V(pul.x, pul.y - 40), 3f); e.metal(V(pul.x, pul.y - 40), V(pul.x, fl - 1), 3f)
        val hd = j.g("WR_L") + up(j) * -6f; e.pulley(pul); e.cable(pul, hd)
        e.metal(V(-4f, 15f), V(-4f, fl - 1.5f), 3.4f); e.metal(V(-24f, fl - 1.5f), V(-24f, 15f), 2.6f); e.pad(V(-30f, 12f), V(jj.g("KN_L").x - 8, 12f), 7f)
        e.metal(V(fx - 1, fl - 1.5f), V(fx + 1, jj.g("TOE_L").y - 12), 3.2f); e.tube(V(fx - 1.5f, jj.g("AN_L").y + 6), V(fx + 1.5f, jj.g("TOE_L").y - 12), 4.4f, hex(0x4a4d55))
    }, front = { e, j, _ -> val hd = j.g("WR_L") + up(j) * -6f; e.tube(hd + V(0f, -3f), hd + V(0f, 3f), 2.6f, MET) }),
    "bench-press" to EqDef(back = { e, j, ex ->
        val jj = ex.j0!!; val fl = ex.floorY; val top = 8f
        e.bench(j.g("NECK").x - 16, j.g("HIP_C").x + 10, top, fl, 7f)
        val rx = j.g("NECK").x - 4; val hy = jj.g("WR_L").y + 4
        e.metal(V(rx, hy - 6), V(rx, fl - 1), 3.4f); e.metal(V(rx, hy), V(rx + 4, hy), 2.4f); e.metal(V(rx - 8, fl - 1), V(rx + 8, fl - 1), 2.6f)
        e.disc(j.g("WR_L"), 15f, DISC, .95f)
    }, front = { e, j, _ -> e.disc(j.g("WR_L"), 2.2f, MET, 1f, MET) }),
    "barbell-deadlift" to EqDef(
        back = { e, j, _ -> e.disc(j.g("WR_L") + up(j) * -6f + V(-2f, 0f), 19f, DISC, .95f) },
        front = { e, j, _ -> val b = j.g("WR_L") + up(j) * -6f; e.disc(b, 19f, PLATE, .5f); e.disc(b, 2.4f, MET, 1f, MET) },
    ),
    "triceps-pushdown" to EqDef(back = { e, j, ex ->
        val jj = ex.j0!!; val fl = ex.floorY; val col = max(jj.g("WR_L").x, ex.j1!!.g("WR_L").x) + 22; val top = jj.g("HEAD").y - 16
        e.stack(col, top, fl); e.pulley(V(col - 8, top + 3)); e.cable(V(col - 8, top + 3), j.g("WR_L"))
    }, front = { e, j, _ -> e.tube(j.g("WR_L") + V(-4f, 0f), j.g("WR_L") + V(4f, 0f), 2.6f, MET) }),
    "pull-up-side" to EqDef(floor = { a, b -> maxOf(a.g("TOE_L").y, b.g("TOE_L").y, a.g("AN_L").y) + 24 }, back = { e, j, ex ->
        val fl = ex.floorY; val w = j.g("WR_L"); val px = w.x + 30
        e.metal(V(px, fl - 1), V(px, w.y - 8), 4.2f); e.metal(V(px, w.y - 8), V(w.x - 4, w.y - 8), 3.4f); e.metal(V(w.x, w.y - 8), w, 2.6f); e.metal(V(px - 10, fl - 1), V(px + 14, fl - 1), 2.8f)
    }, front = { e, j, _ -> e.disc(j.g("WR_L") + up(j) * -6f, 2.4f, MET, 1f, MET) }),
    "pull-up" to EqDef(floor = { a, b -> max(a.g("TOE_L").y, b.g("TOE_L").y) + 22 }, back = { e, j, ex ->
        val fl = ex.floorY; val x0 = min(j.g("WR_R").x, j.g("WR_L").x) - 22; val x1 = max(j.g("WR_R").x, j.g("WR_L").x) + 22; val y = j.g("WR_L").y
        e.metal(V(x0, y), V(x0, fl - 1), 4f); e.metal(V(x1, y), V(x1, fl - 1), 4f); e.metal(V(x0 - 8, fl - 1), V(x0 + 8, fl - 1), 2.6f); e.metal(V(x1 - 8, fl - 1), V(x1 + 8, fl - 1), 2.6f)
        e.metal(V(x0 - 2, y), V(x1 + 2, y), 3.2f)
    }),
    "dips" to EqDef(floor = { a, b -> max(a.g("TOE_L").y, b.g("TOE_L").y) + 18 }, back = { e, j, ex ->
        val fl = ex.floorY; val w = j.g("WR_L"); val x0 = w.x - 30; val x1 = w.x + 24
        e.metal(V(x0 + 4, w.y), V(x0 + 4, fl - 1), 3.6f); e.metal(V(x1 - 4, w.y), V(x1 - 4, fl - 1), 3.6f); e.metal(V(x0 - 4, fl - 1), V(x1 + 4, fl - 1), 2.6f); e.metal(V(x0, w.y + 1.5f), V(x1, w.y + 1.5f), 3.2f)
    }),
    "bulgarian-split-squat" to EqDef(back = { e, _, ex ->
        val jj = ex.j0!!; val top = max(jj.g("AN_R").y, jj.g("TOE_R").y) + 3; e.bench(jj.g("AN_R").x - 34, jj.g("AN_R").x + 5, top, ex.floorY, 7f)
    }),
    "overhead-triceps" to EqDef(front = { e, j, _ -> e.vDumbbell(j.g("WR_L") + up(j) * -6f + V(0f, 7f), 13f) }),
    "overhead-triceps-back" to EqDef(front = { e, j, _ -> e.vDumbbell((j.g("WR_L") + j.g("WR_R")) * .5f + up(j) * -6.5f + V(0f, 7f), 13f) }),
    "upright-row" to EqDef(front = { e, j, _ ->
        val o = V(0f, 6.5f); val a = j.g("WR_L") + o; val b = j.g("WR_R") + o; val d = nrm(b - a); val aa = a + d * -16f; val bb = b + d * 16f
        e.metal(aa, bb, 2.4f)
        for ((q, z) in listOf(aa to 1f, bb to -1f)) { val c = q + d * (z * 4); e.tube(c + V(0f, -11f), c + V(0f, 11f), 4.5f, DISC, false) }
    }),
    "upright-row-side" to EqDef(front = { e, j, _ -> val b = j.g("WR_L") + up(j) * -6f; e.disc(b, 11f, DISC, .95f); e.disc(b, 2.6f, PAD, 1f, PADT) }),
    "arnold-press" to EqDef(front = { e, j, ex -> arnoldDB(e, j, ex) }),
    "chest-press-machine" to EqDef(back = { e, j, ex ->
        val fl = ex.floorY; val u = up(j); val bk = fwdOf(u) * -1f
        e.box(-62f, -30f, -36f, fl - 1, hex(0x2c2d32)); e.metal(V(-49f, -30f), V(-49f, fl - 1), 1.2f)
        e.metal(V(2f, 9f), V(2f, fl - 1), 3.6f); e.metal(V(-24f, fl - 1), V(34f, fl - 1), 2.6f); e.pad(V(-12f, 10f), V(24f, 10f), 7f)
        val b0 = j.g("HIP_C") + bk * 9f; e.pad(b0, b0 + u * 48f, 8f); val hr = b0 + u * 58f; e.pad(hr, hr + u * 8f, 7f)
        e.metal(b0 + u * 10f, V(-10f, fl - 1), 3.2f); val pv = V(30f, fl - 14); e.metal(V(30f, fl - 1), pv, 3.6f); e.disc(pv, 3.6f, DARK, 1f, MET); e.metal(pv, j.g("WR_L") + V(0f, 9f), 3.6f)
    }, front = { e, j, _ -> e.tube(j.g("WR_L") + V(0f, -5f), j.g("WR_L") + V(0f, 9f), 3.2f, MET) }),
)

/** Arnold press: dambıl dönüşü uçtan görünüm + turuncu dönüş okları. */
private fun arnoldDB(e: Eq, j: Joints, ex: FigEx) {
    val bk = ex.arnold!!.bk
    val la = hypot(j.g("EL_L").x - j.g("SH_L").x, j.g("EL_L").y - j.g("SH_L").y)
    val q = ((la - 27 * bk) / (27 * (1 - bk))).coerceIn(0f, 1f)
    val th = PI.toFloat() * q; val cs = abs(cos(th)); val sn = abs(sin(th)); val u = up(j)
    for ((w0, sg) in listOf(j.g("WR_L") to 1f, j.g("WR_R") to -1f)) {
        val c = w0 + u * -6.5f + V(0f, -1.5f); val l = 7.5f * cs
        e.tube(V(c.x - l, c.y), V(c.x + l, c.y), 1.8f, MET)
        for (z in listOf(-1f, 1f)) {
            val pc = V(c.x + z * (l + .01f), c.y)
            val ds = e.ds
            if (ds == null) { e.m.add(pc - V(5.5f, 5.5f)); e.m.add(pc + V(5.5f, 5.5f)); continue }
            val k = e.tx!!.k; val p = e.tx.s(pc); val rx = max(1.9f, 5.2f * sn) * k; val ry = 5.2f * k
            ds.drawOval(DBW, Offset(p.x - rx, p.y - ry), Size(2 * rx, 2 * ry))
            ds.drawOval(RIM, Offset(p.x - rx, p.y - ry), Size(2 * rx, 2 * ry), style = Stroke(max(1f, .6f * k)))
        }
        val ds = e.ds ?: continue
        if (q > .04f && q < .96f) {
            val k = e.tx!!.k; val p = e.tx.s(c); val r = 10 * k; val cy = p.y + 2 * k
            val col = Color(1f, 140 / 255f, 50 / 255f, .95f)
            // Alt yarım elips yayı (0.2 rad .. π-0.2 rad)
            val start = if (sg > 0) 11.46f else 180f - 11.46f
            val sweep = if (sg > 0) 157.08f else -157.08f
            ds.drawArc(col, start, sweep, false, Offset(p.x - r, cy - r * .45f), Size(2 * r, 2 * r * .45f), style = Stroke(1.6f * k))
            val ex2 = p.x - sg * r * cos(.2f); val ey = cy + r * .45f * sin(.2f)
            val tri = Path().apply { moveTo(ex2, ey); lineTo(ex2 + sg * 4 * k, ey - 3 * k); lineTo(ex2 + sg * 4.5f * k, ey + 2.5f * k); close() }
            ds.drawPath(tri, col)
        }
    }
}
