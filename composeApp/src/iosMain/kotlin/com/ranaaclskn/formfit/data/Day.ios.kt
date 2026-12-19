package com.ranaaclskn.formfit.data

import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.localTimeZone

actual fun localDayNumber(epochMillis: Long): Long {
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0)
    val offset = NSTimeZone.localTimeZone.secondsFromGMTForDate(date) * 1000L
    val t = epochMillis + offset
    return if (t >= 0) t / 86_400_000L else (t - 86_399_999L) / 86_400_000L
}
