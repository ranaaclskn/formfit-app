package com.ranaaclskn.formfit.demo.figure

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Sporcu figürlü hareket animasyonu (stilize kadın figür, spor salonu ortamı).
 *
 * Koordinatlar "figür birimi"dir: kemik boyları [boneLength] ile verilir, y aşağı doğru artar.
 * Açılar derece; 0 = sağ, 90 = aşağı, -90 = yukarı. Yandan görünümde figür sağa bakar.
 * Önizleme sayfasındaki (HTML) çizim motorunun birebir Kotlin karşılığıdır.
 */
data class V(val x: Float, val y: Float) {
    operator fun plus(o: V) = V(x + o.x, y + o.y)
    operator fun minus(o: V) = V(x - o.x, y - o.y)
    operator fun times(k: Float) = V(x * k, y * k)
    operator fun unaryMinus() = V(-x, -y)
    val len: Float get() = hypot(x, y)
}

internal fun v(x: Number, y: Number) = V(x.toFloat(), y.toFloat())
internal fun dot(a: V, b: V) = a.x * b.x + a.y * b.y
internal fun nrm(a: V): V { val l = a.len.let { if (it == 0f) 1f else it }; return V(a.x / l, a.y / l) }
internal fun perp(a: V) = V(-a.y, a.x)
/** u "yukarı" ise yüzün baktığı yön (yandan görünümde ekranda sağ). */
internal fun fwdOf(u: V) = V(-u.y, u.x)
internal fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
internal fun lerp(a: V, b: V, t: Float) = a + (b - a) * t
internal fun sideN(d: V, ref: V): V { val n = perp(d); return if (dot(n, ref) < 0) n * -1f else n }
internal fun sgn(x: Float) = if (x > 0) 1f else if (x < 0) -1f else 0f
internal fun signOr1(x: Float) = sgn(x).let { if (it == 0f) 1f else it }
private val DEG = (kotlin.math.PI / 180.0).toFloat()
internal fun rad(d: Float) = d * DEG
internal fun deg(r: Float) = r / DEG

/** İki kemikli ters kinematik: A'dan T'ye uzanan zincirin orta ekleminin ([hint]'e yakın çözüm). */
internal fun ik(a: V, t: V, l1: Float, l2: Float, hint: V): V {
    val dx = t.x - a.x; val dy = t.y - a.y
    val d = hypot(dx, dy).coerceIn(abs(l1 - l2) + .01f, l1 + l2 - .01f)
    val an = acos(((l1 * l1 + d * d - l2 * l2) / (2 * l1 * d)).coerceIn(-1f, 1f))
    val b = atan2(dy, dx)
    val c0 = V(a.x + cos(b + an) * l1, a.y + sin(b + an) * l1)
    val c1 = V(a.x + cos(b - an) * l1, a.y + sin(b - an) * l1)
    return if ((c0 - hint).len < (c1 - hint).len) c0 else c1
}

enum class FView { SIDE, FRONT }

/** Eklem konumları. */
typealias Joints = MutableMap<String, V>

internal val BONES = listOf(
    Triple("SPINE", "HIP_C", "NECK"), Triple("HEAD", "NECK", "HEAD"),
    Triple("SHOULDER_L", "NECK", "SH_L"), Triple("SHOULDER_R", "NECK", "SH_R"),
    Triple("UPPER_ARM_L", "SH_L", "EL_L"), Triple("UPPER_ARM_R", "SH_R", "EL_R"),
    Triple("FOREARM_L", "EL_L", "WR_L"), Triple("FOREARM_R", "EL_R", "WR_R"),
    Triple("HIP_L", "HIP_C", "HIP_L"), Triple("HIP_R", "HIP_C", "HIP_R"),
    Triple("THIGH_L", "HIP_L", "KN_L"), Triple("THIGH_R", "HIP_R", "KN_R"),
    Triple("SHIN_L", "KN_L", "AN_L"), Triple("SHIN_R", "KN_R", "AN_R"),
    Triple("FOOT_L", "AN_L", "TOE_L"), Triple("FOOT_R", "AN_R", "TOE_R"),
)

internal fun boneLength(b: String, v: FView): Float = when (b) {
    "SPINE" -> 52f; "HEAD" -> 13f
    "SHOULDER_L", "SHOULDER_R" -> if (v == FView.FRONT) 15f else 0f
    "HIP_L", "HIP_R" -> if (v == FView.FRONT) 9f else 0f
    "UPPER_ARM_L", "UPPER_ARM_R" -> 27f
    "FOREARM_L", "FOREARM_R" -> 25f
    "THIGH_L", "THIGH_R" -> 40f
    "SHIN_L", "SHIN_R" -> 39f
    else -> if (v == FView.FRONT) 6f else 11f
}

// ---- hareket seçenekleri (HTML'deki alanlarla aynı)
class DlOpt(val x: Float, val y0: Float, val y1: Float, val s0: Float, val s1: Float, val ak: Float, val q1: Float)
class ArnoldOpt(val t: Float, val k: Map<String, Float>, val bk: Float)
class RowLineOpt(val x0: Float, val x1: Float, val y: Float)
class PressOpt(val x0: Float, val x1: Float, val dy: Float, val ku: Float = 1f)
class HangOpt(val top: Float? = null, val chest: Float? = null, val nx: Float? = null, val dx: Float = 0f)
class ScapOpt(val a0: Float, val a1: Float, val bend: Float, val plane: Float)
class BarLineOpt(val dy: Float, val dx: Float = 9f)
class PinOpt(val start: Boolean = false, val y: Float? = null, val pts: Map<String, V>? = null, val out: Boolean = false, val fwd: Boolean = false)
class BenchOpt(val x0: Float, val x1: Float, val top: Float)

/** Bir hareketin (ya da kartın ikinci görünümünün) tanımı. */
class FigEx(
    val id: String,
    val view: FView,
    val s: Map<String, Float>,
    val e: Map<String, Float>,
    val anchor: String,
    val hi: Set<String>,
    val track: String,
    val to: String = "",
    val back: String = "",
    val db: Boolean = false,
    var ecc: String? = null,
    var ms: Float? = null,
    var hs: Float? = null,
    var he: Float? = null,
    val mirror: Boolean = false,
    val backView: Boolean = false,
    val dual: FigEx? = null,
    val dualLabels: List<String>? = null,
    val boneK: Map<String, Float>? = null,
    val boneKe: Map<String, Float>? = null,
    val curl: Float = 0f,
    val curl0: Float = 0f,
    val curlFix: Boolean = false,
    val dl: DlOpt? = null,
    val stepBack: Float? = null,
    val arnold: ArnoldOpt? = null,
    val rowLine: RowLineOpt? = null,
    val press: PressOpt? = null,
    val ohBack: Boolean = false,
    val hang: HangOpt? = null,
    val barBack: Float? = null,
    val scap: ScapOpt? = null,
    val barLine: BarLineOpt? = null,
    val legRail: Float? = null,
    val pinFeet: List<String>? = null,
    val pinFrom: Float = 0f,
    val pinAt: Map<String, Pair<V, V>>? = null,
    val kneeDown: Boolean = false,
    val kneeOut: Boolean = false,
    val hipBar: Boolean = false,
    val handsHead: Boolean = false,
    val slide: Float? = null,
    val pin: PinOpt? = null,
    val bench: BenchOpt? = null,
) {
    // önbellekler (HTML'deki ex._xxx)
    internal var pinT: Map<String, V>? = null
    internal var hangC: HangCache? = null
    internal var fp: Map<String, Pair<V, V>>? = null
    internal var pf: Map<String, Pair<V, V>>? = null
    internal var t0: Float? = null
    internal var bd: FloatArray? = null
    internal var j0: Joints? = null
    internal var j1: Joints? = null
    internal var floorY: Float = 0f
    internal var trackPts: List<V>? = null

    internal fun copyWith(s: Map<String, Float> = this.s, e: Map<String, Float> = this.e, boneK: Map<String, Float>? = this.boneK, boneKe: Map<String, Float>? = this.boneKe) =
        FigEx(id, view, s, e, anchor, hi, track, boneK = boneK, boneKe = boneKe)
}

internal class HangCache(val tL: V, val tR: V, val x: Float, val y0: Float, val y1: Float)
