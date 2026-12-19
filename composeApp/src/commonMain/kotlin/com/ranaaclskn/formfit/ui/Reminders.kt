package com.ranaaclskn.formfit.ui

import androidx.compose.runtime.Composable

/** Günlük antrenman hatırlatma bildirimi. */
interface ReminderController {
    /** Bildirim izni ister ve her gün [hour]:[minute]'te hatırlatma kurar; sonuç izin verilip verilmediğidir. */
    fun enable(hour: Int, minute: Int, onResult: (Boolean) -> Unit)
    fun disable()
}

@Composable
expect fun rememberReminderController(): ReminderController
