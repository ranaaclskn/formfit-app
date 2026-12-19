package com.ranaaclskn.formfit.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.ranaaclskn.formfit.Reminders

@Composable
actual fun rememberReminderController(): ReminderController {
    val context = LocalContext.current
    val pending = remember { arrayOfNulls<() -> Unit>(1) }
    val result = remember { arrayOfNulls<(Boolean) -> Unit>(1) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) pending[0]?.invoke()
        result[0]?.invoke(granted)
    }
    return remember {
        object : ReminderController {
            override fun enable(hour: Int, minute: Int, onResult: (Boolean) -> Unit) {
                val schedule = { Reminders.schedule(context, hour, minute) }
                val needsPermission = Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    pending[0] = schedule
                    result[0] = onResult
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    schedule()
                    onResult(true)
                }
            }

            override fun disable() = Reminders.cancel(context)
        }
    }
}
