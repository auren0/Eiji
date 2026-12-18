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

    override fun invoke(): PlatformFile {
        val dir = File(dataDirectoryProvider(), "sync_safety_backups").apply { mkdirs() }
        pruneOldBackups(dir)
        val file = File(dir, "pre_sync_${System.currentTimeMillis()}.zip")
        return PlatformFile(javaFile = file)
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
