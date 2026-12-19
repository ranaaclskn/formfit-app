package com.ranaaclskn.formfit.data

import java.util.TimeZone

actual fun localDayNumber(epochMillis: Long): Long =
    Math.floorDiv(epochMillis + TimeZone.getDefault().getOffset(epochMillis), 86_400_000L)
