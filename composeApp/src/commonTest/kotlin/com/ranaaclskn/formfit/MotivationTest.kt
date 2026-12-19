package com.ranaaclskn.formfit

import com.ranaaclskn.formfit.data.RepRecord
import com.ranaaclskn.formfit.data.WorkoutSession
import com.ranaaclskn.formfit.data.badges
import com.ranaaclskn.formfit.data.bestStreak
import com.ranaaclskn.formfit.data.currentStreak
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MotivationTest {
    @Test
    fun streakCountsConsecutiveDaysUpToTodayOrYesterday() {
        val days = setOf(10L, 11L, 12L, 14L, 15L)
        assertEquals(2, currentStreak(days, today = 15))
        assertEquals(2, currentStreak(days, today = 16)) // bugün henüz yapılmadı, seri sürüyor
        assertEquals(0, currentStreak(days, today = 17)) // dün de yapılmadı: seri bozuldu
        assertEquals(3, bestStreak(days))
        assertEquals(0, bestStreak(emptySet()))
    }

    @Test
    fun badgesFollowHistory() {
        fun s(day: Long, ex: String, ok: Int, bad: Int) = WorkoutSession(
            "s$day$ex", ex, ex, day, 1000,
            List(ok) { RepRecord(it, true, durationMs = 1) } + List(bad) { RepRecord(it, false, listOf("x"), 1) },
        )
        val sessions = listOf(s(1, "squat", 8, 0), s(2, "pushup", 5, 2), s(3, "lunge", 4, 1))
        val b = badges(sessions) { it } // test: zaman damgası zaten gün numarası
        fun byId(id: String) = b.first { it.id == id }
        assertTrue(byId("first").earned)
        assertTrue(byId("perfect").earned)
        assertTrue(byId("streak3").earned)
        assertFalse(byId("ten").earned)
        assertEquals("3/10", byId("ten").progressText)
        assertEquals("17/100", byId("reps100").progressText)
    }
}
