package ua.syt0r.kanji.core.sync

import android.content.Context
import androidx.core.net.toUri
import ua.syt0r.kanji.core.file.PlatformFile
import java.io.File

class AndroidSyncBackupFileProvider(
    private val context: Context
) : SyncBackupFileProvider {

    override fun invoke(): PlatformFile = PlatformFile(
        File(context.cacheDir, "sync_backup.zip").toUri()
    )

}

class AndroidSyncSafetyBackupFileProvider(
    private val context: Context
) : SyncSafetyBackupFileProvider {

    override fun invoke(): PlatformFile {
        val dir = File(context.filesDir, "sync_safety_backups").apply { mkdirs() }
        pruneOldBackups(dir)
        val file = File(dir, "pre_sync_${System.currentTimeMillis()}.zip")
        return PlatformFile(file.toUri())
    }

    private fun pruneOldBackups(dir: File) {
        dir.listFiles { file -> file.isFile && file.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() }
            ?.drop(MAX_SAFETY_BACKUPS - 1)
            ?.forEach { it.delete() }
    }

    private companion object {
        const val MAX_SAFETY_BACKUPS = 3
    }

}
