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
                    timestampMillis = SyncSafetyBackupRetention.parseTimestamp(file.name)
                        ?: file.lastModified(),
                    sizeBytes = file.length()
                )
            }
            .sortedWith(
                compareByDescending<SyncSafetyBackupEntry> { it.timestampMillis }
                    .thenByDescending { it.fileName }
            )
    }

    override fun deleteBackup(entry: SyncSafetyBackupEntry): Boolean {
        val dir = backupsDir()
        if (entry.fileName.contains('/') || entry.fileName.contains('\\')) return false
        val file = File(dir, entry.fileName)
        return file.parentFile == dir && file.exists() && file.isFile && file.delete()
    }

    override fun deleteBackups(entries: List<SyncSafetyBackupEntry>): Int {
        return entries.count { deleteBackup(it) }
    }

    override fun pruneBackups(maxToKeep: Int): Int {
        val toDelete = SyncSafetyBackupRetention.selectBackupsToDelete(
            backups = listBackups(),
            maxToKeep = maxToKeep
        )
        return deleteBackups(toDelete)
    }

}
