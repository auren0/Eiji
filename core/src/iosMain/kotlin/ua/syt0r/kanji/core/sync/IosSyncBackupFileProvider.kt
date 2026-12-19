package ua.syt0r.kanji.core.sync

import ua.syt0r.kanji.core.file.PlatformFile
import ua.syt0r.kanji.core.getPrivateAppDataDirPath

class IosSyncBackupFileProvider : SyncBackupFileProvider {
    override fun invoke(): PlatformFile = PlatformFile(
        getPrivateAppDataDirPath() + "sync_backup.zip"
    )
}

class IosSyncSafetyBackupFileProvider : SyncSafetyBackupFileProvider {
    override fun invoke(): PlatformFile = PlatformFile(
        getPrivateAppDataDirPath() + "pre_sync_backup.zip"
    )

    override fun listBackups(): List<SyncSafetyBackupEntry> = emptyList()
    override fun deleteBackup(entry: SyncSafetyBackupEntry): Boolean = false
    override fun deleteBackups(entries: List<SyncSafetyBackupEntry>): Int = 0
    override fun pruneBackups(maxToKeep: Int): Int = 0
}
