package com.ranaaclskn.formfit.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberBackupLauncher(onExported: (Boolean) -> Unit, onImported: (String?) -> Unit): BackupLauncher {
    val exported by rememberUpdatedState(onExported)
    val imported by rememberUpdatedState(onImported)
    return remember {
        object : BackupLauncher {
            override fun export(fileName: String, content: String) {
                val dialog = FileDialog(null as Frame?, "Yedeği kaydet", FileDialog.SAVE).apply { file = fileName; isVisible = true }
                val name = dialog.file ?: return
                exported(runCatching { File(dialog.directory, name).writeText(content) }.isSuccess)
            }

            override fun import() {
                val dialog = FileDialog(null as Frame?, "Yedek dosyası seç", FileDialog.LOAD).apply { isVisible = true }
                val name = dialog.file ?: return
                imported(runCatching { File(dialog.directory, name).readText() }.getOrNull())
            }
        }
    }
}
