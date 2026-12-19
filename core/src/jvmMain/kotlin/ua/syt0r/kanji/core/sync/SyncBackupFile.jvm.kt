package ua.syt0r.kanji.core.sync

import ua.syt0r.kanji.core.file.PlatformFile
import ua.syt0r.kanji.core.getUserDataDirectory
import java.io.File

class JvmSyncBackupFileProvider : SyncBackupFileProvider {
    override fun invoke() = PlatformFile(
        javaFile = File(getUserDataDirectory(), "sync_backup.zip")
    )
}

class JvmSyncSafetyBackupFileProvider(
    private val dataDirectoryProvider: () -> File = { getUserDataDirectory() }
) : SyncSafetyBackupFileProvider {

    private fun backupsDir(): File = File(dataDirectoryProvider(), "sync_safety_backups")

    override fun invoke(): PlatformFile {
        val dir = backupsDir().apply { mkdirs() }
        pruneOldBackups(dir)
        val file = File(dir, "pre_sync_${System.currentTimeMillis()}.zip")
        return PlatformFile(javaFile = file)
    }

    override fun listBackups(): List<SyncSafetyBackupEntry> {
        val dir = backupsDir()
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        return dir.listFiles { file -> file.isFile && file.name.endsWith(".zip") }
            .orEmpty()
            .map { file ->
                SyncSafetyBackupEntry(
                    file = PlatformFile(javaFile = file),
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
