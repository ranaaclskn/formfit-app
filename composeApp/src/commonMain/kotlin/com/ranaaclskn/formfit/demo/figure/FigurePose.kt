package com.ranaaclskn.formfit.demo.figure

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Pozun tüm kemik açıları. Sadece sol taraf yazılır; sağ taraf yandan aynı, önden ayna simetriği. */
private fun kf(view: FView, o: Map<String, Float>): Map<String, Float> {
    val spine = o["spine"] ?: -90f
    val upperArm = o["upperArm"] ?: 90f
    val forearm = o["forearm"] ?: 90f
    val thigh = o["thigh"] ?: 90f
    val shin = o["shin"] ?: 90f
    val foot = o["foot"] ?: if (view == FView.SIDE) 0f else 120f
    fun r(l: Float, ov: Float?) = ov ?: if (view == FView.FRONT) 180f - l else l
    return mapOf(
        "SPINE" to spine, "HEAD" to (o["head"] ?: spine),
        "SHOULDER_L" to 180f, "SHOULDER_R" to 0f, "HIP_L" to 180f, "HIP_R" to 0f,
        "UPPER_ARM_L" to upperArm, "UPPER_ARM_R" to r(upperArm, o["upperArmR"]),
        "FOREARM_L" to forearm, "FOREARM_R" to r(forearm, o["forearmR"]),
        "THIGH_L" to thigh, "THIGH_R" to r(thigh, o["thighR"]),
        "SHIN_L" to shin, "SHIN_R" to r(shin, o["shinR"]),
        "FOOT_L" to foot, "FOOT_R" to r(foot, o["footR"]),
    )
}

internal fun boneScale(ex: FigEx, b: String, p: Float): Float {
    val k0 = ex.boneK?.get(b)?.takeIf { it != 0f } ?: 1f
    val ke = ex.boneKe?.get(b)?.takeIf { it != 0f } ?: k0
    return k0 + (ke - k0) * p
}

/** İleri kinematik: iki poz arasındaki açılar yumuşakça geçirilir. */
internal fun joints0(ex: FigEx, p: Float): Joints {
    val a0 = kf(ex.view, ex.s); val a1 = kf(ex.view, ex.e)
    val pos = mutableMapOf("HIP_C" to V(0f, 0f))
    for ((b, f, t) in BONES) {
        var d = (a1.getValue(b) - a0.getValue(b)) % 360f
        if (d > 180f) d -= 360f
        if (d < -180f) d += 360f
        val r = rad(a0.getValue(b) + d * p)
        val q = pos.getValue(f)
        val l = boneLength(b, ex.view) * boneScale(ex, b, p)
        pos[t] = V(q.x + cos(r) * l, q.y + sin(r) * l)
    }
    val o = pos.getValue(ex.anchor)
    for (k in pos.keys.toList()) pos[k] = pos.getValue(k) - o
    return pos
}

private fun Joints.g(k: String) = getValue(k)
private fun upOf(j: Joints) = nrm(j.g("NECK") - j.g("HIP_C"))
/** Kollar gövde çizgisinin 6 birim altına çizilir; elde tutulan şeyler bu kaymayla hesaplanır. */
private fun off(j: Joints) = upOf(j) * -6f
private val SIDES = listOf("L", "R")

internal val ease: (Float) -> Float = { t -> t * t * (3 - 2 * t) }

/** Tempo: hızlı kaldır (konsantrik ~1 birim), yavaş indir (eksantrik ~2 birim). Döner: (ilerleme, bitişe mi gidiyor). */
internal fun prog(ex: FigEx, cycle: Float): Pair<Float, Boolean> {
    val c = cycle - floor(cycle)
    val hs = ex.hs ?: .15f; val he = ex.he ?: .15f
    val mv = 1 - hs - he; val fast = mv / 3; val slow = mv - fast
    val m1 = when (ex.ecc) { "even" -> mv / 2; "to" -> slow; else -> fast }
    val m2 = mv - m1
    return when {
        c < hs -> 0f to true
        c < hs + m1 -> ease((c - hs) / m1) to true
        c < hs + m1 + he -> 1f to false
        else -> (1 - ease((c - hs - m1 - he) / m2)) to false
    }
}

internal fun joints(ex: FigEx, p: Float): Joints {
    ex.dl?.let { return dlSolve(ex, it, p) }
    ex.stepBack?.let { return stepBack(ex, it, p) }
    ex.arnold?.let { a ->
        val k = mapOf("UPPER_ARM_L" to a.bk, "UPPER_ARM_R" to a.bk)
        val k1 = mapOf("UPPER_ARM_L" to 1f, "UPPER_ARM_R" to 1f)
        return if (p < a.t) joints0(ex.copyWith(e = a.k, boneK = k, boneKe = k1), p / a.t)
        else joints0(ex.copyWith(s = a.k), (p - a.t) / (1 - a.t))
    }
    val j = joints0(ex, p)
    ex.rowLine?.let { r ->
        val u = upOf(j); val t = V(lerp(r.x0, r.x1, p), r.y) + u * 6f
        for (q in SIDES) { j["WR_$q"] = t; j["EL_$q"] = ik(j.g("SH_$q"), t, 27f, 25f, j.g("SH_$q") + V(-20f, 30f)) }
        return j
    }
    ex.press?.let { pr ->
        for (q in SIDES) {
            val t = V(j.g("NECK").x + lerp(pr.x0, pr.x1, p), j.g("NECK").y + pr.dy)
            j["WR_$q"] = t
            j["EL_$q"] = ik(j.g("SH_$q"), t, 27f * (1 - (1 - pr.ku) * sqrt(p)), 25f, j.g("SH_$q") + V(-45f, 12f))
        }
        return j
    }
    if (ex.ohBack) {
        val y = j.g("EL_L").y + 20 - 44 * p
        for (q in listOf("WR_L", "WR_R")) j[q] = V(j.g("NECK").x, y)
        return j
    }
    if (ex.boneKe != null && ex.view == FView.FRONT) return frontPin(ex, j, p)
    ex.hang?.let { return hang(ex, it, j, p) }
    ex.barBack?.let { return barBack(ex, it, j, p) }
    ex.scap?.let { return scap(it, j, p) }
    ex.barLine?.let { return barLine(ex, it, j, p) }
    ex.legRail?.let { return legRail(ex, it, j, p) }
    if (ex.pinFeet != null) return pinFeet(ex, j)
    if (ex.handsHead) return handsHead(j)
    ex.slide?.let { return slide(ex, it, j, p) }
    val pin = ex.pin ?: return j
    // eller sabit: başlangıç pozundaki el konumu tüm hareket boyunca korunur
    val pinT = ex.pinT ?: run {
        val j0 = joints0(ex, 0f); val o0 = off(j0)
        val m = mutableMapOf<String, V>()
        when {
            pin.start -> for (s in SIDES) m[s] = j0.g("WR_$s") + o0
            pin.pts != null -> m.putAll(pin.pts)
            else -> for (s in SIDES) { val w = j0.g("WR_$s") + o0; m[s] = V(w.x, pin.y ?: w.y) }
        }
        m.also { ex.pinT = it }
    }
    val o = off(j)
    for ((s, tt) in pinT) {
        val t = tt - o
        val sg = signOr1(j.g("SH_$s").x - j.g("NECK").x)
        val hint = when {
            pin.out -> j.g("SH_$s") + V(sg * 60, 30f)
            pin.fwd -> j.g("SH_$s") + fwdOf(upOf(j)) * 40f + V(0f, 30f)
            else -> j.g("HIP_C")
        }
        j["EL_$s"] = ik(j.g("SH_$s"), t, 27f, 25f, hint); j["WR_$s"] = t
    }
    return j
}

/** Barfiks: eller barda sabit, gövde sadece dikey hareket eder. */
private fun hang(ex: FigEx, h: HangOpt, j: Joints, p: Float): Joints {
    val c = ex.hangC ?: run {
        val j0 = joints0(ex, 0f); val j1 = joints0(ex, 1f); val o0 = off(j0)
        val tl = j0.g("WR_L") + o0
        HangCache(tl, j0.g("WR_R") + o0, j0.g("NECK").x, j0.g("NECK").y, if (h.top != null) tl.y - h.top else j1.g("NECK").y)
    }.also { ex.hangC = it }
    val ny = lerp(c.y0, c.y1, p)
    val nx = when {
        h.nx != null -> c.x + (c.tL.x + h.nx - c.x) * p
        h.chest != null -> c.x + (c.tL.x - h.chest - (j.g("HIP_C").x - j.g("NECK").x) * 10 / 52 - c.x) * p
        else -> c.x + h.dx * p
    }
    val d = V(nx, ny) - j.g("NECK")
    for (q in j.keys.toList()) j[q] = j.g(q) + d
    val o = off(j)
    for (s in SIDES) {
        val t = (if (s == "L") c.tL else c.tR) - o
        val sg = signOr1(j.g("SH_$s").x - j.g("NECK").x)
        val hint = if (ex.view == FView.FRONT) j.g("SH_$s") + V(sg * 60, 30f)
        else j.g("SH_$s") + fwdOf(upOf(j)) * (12 - 30 * p) + V(0f, 40f)
        j["EL_$s"] = ik(j.g("SH_$s"), t, 27f, 25f, hint); j["WR_$s"] = t
    }
    return j
}

/** Önden görünüm (perspektif kısalması): ayaklar sabit, kalça iki ayağın ortasında dikey iner. */
private fun frontPin(ex: FigEx, j: Joints, p: Float): Joints {
    val f = ex.fp ?: run {
        val jj = joints0(ex, 0f)
        mapOf("L" to (jj.g("AN_L") to jj.g("TOE_L")), "R" to (jj.g("AN_R") to jj.g("TOE_R")))
    }.also { ex.fp = it }
    val dx = (f.getValue("L").first.x + f.getValue("R").first.x) / 2 - j.g("HIP_C").x
    val dy = j.g("AN_L").y - f.getValue("L").first.y
    for (q in j.keys.toList()) { val a = j.g(q); j[q] = V(a.x + dx, a.y - dy) }
    for (s in SIDES) {
        val h = j.g("HIP_$s"); val a = f.getValue(s).first
        val sg = signOr1(h.x - j.g("HIP_C").x)
        j["KN_$s"] = ik(h, a, 40 * boneScale(ex, "THIGH_$s", p), 39 * boneScale(ex, "SHIN_$s", p), V(h.x + sg * 60, h.y + 10))
        j["AN_$s"] = a; j["TOE_$s"] = f.getValue(s).second
    }
    return j
}

/** Lat pulldown (yandan): bar dikey çizgide göğse iner, dirsekler gövdenin önünde kalır. */
private fun barLine(ex: FigEx, b: BarLineOpt, j: Joints, p: Float): Joints {
    val j0 = joints0(ex, 0f); val j1 = joints0(ex, 1f)
    val w0 = j0.g("WR_L") + off(j0)
    val u1 = upOf(j1)
    val w1 = j1.g("NECK") + fwdOf(u1) * b.dx + u1 * -b.dy
    val t = lerp(w0, w1, p) - off(j)
    for (s in SIDES) {
        val uu = upOf(j); val ff = fwdOf(uu)
        j["EL_$s"] = ik(j.g("SH_$s"), t, 27f, 25f, j.g("SH_$s") + ff * 30f + uu * -45f); j["WR_$s"] = t
    }
    return j
}

/** Yandan görünüşte kürek düzleminde yana açış: kol izdüşümü kısalır. */
private fun scap(c: ScapOpt, j: Joints, p: Float): Joints {
    val a = rad(lerp(c.a0, c.a1, ease(p))); val af = a - rad(c.bend); val f = sin(rad(c.plane))
    for (s in SIDES) {
        val sh = j.g("SH_$s")
        val el = sh + V(27 * sin(a) * f, 27 * cos(a)); j["EL_$s"] = el
        j["WR_$s"] = el + V(25 * sin(af) * f, 25 * cos(af))
    }
    return j
}

private fun barBack(ex: FigEx, dy: Float, j: Joints, p: Float): Joints {
    val j0 = joints0(ex, 0f); val j1 = joints0(ex, 1f)
    fun o(q: Joints) = upOf(q) * -6.5f
    for (s in SIDES) {
        val w0 = j0.g("WR_$s") + o(j0); val y1 = j1.g("NECK").y + dy
        val t = V(w0.x, w0.y + (y1 - w0.y) * p) - o(j)
        val sg = signOr1(j.g("SH_$s").x - j.g("NECK").x)
        j["EL_$s"] = ik(j.g("SH_$s"), t, 27f, 25f, j.g("SH_$s") + V(sg * 50, 40f)); j["WR_$s"] = t
    }
    return j
}

/** Geri adım: arka ayak önce geriye adım atar (havada), yere basınca sabit kalır; sonra gövde iner. */
private fun stepBack(ex: FigEx, k: Float, p: Float): Joints {
    val q = min(1f, p / k); val pb = max(0f, (p - k) / (1 - k))
    val j = joints0(ex, pb * .999f)
    val j0 = joints0(ex, 0f); val j1 = joints0(ex, 1f)
    val a0 = j0.g("AN_R"); val t0 = j0.g("TOE_R"); val a1 = j1.g("AN_R"); val t1 = j1.g("TOE_R")
    val e = ease(q); val lift = sin(PI.toFloat() * q) * 9
    val a = V(a0.x + (a1.x - a0.x) * e, a0.y + (a1.y - a0.y) * e - lift)
    val fv0 = t0 - a0; val fv1 = t1 - a1; val fv = fv0 + (fv1 - fv0) * e
    val h = j.g("HIP_R")
    val hint = V((h.x + a.x) / 2, max(h.y, a.y) + 60)
    j["KN_R"] = ik(h, a, 40f, 39f, if (q < 1) V(h.x + 40, h.y + 30) else hint)
    j["AN_R"] = a; j["TOE_R"] = a + fv
    return j
}

/** Deadlift: bar orta ayak üstünde dikey yol izler, kollar dik; kalça açısı buna göre çözülür. */
private fun dlSolve(ex: FigEx, c: DlOpt, p: Float): Joints {
    val al = 52 * c.ak; val yb = lerp(c.y0, c.y1, p); val sh = rad(lerp(c.s0, c.s1, p))
    val kn = V(-39 * cos(sh), -39 * sin(sh))
    val sx = c.x * min(1f, p / 0.3f)
    val t = V(sx, yb - sqrt(al * al - (c.x - sx) * (c.x - sx)))
    val aA = deg(atan2(al, c.x - sx))
    val qT = -90 + (c.q1 + 90) * p
    fun hp(tt: Float): V { val r = rad(tt); return V(kn.x - 40 * cos(r), kn.y - 40 * sin(r)) }
    fun fv(tt: Float): Float { val h = hp(tt); return hypot(t.x - h.x, t.y - h.y) - 46 }
    var best = 90f; var bs = 1e9f; var tt = 90f
    while (tt > -40f) {
        val a = fv(tt); val b = fv(tt - .25f)
        if (a == 0f || a * b < 0 || abs(a) < .15f) {
            val h = hp(tt); val q = deg(atan2(t.y - h.y, t.x - h.x))
            val sc = abs(q - qT) + abs(a) * 20
            if (sc < bs) { bs = sc; best = tt }
        }
        tt -= .25f
    }
    val h = hp(best); val q = deg(atan2(t.y - h.y, t.x - h.x))
    val k = mapOf("spine" to q, "head" to q + 10, "thigh" to best, "shin" to deg(sh), "upperArm" to aA, "forearm" to aA, "foot" to 0f)
    return joints0(ex.copyWith(s = k, e = k), 0f)
}

private fun legRail(ex: FigEx, d: Float, j: Joints, p: Float): Joints {
    val jj = joints0(ex, 0f)
    for (s in SIDES) {
        val a0 = jj.g("AN_$s"); val h0 = jj.g("HIP_$s"); val dir = nrm(a0 - h0); val a1 = h0 + dir * d
        val a = lerp(a0, a1, p); val fv = jj.g("TOE_$s") - a0; val h = j.g("HIP_$s")
        val hint = (h + a) * .5f + sideN(dir, V(0f, 1f)) * -60f
        j["KN_$s"] = ik(h, a, 40f, 39f, hint); j["AN_$s"] = a; j["TOE_$s"] = a + fv
    }
    return j
}

/** Ayaklar yerde sabit: başlangıçtaki ayak bileği/parmak konumu korunur, diz ters kinematikle bulunur. */
private fun pinFeet(ex: FigEx, j: Joints): Joints {
    val sides = ex.pinFeet!!
    val pf = ex.pf ?: run {
        val j0 = joints0(ex, ex.pinFrom)
        sides.associateWith { s -> ex.pinAt?.get(s) ?: (j0.g("AN_$s") to j0.g("TOE_$s")) }
    }.also { ex.pf = it }
    if (ex.view == FView.FRONT && pf.containsKey("L") && pf.containsKey("R")) {
        val dx = (pf.getValue("L").first.x + pf.getValue("R").first.x) / 2 - j.g("HIP_C").x
        for (q in j.keys.toList()) { val a = j.g(q); j[q] = V(a.x + dx, a.y) }
    }
    for (s in sides) {
        val (a, t) = pf.getValue(s); val h = j.g("HIP_$s")
        val hint = when {
            ex.kneeOut -> V(h.x + signOr1(h.x - j.g("HIP_C").x) * 60, h.y + 20)
            ex.kneeDown -> V((h.x + a.x) / 2, max(h.y, a.y) + 60)
            else -> V((h.x + a.x) / 2, min(h.y, a.y) - 60)
        }
        j["KN_$s"] = ik(h, a, 40f, 39f, hint); j["AN_$s"] = a; j["TOE_$s"] = t
    }
    if (ex.hipBar) hipBar(j)
    return j
}

private fun hipBar(j: Joints) {
    val u = upOf(j); val f = fwdOf(u)
    val b = j.g("HIP_C") + f * 10f + u * 2f; val o = u * -6f
    j["_BAR"] = b
    for (s in SIDES) { j["EL_$s"] = ik(j.g("SH_$s"), b - o, 27f, 25f, j.g("SH_$s") + f * 40f + u * 10f); j["WR_$s"] = b - o }
}

/** Dambıllar bacağın önüne değerek kayar: hedef el konumu bacak çizgisi boyunca ilerler. */
private fun legPt(j: Joints, t: Float): V {
    val h = j.g("HIP_L"); val k = j.g("KN_L"); val a = j.g("AN_L"); val toe = nrm(j.g("TOE_L") - a)
    val s0 = if (t <= 1) h else k; val s1 = if (t <= 1) k else a
    val w0 = if (t <= 1) 8f else 5.5f; val w1 = if (t <= 1) 5.5f else 3f
    val f = if (t <= 1) t else t - 1
    val d = nrm(s1 - s0); var n = perp(d); if (dot(n, toe) < 0) n = n * -1f
    val c = s0 + (s1 - s0) * f
    return c + n * (w0 + (w1 - w0) * f + 1.5f)
}

/** Eller başın arkasında (mekik). */
private fun handsHead(j: Joints): Joints {
    val o = off(j); val u = nrm(j.g("HEAD") - j.g("NECK")); val f = fwdOf(u)
    val t = j.g("HEAD") + f * -8.5f + u * -1f - o
    for (s in SIDES) { j["EL_$s"] = ik(j.g("SH_$s"), t, 27f, 25f, j.g("HEAD") + f * 14f); j["WR_$s"] = t }
    return j
}

private fun slide(ex: FigEx, to: Float, j: Joints, p: Float): Joints {
    val t0 = ex.t0 ?: run {
        val j0 = joints0(ex, 0f); val w = j0.g("WR_L") + off(j0); val h = j0.g("HIP_L"); val k = j0.g("KN_L"); val d = k - h
        (dot(w - h, d) / dot(d, d)).coerceIn(0f, 1f)
    }.also { ex.t0 = it }
    val t = legPt(j, lerp(t0, to, p)) - off(j)
    for (s in SIDES) { j["EL_$s"] = ik(j.g("SH_$s"), t, 27f, 25f, j.g("SH_$s") + nrm(j.g("HIP_C") - j.g("NECK")) * -30f); j["WR_$s"] = t }
    return j
}

/** Tüm döngüdeki eklemlerin kapsadığı alan (kadraj için). */
internal fun bounds0(ex: FigEx): FloatArray {
    var x0 = 1e9f; var y0 = 1e9f; var x1 = -1e9f; var y1 = -1e9f
    for (i in 0..20) for ((k, v) in joints(ex, i / 20f)) {
        if (k.startsWith("_")) continue
        x0 = min(x0, v.x); y0 = min(y0, v.y); x1 = max(x1, v.x); y1 = max(y1, v.y)
    }
    return floatArrayOf(x0 - 16, y0 - 16, x1 + 16, y1 + 8)
}
