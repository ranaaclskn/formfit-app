package com.ranaaclskn.formfit

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ranaaclskn.formfit.data.AndroidContext
import com.ranaaclskn.formfit.data.SettingsRepository
import java.util.Calendar

/** Hatırlatma zamanı gelince bildirimi gösterir; telefon yeniden başlarsa hatırlatmayı tekrar kurar. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AndroidContext.app = context.applicationContext
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            SettingsRepository.load()
            val s = SettingsRepository.settings.value
            if (s.reminderEnabled) Reminders.schedule(context, s.reminderHour, s.reminderMinute)
            return
        }
        Reminders.show(context)
    }
}

object Reminders {
    private const val CHANNEL = "workout_reminder"
    private const val REQUEST = 4201

    private fun pending(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, REQUEST, Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun schedule(context: Context, hour: Int, minute: Int) {
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val alarms = context.getSystemService(AlarmManager::class.java)
        // Pil dostu olması için "yaklaşık" günlük alarm; birkaç dakika kayabilir
        alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.timeInMillis, AlarmManager.INTERVAL_DAY, pending(context))
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(pending(context))
    }

    fun show(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Antrenman hatırlatıcısı", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Antrenman zamanı 💪")
            .setContentText("Bugünkü antrenmanını yap, serini sürdür.")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { manager.notify(REQUEST, notification) }
    }
}
