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

    private fun backupsDir(): File = File(context.filesDir, "sync_safety_backups")

    override fun invoke(): PlatformFile {
        val dir = backupsDir().apply { mkdirs() }
        pruneOldBackups(dir)
        val file = File(dir, "pre_sync_${System.currentTimeMillis()}.zip")
        return PlatformFile(file.toUri())
    }

    override fun listBackups(): List<SyncSafetyBackupEntry> {
        val dir = backupsDir()
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        return dir.listFiles { file -> file.isFile && file.name.endsWith(".zip") }
            .orEmpty()
            .map { file ->
                SyncSafetyBackupEntry(
                    file = PlatformFile(file.toUri()),
                    fileName = file.name,
                    timestampMillis = parseSafetyBackupTimestamp(file.name) ?: file.lastModified(),
                    sizeBytes = file.length()
                )
            }
            .sortedByDescending { it.timestampMillis }
    }

    private fun pruneOldBackups(dir: File) {
        dir.listFiles { file -> file.isFile && file.name.endsWith(".zip") }
            ?.sortedByDescending { it.lastModified() }
            ?.drop(MAX_SAFETY_BACKUPS - 1)
            ?.forEach { it.delete() }
    }

    private fun parseSafetyBackupTimestamp(fileName: String): Long? {
        return fileName
            .removePrefix("pre_sync_")
            .removeSuffix(".zip")
            .toLongOrNull()
    }

    private companion object {
        const val MAX_SAFETY_BACKUPS = 10
    }

}
