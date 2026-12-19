package com.ranaaclskn.formfit.data

import com.ranaaclskn.formfit.model.Exercise
import com.ranaaclskn.formfit.model.Gear

/** Ağırlık artış adımı: salonlardaki en küçük plaka çifti 2,5 kg. */
const val WEIGHT_STEP = 2.5f

/** Bu hareket ağırlıkla mı yapılıyor? Vücut ağırlığı hareketlerinde kilo sorulmaz. */
val Exercise.usesWeight: Boolean get() = gear != Gear.BODYWEIGHT

/** Hiç kayıt yokken önerilen başlangıç ağırlığı. */
fun defaultWeight(exercise: Exercise): Float = when (exercise.gear) {
    Gear.DUMBBELL -> 5f
    Gear.CABLE -> 10f
    Gear.BARBELL, Gear.MACHINE -> 20f
    Gear.BODYWEIGHT -> 0f
}

/** Bu harekette en son kullanılan ağırlık; böylece bir sonraki sette hazır gelir. */
fun lastWeightFor(sessions: List<WorkoutSession>, exerciseId: String): Float? =
    sessions.filter { it.exerciseId == exerciseId && it.weightKg != null }.maxByOrNull { it.startedAt }?.weightKg

/** "60 kg", "62,5 kg" */
fun formatKg(kg: Float): String {
    val whole = kg.toInt()
    return if (kg == whole.toFloat()) "$whole kg" else "$whole,${((kg - whole) * 10).toInt()} kg"
}

/** Setin hacmi: ağırlık × tekrar. */
fun volumeKg(session: WorkoutSession): Float = (session.weightKg ?: 0f) * session.reps.size
