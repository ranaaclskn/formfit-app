package com.ranaaclskn.formfit.data

/** Uygulamanın kendi klasöründeki bir dosyayı okur; yoksa null. */
expect fun readAppFile(name: String): String?

/** Dosyayı güvenli şekilde (önce geçici dosyaya) yazar. */
expect fun writeAppFile(name: String, content: String)

expect fun nowMillis(): Long

/** Ör. "3 Kas 2026, 18:42" */
expect fun formatDateTime(epochMillis: Long): String

/** Bozuk/okunamayan veri dosyasının yedeğinin adı, ör. "history.json.okunamadi-1700000000000". */
internal fun unreadableCopyName(name: String, epochMillis: Long): String = "$name.okunamadi-$epochMillis"

/** Okunamayan dosyanın içeriğini ayrı bir dosyaya kopyalar; asıl dosya sonra güvenle yeniden yazılabilir. */
internal fun preserveUnreadableFile(name: String, content: String) {
    if (content.isBlank()) return
    runCatching { writeAppFile(unreadableCopyName(name, nowMillis()), content) }
}
