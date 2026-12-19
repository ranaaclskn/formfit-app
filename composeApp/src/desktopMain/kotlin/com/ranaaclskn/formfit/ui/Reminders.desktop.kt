package com.ranaaclskn.formfit.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/** Bilgisayar sürümünde bildirim yok; hatırlatma sadece telefonda çalışır. */
@Composable
actual fun rememberReminderController(): ReminderController = remember {
    object : ReminderController {
        override fun enable(hour: Int, minute: Int, onResult: (Boolean) -> Unit) = onResult(false)
        override fun disable() = Unit
    }
}
