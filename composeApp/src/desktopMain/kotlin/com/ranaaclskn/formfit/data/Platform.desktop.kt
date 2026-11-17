package com.ranaaclskn.formfit.data

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Veriler kullanıcının ev klasöründe ~/.formfit altında tutulur. */
private val dir: File = File(System.getProperty("user.home"), ".formfit").apply { mkdirs() }

actual fun readAppFile(name: String): String? = File(dir, name).takeIf { it.exists() }?.readText()

actual fun writeAppFile(name: String, content: String) {
    val tmp = File(dir, "$name.tmp")
    tmp.writeText(content)
    tmp.renameTo(File(dir, name))
}

actual fun nowMillis(): Long = System.currentTimeMillis()

actual fun formatDateTime(epochMillis: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale.forLanguageTag("tr")).format(Date(epochMillis))
