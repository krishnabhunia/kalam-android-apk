package com.krishna.kalam.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.krishna.kalam.core.Logger
import com.krishna.kalam.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Design kalam-1.24.2.D1 (GC3): clocks moved to the Global Clock app. Kalam keeps only
 * "Back up clocks" so clocks still stored here can be carried across; restore was removed
 * because Kalam no longer shows clocks.
 */
@Composable
fun ClockBackupControls(f: Fonts, expanded: Boolean, onToggle: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                val data = ClockBackup.encode(Prefs.clockArchive(ctx))
                withContext(Dispatchers.IO) {
                    val stream = ctx.contentResolver.openOutputStream(uri, "wt")
                        ?: error("Cannot open backup file")
                    stream.use { it.write(data.toByteArray(Charsets.UTF_8)) }
                }
                message = "Clock backup saved. Open Global Clock and choose Restore clocks, then pick this file."
                Logger.e("ClockBackup", "clock backup saved")
            } catch (t: Exception) {
                if (t is CancellationException) throw t
                Logger.e("ClockBackup", "backup failed", t)
                message = "Backup could not be saved. Try again."
            } finally { busy = false }
        } else Logger.e("ClockBackup", "backup picker cancelled")
    }
    GroupBox("Clock backup", f, expanded, onToggle) {
        Text(ClockMove.CAPTION, fontSize = f.data, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(enabled = !busy, onClick = { export.launch(ClockMove.FILE_NAME) }) {
            Text("Back up clocks", fontSize = f.data)
        }
        Text("Includes clock names, locations, aliases, order and grouping.",
            fontSize = f.data, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
    message?.let { text -> AlertDialog(onDismissRequest = { message = null }, text = { Text(text) },
        confirmButton = { TextButton(onClick = { message = null }) { Text("OK") } }) }
}

/** Fixed wording and file name for moving clocks to Global Clock (unit-tested). */
object ClockMove {
    const val FILE_NAME = "Kalam_clocks_backup.json"
    const val CAPTION = "Clocks have moved to the Global Clock app. Save your Kalam clocks to a file, then restore that file in Global Clock."
}
