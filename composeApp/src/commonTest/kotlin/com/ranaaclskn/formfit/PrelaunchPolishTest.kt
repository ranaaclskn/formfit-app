package com.ranaaclskn.formfit

import com.ranaaclskn.formfit.data.unreadableCopyName
import com.ranaaclskn.formfit.ui.formatSeconds
import kotlin.test.Test
import kotlin.test.assertEquals

class PrelaunchPolishTest {
    @Test
    fun secondsUseTurkishDecimalComma() {
        assertEquals("1,2", formatSeconds(1234))
        assertEquals("0,0", formatSeconds(0))
        assertEquals("2,0", formatSeconds(1960))
        assertEquals("10,5", formatSeconds(10_500))
        assertEquals("0,0", formatSeconds(-5))
    }

    @Test
    fun unreadableCopyKeepsOriginalName() {
        assertEquals("history.json.okunamadi-42", unreadableCopyName("history.json", 42))
    }
}
