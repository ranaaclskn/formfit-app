package com.ranaaclskn.formfit

import com.ranaaclskn.formfit.data.FREE_DAILY_EXERCISES
import com.ranaaclskn.formfit.data.LocalOwner
import com.ranaaclskn.formfit.data.canOpenFree
import com.ranaaclskn.formfit.data.keepLocalOnSignIn
import com.ranaaclskn.formfit.data.parseOwner
import com.ranaaclskn.formfit.data.turkeyDay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccountLogicTest {
    @Test
    fun turkeyDayUsesUtcPlus3() {
        // 2026-12-14 20:59:59 UTC = 23:59:59 Türkiye
        assertEquals("2026-12-14", turkeyDay(1_797_281_999_000L))
        // 2026-12-14 21:00:00 UTC = 15 Aralık 00:00 Türkiye: yeni gün
        assertEquals("2026-12-15", turkeyDay(1_797_282_000_000L))
        assertEquals("1970-01-01", turkeyDay(0L))
        // Artık yıl
        assertEquals("2028-02-29", turkeyDay(1_835_384_400_000L))
    }

    @Test
    fun freeLimitCountsDistinctExercises() {
        assertEquals(3, FREE_DAILY_EXERCISES)
        assertTrue(canOpenFree(emptyList(), "squat"))
        assertTrue(canOpenFree(listOf("squat", "lunge"), "pushup"))
        assertFalse(canOpenFree(listOf("squat", "lunge", "pushup"), "plank"))
        // Bugün açılan hareket tekrar tekrar çalışılabilir
        assertTrue(canOpenFree(listOf("squat", "lunge", "pushup"), "squat"))
    }

    @Test
    fun localDataOwnership() {
        assertEquals(LocalOwner.Unclaimed, parseOwner(null))
        assertEquals(LocalOwner.Cleared, parseOwner("-"))
        assertEquals(LocalOwner.Account("abc"), parseOwner("abc\n"))
        // 1.0'dan kalan veri ilk giren hesaba aktarılır
        assertTrue(keepLocalOnSignIn(LocalOwner.Unclaimed, "u1"))
        // Aynı hesap: telefondaki çevrimdışı kayıtlar korunur
        assertTrue(keepLocalOnSignIn(LocalOwner.Account("u1"), "u1"))
        // Başka hesap ya da çıkış sonrası: başkasının verisi yeni hesaba karışmaz
        assertFalse(keepLocalOnSignIn(LocalOwner.Account("u1"), "u2"))
        assertFalse(keepLocalOnSignIn(LocalOwner.Cleared, "u1"))
    }
}
