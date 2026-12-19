package com.ranaaclskn.formfit.analysis

import com.ranaaclskn.formfit.model.CameraAngle
import com.ranaaclskn.formfit.model.Lm
import com.ranaaclskn.formfit.model.PoseFrame

/** Kameranın doğru yerleştirilip yerleştirilmediği: tüm vücut kadrajda mı, açı doğru mu. */
data class Placement(
    val bodyVisible: Boolean,
    /** Açı doğru mu; vücut görünmüyorsa ölçülemez (null). */
    val angleOk: Boolean?,
    val message: String,
    /** Kişi kadrajda yeterince büyük mü; uzaktaki küçük bir vücutta takip zayıflar. */
    val distanceOk: Boolean? = null,
) {
    val ok: Boolean get() = bodyVisible && angleOk == true && distanceOk != false
}

/** Vücudun kadrajın en az bu kadarını kaplaması gerekir (boy ya da en). */
const val MIN_BODY_SPAN = 0.35f

private const val EDGE = 0.02f

private fun PoseFrame.inFrame(i: Int): Boolean {
    val l = this[i]
    return l.visibility >= MIN_VISIBILITY && l.x in EDGE..(1 - EDGE) && l.y in EDGE..(1 - EDGE)
}

/**
 * Antrenmana başlamadan önce kamera yerleşimini kontrol eder. Yanlış açıdan ya da vücut
 * kesik çekim, hatalı sayımın en sık sebebidir.
 */
fun checkPlacement(frame: PoseFrame?, angle: CameraAngle): Placement {
    if (frame == null) return Placement(false, null, "Seni göremiyorum, kameranın karşısına geç")
    val left = listOf(Lm.LEFT_SHOULDER, Lm.LEFT_HIP, Lm.LEFT_KNEE, Lm.LEFT_ANKLE).all { frame.inFrame(it) }
    val right = listOf(Lm.RIGHT_SHOULDER, Lm.RIGHT_HIP, Lm.RIGHT_KNEE, Lm.RIGHT_ANKLE).all { frame.inFrame(it) }
    // Yandan çekimde arkada kalan taraf görünmeyebilir; önden çekimde iki taraf da görünmeli
    val body = if (angle == CameraAngle.FRONT) left && right else left || right
    if (!body) return Placement(false, null, "Tüm vücudun kadrajda olsun, biraz uzaklaş")
    // Mesafe: vücudun kapladığı alan (ayakta boy, yatarken en)
    val pts = Lm.BODY_POINTS.filter { frame[it].visibility >= MIN_VISIBILITY }.map { frame[it] }
    val span = maxOf(pts.maxOf { it.y } - pts.minOf { it.y }, pts.maxOf { it.x } - pts.minOf { it.x })
    if (span < MIN_BODY_SPAN) {
        return Placement(true, null, "Biraz yaklaş, vücudun kadrajda küçük kalıyor", distanceOk = false)
    }
    val front = frame.isFrontView()
    val angleOk = if (angle == CameraAngle.FRONT) front else !front
    if (!angleOk) {
        return Placement(true, false, if (angle == CameraAngle.FRONT) "Kameraya önden dön" else "Kameraya yan dön", distanceOk = true)
    }
    return Placement(true, true, "Harika, kadraj, mesafe ve açı doğru", distanceOk = true)
}
