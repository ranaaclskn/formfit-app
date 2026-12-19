package com.ranaaclskn.formfit

import com.ranaaclskn.formfit.data.RepRecord
import com.ranaaclskn.formfit.data.WorkoutSession
import com.ranaaclskn.formfit.data.defaultWeight
import com.ranaaclskn.formfit.data.exerciseProgress
import com.ranaaclskn.formfit.data.formatKg
import com.ranaaclskn.formfit.data.lastWeightFor
import com.ranaaclskn.formfit.data.usesWeight
import com.ranaaclskn.formfit.data.volumeKg
import com.ranaaclskn.formfit.model.exerciseById
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeightTest {
    private fun s(id: String, ex: String, at: Long, kg: Float?, reps: Int = 8) =
        WorkoutSession(id, ex, ex, at, 1000, List(reps) { RepRecord(it, true, durationMs = 1) }, weightKg = kg)

    @Test
    fun lastUsedWeightIsRemembered() {
        val sessions = listOf(s("a", "bench-press", 1, 50f), s("b", "bench-press", 3, 60f), s("c", "bench-press", 2, 55f), s("d", "squat", 4, null))
        assertEquals(60f, lastWeightFor(sessions, "bench-press"))
        assertNull(lastWeightFor(sessions, "squat"))
    }

    @Test
    fun weightFormattingAndVolume() {
        assertEquals("60 kg", formatKg(60f))
        assertEquals("62,5 kg", formatKg(62.5f))
        assertEquals(480f, volumeKg(s("a", "bench-press", 1, 60f, reps = 8)))
    }

    @Test
    fun onlyEquipmentExercisesAskForWeight() {
        assertTrue(exerciseById("bench-press")!!.usesWeight)
        assertFalse(exerciseById("pushup")!!.usesWeight)
        assertEquals(20f, defaultWeight(exerciseById("bench-press")!!))
        assertEquals(5f, defaultWeight(exerciseById("biceps-curl")!!))
    }

    @Test
    fun progressTracksMaxWeight() {
        val p = exerciseProgress(listOf(s("a", "bench-press", 1, 50f), s("b", "bench-press", 2, 57.5f)), "bench-press")
        assertEquals(57.5f, p.maxWeight)
        assertTrue(p.hasWeights)
    }
}
