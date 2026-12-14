package com.ranaaclskn.formfit.demo.figure

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotateRad
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Figür koordinatından ekran koordinatına dönüşüm. */
class Tx(val k: Float, val ox: Float, val oy: Float) {
    fun s(v: V) = Offset(v.x * k + ox, v.y * k + oy)
}

// ---- renkler
internal fun hex(h: Long) = Color(0xFF000000 or h)
/** k < 1 koyulaştırır, k > 1 beyaza doğru açar (HTML'deki shade). */
internal fun shade(c: Color, k: Float, al: Float = 1f): Color {
    fun ch(x: Float): Float { val v = (x * 255f).roundToInt().toFloat(); return (if (k < 1) (v * k).roundToInt() else (v + (255 - v) * (k - 1)).roundToInt()).coerceIn(0, 255) / 255f }
    return Color(ch(c.red), ch(c.green), ch(c.blue), al)
}
internal fun darkC(c: Color, k: Float) = Color((c.red * k), (c.green * k), (c.blue * k), 1f)

/** Kıyafetli kadın figür paleti. */
internal class Palette(
    val skin: Color, val hair: Color, val hairTip: Color, val top: Color, val trim: Color, val bottom: Color,
    val shoe: Color, val sole: Color, val metal: Color, val lip: Color,
) {
    fun dark() = Palette(darkC(skin, .62f), darkC(hair, .62f), darkC(hairTip, .62f), darkC(top, .62f), darkC(trim, .62f),
        darkC(bottom, .62f), darkC(shoe, .62f), darkC(sole, .62f), darkC(metal, .7f), lip)
}

internal val REF = Palette(
    skin = hex(0xE0B08C), hair = hex(0x2B1B12), hairTip = hex(0x3a2418), top = hex(0x34343A), trim = hex(0x2a2a2f),
    bottom = hex(0x1E1E21), shoe = hex(0xF2F2F2), sole = hex(0xcfcfcf), metal = hex(0x5f6168), lip = hex(0xB06A60),
)
private const val ARM_K = .8f
private const val LEG_K = .9f
private const val WAIST = .15f
private val TORSO_SIDE = listOf(floatArrayOf(-.10f, 7f, 5.8f), floatArrayOf(.02f, 9.6f, 7.2f), floatArrayOf(.3f, 5.8f, 5.6f), floatArrayOf(.52f, 6.2f, 7f),
    floatArrayOf(.68f, 6.8f, 9.6f), floatArrayOf(.84f, 6.8f, 7.8f), floatArrayOf(.96f, 6.4f, 6.2f), floatArrayOf(1.04f, 4.6f, 4.6f))
private val TORSO_FRONT = listOf(floatArrayOf(-.10f, 14f, 14f), floatArrayOf(.06f, 14.8f, 14.8f), floatArrayOf(.4f, 9f, 9f), floatArrayOf(.6f, 10f, 10f),
    floatArrayOf(.78f, 11f, 11f), floatArrayOf(.93f, 13.2f, 13.2f), floatArrayOf(1.04f, 8f, 8f))
private fun pr(vararg r: Float): List<FloatArray> = r.toList().chunked(3).map { it.toFloatArray() }
private val ARM_U = pr(-.14f, 2.5f, 2.5f, 0f, 5.6f, 5.6f, .14f, 6.2f, 5.8f, .45f, 5.4f, 5f, .8f, 4.1f, 4f, 1.02f, 3.4f, 3.4f, 1.1f, 1.8f, 1.8f)
private val ARM_F = pr(-.08f, 3f, 3f, .2f, 4.2f, 3.9f, .55f, 3.3f, 3f, .92f, 2.3f, 2.2f, 1.04f, 1.4f, 1.4f)
private val THIGH = pr(-.12f, 5.5f, 5.5f, .05f, 8.8f, 8.6f, .35f, 8.6f, 7.4f, .7f, 6.6f, 5.8f, .95f, 4.6f, 4.4f, 1.06f, 2.8f, 2.8f)
private val SHIN = pr(-.06f, 4.2f, 4.2f, .12f, 4.4f, 5.2f, .3f, 4f, 6f, .55f, 3.2f, 4f, .85f, 2.3f, 2.3f, 1.03f, 1.9f, 1.9f)
private val PONY = pr(-.1f, 2.6f, 2.6f, .12f, 3.6f, 3.2f, .5f, 3.2f, 2.8f, .85f, 2.2f, 1.8f, 1f, 1.2f, 1f, 1.05f, .4f, .4f)
private fun sc(p: List<FloatArray>, k: Float) = p.map { floatArrayOf(it[0], it[1] * k, it[2] * k) }

internal val HI_COLOR = Color(255, 138, 61)

internal class Shape(val pts: List<V>, val d: V, val n: V, val len: Float)

/** Kaslı uzuv: prof = [t, önYarıGenişlik, arkaYarıGenişlik]; f = ön yönü. */
internal fun limbShape(a: V, b: V, prof: List<FloatArray>, f: V? = null, front: Boolean = false): Shape {
    val d = nrm(b - a); val n = perp(d); val l = (b - a).len
    val flip = f != null && dot(n, f) < 0
    val l1 = ArrayList<V>(); val r1 = ArrayList<V>()
    for (e in prof) {
        val t = e[0]; val fw = e[1]; val bk = e[2]
        val p = if (front) (fw + bk) / 2 else if (flip) bk else fw
        val q = if (front) (fw + bk) / 2 else if (flip) fw else bk
        val c = a + d * (t * l); l1.add(c + n * p); r1.add(c + n * -q)
    }
    return Shape(l1 + r1.reversed(), d, n, l)
}

/** Bir figür karesini çizen yardımcı (HTML'deki human() ve parçaları). */
internal class FigurePainter(
    private val ds: DrawScope,
    private val tx: Tx,
    private val hl: Set<String>,
    private val ha: Float,
    private val backV: Boolean,
    private val curl: Float,
    private val noDb: Set<String>,
) {
    private var spl = 52f
    private val k get() = tx.k
    private fun s(v: V) = tx.s(v)
    private val hiCol get() = HI_COLOR.copy(alpha = ha)

    fun smoothPath(p: List<Offset>): Path {
        val path = Path(); val n = p.size
        fun m(i: Int) = (p[i % n] + p[(i + 1) % n]) * .5f
        val st = m(n - 1); path.moveTo(st.x, st.y)
        for (i in 0 until n) { val e = m(i); path.quadraticTo(p[i].x, p[i].y, e.x, e.y) }
        path.close(); return path
    }
    fun polyPath(p: List<Offset>): Path {
        val path = Path(); path.moveTo(p[0].x, p[0].y); for (q in p.drop(1)) path.lineTo(q.x, q.y); path.close(); return path
    }
    private fun grad(a: Offset, b: Offset, vararg stops: Pair<Float, Color>) = Brush.linearGradient(*stops, start = a, end = b)

    fun fillShape(pts: List<V>, col: Color, n: V, w: Float, alpha: Float = 1f): Path {
        val path = smoothPath(pts.map(::s))
        val c = s((pts.first() + pts.last()) * .5f)
        val dn = Offset(n.x * w * k, n.y * w * k)
        ds.drawPath(path, grad(c + dn, c - dn, 0f to shade(col, 1.16f), .45f to shade(col, 1f), 1f to shade(col, .72f)), alpha = alpha)
        return path
    }
    fun hiF(path: Path, on: Boolean) { if (on && ha > 0) ds.drawPath(path, hiCol) }
    fun hiClip(clip: Path, pts: List<V>, on: Boolean) {
        if (!on || ha <= 0) return
        ds.clipPath(clip) { drawPath(polyPath(pts.map(::s)), hiCol) }
    }
    fun stroke(pts: List<V>, col: Color, w: Float) {
        val p = pts.map(::s); val path = Path(); path.moveTo(p[0].x, p[0].y)
        if (p.size == 3) path.quadraticTo(p[1].x, p[1].y, p[2].x, p[2].y) else for (q in p.drop(1)) path.lineTo(q.x, q.y)
        ds.drawPath(path, col, style = Stroke(width = max(.6f, w * k), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    fun blob(c: V, r: Float, col: Color, ry: Float? = null, rot: Float = 0f) {
        val cc = s(c); val rx = r * k; val rr = (ry ?: r) * k
        ds.rotateRad(rot, cc) { drawOval(col, Offset(cc.x - rx, cc.y - rr), Size(2 * rx, 2 * rr)) }
    }
    private fun lframe(o: V, u: V): (Float, Float) -> V { val f = fwdOf(u); return { x, y -> V(o.x + f.x * x + u.x * y, o.y + f.y * x + u.y * y) } }

    private fun torsoPts(h: V, u: V, f: V, prof: List<FloatArray>, t1: Float? = null, loose: Float = 0f): List<V> {
        val l = spl; val l1 = ArrayList<V>(); val r1 = ArrayList<V>(); var prev: FloatArray? = null
        for (e in prof) {
            var t = e[0]; var fw = e[1]; var bk = e[2]
            if (t1 != null && t > t1) {
                val pv = prev ?: break
                val kk = (t1 - pv[0]) / (t - pv[0]); t = t1; fw = pv[1] + (fw - pv[1]) * kk; bk = pv[2] + (bk - pv[2]) * kk
            }
            val tt = t.coerceIn(0f, 1f)
            val bend = if (curl < 0) 6.75f * tt * tt * (1 - tt) else 4 * tt * (1 - tt)
            val c = h + u * (t * l) + f * (-curl * l * bend)
            l1.add(c + f * (fw + loose)); r1.add(c + f * (-bk - loose)); prev = e
            if (t1 != null && t >= t1) break
        }
        return l1 + r1.reversed()
    }

    private fun torso(j: Joints, side: Boolean, c: Palette) {
        val h = j.getValue("HIP_C"); val u = nrm(j.getValue("NECK") - h); val f = fwdOf(u); val l = spl
        val path = fillShape(torsoPts(h, u, f, if (side) TORSO_SIDE else TORSO_FRONT), c.skin, f, 13f)
        val lc = lframe(h, u)
        fun ln(p: List<Pair<Float, Float>>, col: Color, w: Float) = stroke(p.map { lc(it.first, it.second * l) }, col, w)
        ds.clipPath(path) {
            val a = s(lc(-14f, .8f)); val b = s(lc(14f, .8f))
            val rect = listOf(-30f to WAIST - .03f, 30f to WAIST - .03f, 30f to 1.3f, -30f to 1.3f).map { s(lc(it.first, it.second * l)) }
            drawPath(polyPath(rect), grad(a, b, 0f to shade(c.top, if (side) .75f else .82f), .5f to shade(c.top, 1.1f), 1f to shade(c.top, if (side) 1.12f else .82f)))
            val d = shade(c.top, .6f, .8f); val hlc = shade(c.top, 1.5f, .45f)
            if (!side) {
                ln(listOf(-4.2f to 1.03f, 0f to .95f, 4.2f to 1.03f), shade(c.top, 1.6f, .6f), .7f)
                ln(listOf(-.4f to .8f, -4.5f to .66f, -10f to .73f), d, .5f); ln(listOf(.4f to .8f, 4.5f to .66f, 10f to .73f), d, .5f)
                ln(listOf(-11.6f to .62f, -9.6f to .3f, -10.6f to .12f), hlc, .6f); ln(listOf(11.6f to .62f, 9.6f to .3f, 10.6f to .12f), hlc, .6f)
            } else {
                ln(listOf(1f to .9f, 6f to .7f, 10.4f to .66f), d, .5f); ln(listOf(-6.4f to .86f, -6f to .4f, -7f to .14f), hlc, .6f)
            }
            if (ha > 0) {
                fun r(x0: Float, x1: Float, t0: Float, t1: Float) =
                    drawPath(smoothPath(listOf(x0 to t0, x1 to t0, x1 to t1, x0 to t1).map { s(lc(it.first, it.second * l)) }), hiCol)
                if ("chest" in hl) if (side) r(2f, 16f, .55f, .92f) else r(-14f, 14f, .6f, .9f)
                if ("abs" in hl) if (side) r(2f, 14f, .14f, .56f) else r(-7f, 7f, .14f, .58f)
                if ("back" in hl) if (side) r(-16f, -1f, .4f, .98f) else { r(-18f, -9f, .42f, .86f); r(9f, 18f, .42f, .86f); r(-8f, 8f, .9f, 1.1f) }
            }
        }
    }

    /** Tayt: bel kısmı ve uyluklar tek parça; kalça tamamen örtülür. */
    private fun bottoms(j: Joints, side: Boolean, c: Palette, sides: List<String>, withWaist: Boolean) {
        val h = j.getValue("HIP_C"); val u = nrm(j.getValue("NECK") - h); val f = fwdOf(u); val front = !side
        val pp = Path(); val thp = ArrayList<Path>()
        val wp = smoothPath(torsoPts(h, u, f, if (side) TORSO_SIDE else TORSO_FRONT, WAIST, 0f).map(::s))
        if (withWaist) pp.addPath(wp)
        if (withWaist && front) {
            val w0 = 9 * LEG_K - 2
            val cr = limbShape(h, h + u * (-13 * LEG_K), listOf(floatArrayOf(0f, w0, w0), floatArrayOf(.6f, 5.5f, 5.5f), floatArrayOf(1f, 3.5f, 3.5f)))
            pp.addPath(smoothPath(cr.pts.map(::s)))
        }
        for (sd in sides) {
            val hp = j.getValue("HIP_$sd"); val kn = j.getValue("KN_$sd"); val an = j.getValue("AN_$sd"); val to = j.getValue("TOE_$sd")
            val toe = nrm(to - an); val sdv = nrm(an - kn); val td = nrm(kn - hp)
            val tf = (sdv - td * dot(sdv, td)) * -1f + toe * .3f
            val tc = 1.06f
            val prof = ArrayList(sc(THIGH, LEG_K).filter { it[0] <= tc })
            val last = prof.last(); prof.add(floatArrayOf(tc, last[1], last[2])); prof.add(floatArrayOf(tc + .005f, last[1] * .98f, last[2] * .98f))
            val sh = limbShape(hp, kn, prof, tf, front)
            val tp = smoothPath(sh.pts.map(::s)); pp.addPath(tp); thp.add(tp)
        }
        val a = s(h + f * -14f); val b = s(h + f * 14f)
        ds.drawPath(pp, grad(a, b, 0f to shade(c.bottom, if (side) .8f else .85f), .5f to shade(c.bottom, 1.18f), 1f to shade(c.bottom, if (side) 1.05f else .85f)))
        for (p in thp) hiF(p, "thigh" in hl)
        if (withWaist) {
            val lc = lframe(h, u)
            val g = if (side) listOf(-16f to -.4f, -1f to -.4f, -1f to .32f, -16f to .32f) else listOf(-18f to -.4f, 18f to -.4f, 18f to .12f, -18f to .12f)
            hiClip(wp, g.map { lc(it.first, it.second * spl) }, "glute" in hl)
            val wt = WAIST * spl
            val wb = if (side) listOf(lc(-12f, wt), lc(12f, wt)) else listOf(lc(-16f, wt), lc(0f, wt - .6f), lc(16f, wt))
            ds.clipPath(wp) { stroke(wb, c.top, 1.1f) }
        }
    }

    private fun strand(a: V, b: V, prof: List<FloatArray>, c: Palette, f: V) {
        val sh = limbShape(a, b, prof, f); fillShape(sh.pts, c.hair, sh.n, 6f)
        val lo = prof.filter { it[0] >= .5f }
        val s2 = limbShape(a, b, listOf(floatArrayOf(.38f, lo[0][1] * .97f, lo[0][2] * .97f)) + lo, f)
        fillShape(s2.pts, c.hairTip, s2.n, 6f, .45f)
        val lo2 = prof.filter { it[0] >= .72f }
        val s3 = limbShape(a, b, listOf(floatArrayOf(.7f, lo2[0][1] * .97f, lo2[0][2] * .97f)) + lo2, f)
        fillShape(s3.pts, c.hairTip, s3.n, 6f, .45f)
    }

    private fun head(j: Joints, side: Boolean, c: Palette) {
        val nk = j.getValue("NECK"); val hc = j.getValue("HEAD") + nrm(j.getValue("HEAD") - nk) * -1.5f
        val u = nrm(hc - nk); val f = fwdOf(u); val lc = lframe(hc, u)
        fun pts(a: List<Pair<Float, Float>>) = a.map { lc(it.first, it.second) }
        fun p(x: Float, y: Float) = s(lc(x, y))
        val nw = 3f
        val n = limbShape(nk, nk + u * 8f, listOf(floatArrayOf(-.2f, nw + 1, nw + 1), floatArrayOf(.2f, nw, nw), floatArrayOf(1f, nw * .9f, nw * .9f), floatArrayOf(1.2f, nw * .6f, nw * .6f)), f, !side)
        fillShape(n.pts, c.skin, n.n, nw)
        val uRot = atan2(u.y, u.x)
        if (side) {
            val gd = nrm(u * -1f + V(0f, .6f))
            val st = lc(-7f, 5.5f); strand(st, st + gd * 22f, PONY, c, f); blob(lc(-6.8f, 5.6f), 1.5f, shade(c.hair, .6f))
            val prof = listOf(-7.6f to 1f, -7.4f to 5f, -4f to 8.6f, 1f to 9.3f, 5f to 7.6f, 6.6f to 4f, 6.9f to 2f, 6.4f to .8f, 7f to -.6f, 8.6f to -2.3f,
                7.2f to -3.1f, 7.1f to -3.8f, 7.2f to -4.5f, 6.7f to -5.2f, 7f to -5.9f, 6.4f to -7.2f, 5.6f to -8.4f, 3.4f to -9f, .6f to -7.6f, -1.6f to -4.6f, -4.8f to -3.4f)
            val path = smoothPath(pts(prof).map(::s))
            ds.drawPath(path, Brush.radialGradient(listOf(shade(c.skin, 1.12f), shade(c.skin, .8f)), center = p(4f, 1f), radius = 10 * k + (p(4f, 1f) - p(2f, 0f)).getDistance()))
            ds.clipPath(path) {
                val hlp = listOf(6.2f to 6.5f, 3f to 5.2f, .6f to 3.6f, -1.4f to 1.6f, -2.6f to -1f, -4f to -4f, -9f to -5f, -9f to 12f, 9f to 12f)
                drawPath(polyPath(pts(hlp).map(::s)), c.hair)
            }
            ds.drawPath(smoothPath(pts(listOf(6.2f to 6.6f, 3f to 9.8f, -2.4f to 10f, -7f to 7f, -8.1f to 2f, -7.6f to 0f, -3f to 5.6f, 2f to 7.4f)).map(::s)), c.hair)
            blob(lc(-1.4f, -.8f), 1.5f, shade(c.skin, .88f), 2.4f, uRot + (kotlin.math.PI / 2).toFloat())
            stroke(pts(listOf(-1.6f to .6f, -.6f to -.6f, -1.4f to -2f)), shade(c.skin, .65f, .7f), .35f)
            blob(lc(4.9f, .5f), .95f, Color.White, .6f, atan2(f.y, f.x)); blob(lc(5.3f, .5f), .55f, hex(0x2a1a12))
            stroke(pts(listOf(3.6f to 2.2f, 5f to 2.6f, 6.4f to 2.2f)), c.hair, .5f)
            stroke(pts(listOf(4.4f to 1.1f, 5.6f to 1.2f, 6.1f to .8f)), hex(0x2a1a12), .35f)
            stroke(pts(listOf(7.3f to -4.5f, 6.2f to -5f, 7f to -5.1f)), c.lip, .55f)
            stroke(pts(listOf(7.4f to -2.6f, 6.9f to -3f, 6.2f to -2.8f)), shade(c.skin, .7f, .6f), .35f)
            blob(lc(5f, -2.6f), 1.6f, shade(hex(0xE5566B), 1f, .12f))
        } else if (backV) {
            for (sg in listOf(-1f, 1f)) blob(lc(sg * 7.6f, -.4f), 1.4f, shade(c.skin, .8f), 2.3f, uRot + (kotlin.math.PI / 2).toFloat())
            blob(lc(0f, .6f), 9.3f, c.hair, 9.6f, uRot)
            stroke(pts(listOf(0f to 8f, 0f to 2f)), shade(c.hair, .7f, .6f), .5f)
            strand(lc(0f, 3.5f), lc(0f, -22f), PONY, c, perp(u))
        } else {
            blob(lc(0f, 2.2f), 9.6f, c.hair, 9.2f, uRot)
            for (sg in listOf(-1f, 1f)) blob(lc(sg * 7.5f, -.4f), 1.4f, shade(c.skin, .85f), 2.3f, uRot + (kotlin.math.PI / 2).toFloat())
            val face = listOf(-7.4f to 3f, -7.3f to -1f, -6.4f to -5f, -4f to -8f, -1.6f to -9.2f, 1.6f to -9.2f, 4f to -8f, 6.4f to -5f, 7.3f to -1f, 7.4f to 3f,
                6.6f to 7f, 3.6f to 9.2f, 0f to 9.8f, -3.6f to 9.2f, -6.6f to 7f)
            ds.drawPath(smoothPath(pts(listOf(-8.2f to 1f, -8f to 6.8f, -4.6f to 10.6f, 0f to 11.4f, 4.6f to 10.6f, 8f to 6.8f, 8.2f to 1f, 7f to 1f, -7f to 1f)).map(::s)), c.hair)
            val path = smoothPath(pts(face).map(::s))
            ds.drawPath(path, Brush.radialGradient(listOf(shade(c.skin, 1.12f), shade(c.skin, .8f)), center = p(-1.6f, 1.6f), radius = 10.5f * k + (p(-1.6f, 1.6f) - p(0f, -.5f)).getDistance()))
            ds.clipPath(path) {
                val hlp = listOf(-9f to 0f, -7.2f to 2f, -5.6f to 5f, -2.6f to 6.6f, -.6f to 6.2f, 1.2f to 6.8f, 4.4f to 6.2f, 7.2f to 2f, 9f to 0f, 9f to 12f, -9f to 12f)
                drawPath(polyPath(pts(hlp).map(::s)), c.hair)
            }
            val rot = atan2(f.y, f.x)
            for (sg in listOf(-1f, 1f)) {
                blob(lc(sg * 2.9f, .7f), 1.35f, Color.White, .7f, rot); blob(lc(sg * 2.9f, .7f), .62f, hex(0x3a2416)); blob(lc(sg * 2.9f + .2f, .95f), .18f, Color.White)
                stroke(pts(listOf(sg * 1.5f to 2.3f, sg * 3f to 2.9f, sg * 4.5f to 2.4f)), c.hair, .5f)
                stroke(pts(listOf(sg * 1.6f to 1.1f, sg * 2.9f to 1.5f, sg * 4.3f to 1.0f)), hex(0x2a1a12), .4f)
            }
            stroke(pts(listOf(.2f to .4f, .7f to -2.4f, -.2f to -3f)), shade(c.skin, .72f, .55f), .4f)
            stroke(pts(listOf(-1.2f to -3.2f, 0f to -3.6f, 1.2f to -3.2f)), shade(c.skin, .7f, .5f), .35f)
            blob(lc(0f, -5.5f), 2.1f, c.lip, .75f)
            stroke(pts(listOf(-2f to -5.3f, 0f to -5.6f, 2f to -5.3f)), darkC(c.lip, .7f), .35f)
            for (sg in listOf(-1f, 1f)) blob(lc(sg * 4.4f, -3f), 1.8f, shade(hex(0xE5566B), 1f, .1f))
        }
    }

    private fun arm(j0: Joints, sd: String, c: Palette, side: Boolean, db: Boolean, f: V) {
        val shK = "SH_$sd"; val elK = "EL_$sd"; val wrK = "WR_$sd"
        val u = nrm(j0.getValue("NECK") - j0.getValue("HIP_C"))
        val o = if (side) u * -6f else u * -6.5f + nrm(j0.getValue("NECK") - j0.getValue(shK)) * 1.5f
        val sh = j0.getValue(shK) + o; val el = j0.getValue(elK) + o; val wr = j0.getValue(wrK) + o
        val front = !side; val kk = ARM_K
        val fa = limbShape(el, wr, sc(ARM_F, kk), f, front)
        hiF(fillShape(fa.pts, c.top, fa.n, 4f), "forearm" in hl)
        val cu = wr + fa.d * -1.6f
        stroke(listOf(cu + fa.n * (2.6f * kk), cu + fa.n * (-2.6f * kk)), shade(c.top, 1.6f, .6f), .6f)
        val hs = limbShape(wr + fa.d * -.5f, wr + fa.d * (6.2f * kk),
            listOf(floatArrayOf(0f, 2.5f * kk, 2.5f * kk), floatArrayOf(.45f, 2.9f * kk, 2.7f * kk), floatArrayOf(.85f, 2.3f * kk, 2.2f * kk), floatArrayOf(1f, 1.4f * kk, 1.4f * kk)), f, front)
        fillShape(hs.pts, c.skin, hs.n, 3f)
        if (db && sd !in noDb) dumbbell(wr, el, c.metal, side)
        val ud = nrm(el - sh); val fd = fa.d - ud * dot(fa.d, ud); val af = fd + f * .35f
        val ua = limbShape(sh, el, sc(ARM_U, kk), af, front)
        val path = fillShape(ua.pts, c.top, ua.n, 6f)
        hiF(path, "upperArm" in hl)
        hiClip(path, band(sh, ua.d, ua.n, ua.len, -.6f, .32f), "delt" in hl && "upperArm" !in hl)
    }
    private fun band(a: V, d: V, n: V, l: Float, t0: Float, t1: Float, w: Float = 40f) =
        listOf(a + d * (t0 * l) + n * w, a + d * (t1 * l) + n * w, a + d * (t1 * l) + n * -w, a + d * (t0 * l) + n * -w)

    private fun dumbbell(wr: V, el: V, col: Color, side: Boolean) {
        val d = nrm(wr - el); val c = wr + d * 2.5f
        if (side) { blob(c, 5.2f, col); blob(c, 3.6f, shade(col, 1.25f)); blob(c, 1.3f, shade(col, .7f)); return }
        val ax = perp(d); val a = c + ax * -7f; val b = c + ax * 7f
        val bar = limbShape(a, b, listOf(floatArrayOf(0f, 1.3f, 1.3f), floatArrayOf(1f, 1.3f, 1.3f))); fillShape(bar.pts, hex(0x8a8a8a), bar.n, 1.3f)
        for ((p, q) in listOf((a + ax * -1.5f) to (a + ax * 2f), (b + ax * -2f) to (b + ax * 1.5f))) {
            val w = limbShape(p, q, listOf(floatArrayOf(-.3f, 4f, 4f), floatArrayOf(1.3f, 4f, 4f))); fillShape(w.pts, col, w.n, 4f)
        }
    }

    private fun leg(j: Joints, sd: String, c: Palette, side: Boolean) {
        val hp = j.getValue("HIP_$sd"); val kn = j.getValue("KN_$sd"); val an = j.getValue("AN_$sd"); val to = j.getValue("TOE_$sd")
        val kk = LEG_K; val front = !side
        val toe = nrm(to - an); val sdv = nrm(an - kn)
        if (side) {
            val a0 = an + toe * -3.4f
            val sp = limbShape(a0, to + toe * 1f, listOf(floatArrayOf(-.05f, 2.6f, 2.6f), floatArrayOf(.05f, 3.6f, 3.4f), floatArrayOf(.5f, 2.9f, 2.8f), floatArrayOf(.85f, 2.5f, 2.2f), floatArrayOf(1f, 1.6f, 1.4f)), sdv)
            val p = fillShape(sp.pts, c.shoe, sp.n, 3f)
            val down = if (dot(sp.n, sdv) > 0) 1f else -1f
            val l = sp.len
            ds.clipPath(p) {
                drawPath(polyPath(listOf(a0 + sp.n * (down * 1.6f), a0 + toe * l + sp.n * (down * 1.6f), a0 + toe * l + sp.n * (down * 9f), a0 + sp.n * (down * 9f)).map(::s)), c.sole)
            }
        } else {
            val sp = limbShape(an + V(0f, -1.5f), an + V(0f, 4.6f), listOf(floatArrayOf(0f, 3.8f, 3.8f), floatArrayOf(.7f, 4.4f, 4.4f), floatArrayOf(1f, 4.6f, 4.6f), floatArrayOf(1.12f, 3.2f, 3.2f)))
            fillShape(sp.pts, c.shoe, sp.n, 4f)
            val so = s(an + V(0f, 4.6f))
            ds.drawRect(c.sole, Offset(so.x - 4.4f * k, so.y - .4f * k), Size(8.8f * k, 1.3f * k))
        }
        val sh = limbShape(kn, an, sc(SHIN, kk), toe, front)
        val sp2 = fillShape(sh.pts, c.bottom, sh.n, 5f); hiF(sp2, "shin" in hl)
        val b2 = an + sh.d * -2.2f
        stroke(listOf(b2 + sh.n * 3f, b2 + sh.n * -3f), shade(c.bottom, 1.5f, .5f), .6f)
        val td = nrm(kn - hp); val tf = (sdv - td * dot(sdv, td)) * -1f + toe * .3f
        val th = limbShape(hp, kn, sc(THIGH, kk), tf, front)
        fillShape(th.pts, c.skin, th.n, 8f)
        val fr = if (front) 1f else if (dot(th.n, tf) >= 0) 1f else -1f
        stroke(listOf(hp + th.d * (th.len * .6f) + th.n * (fr * (if (front) -1.6f else 4f)), hp + th.d * (th.len * .82f) + th.n * (fr * (if (front) -3.2f else 5f)),
            hp + th.d * (th.len * .98f) + th.n * (fr * (if (front) -1f else 3.6f))), shade(c.skin, .72f, .45f), .45f)
    }

    fun human(j: Joints, view: FView, db: Boolean) {
        spl = hypot(j.getValue("NECK").x - j.getValue("HIP_C").x, j.getValue("NECK").y - j.getValue("HIP_C").y)
        val side = view == FView.SIDE; val c = REF
        val f = fwdOf(nrm(j.getValue("NECK") - j.getValue("HIP_C")))
        if (side) {
            val far = c.dark()
            leg(j, "R", far, true); bottoms(j, true, far, listOf("R"), false); arm(j, "R", far, true, db, f)
            torso(j, true, c); leg(j, "L", c, true); bottoms(j, true, c, listOf("L"), true)
        } else {
            leg(j, "R", c, false); leg(j, "L", c, false); torso(j, false, c); bottoms(j, false, c, listOf("L", "R"), true)
        }
        head(j, side, c)
        if (side) arm(j, "L", c, true, db, f) else { arm(j, "R", c, false, db, f); arm(j, "L", c, false, db, f) }
    }
}

