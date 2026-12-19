package com.ranaaclskn.formfit.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private const val REMINDER_ID = "formfit.workout.reminder"

@Composable
actual fun rememberReminderController(): ReminderController = remember {
    object : ReminderController {
        private val center = UNUserNotificationCenter.currentNotificationCenter()

        override fun enable(hour: Int, minute: Int, onResult: (Boolean) -> Unit) {
            center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { granted, _ ->
                if (granted) {
                    center.removePendingNotificationRequestsWithIdentifiers(listOf(REMINDER_ID))
                    val content = UNMutableNotificationContent().apply {
                        setTitle("Antrenman zamanı 💪")
                        setBody("Bugünkü antrenmanını yap, serini sürdür.")
                    }
                    val time = NSDateComponents().apply {
                        setHour(hour.toLong())
                        setMinute(minute.toLong())
                    }
                    val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(time, repeats = true)
                    center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(REMINDER_ID, content, trigger), null)
                }
                dispatch_async(dispatch_get_main_queue()) { onResult(granted) }
            }
        }

        override fun disable() = center.removePendingNotificationRequestsWithIdentifiers(listOf(REMINDER_ID))
    }
}
