package ua.syt0r.kanji.core.sync

import ua.syt0r.kanji.core.file.PlatformFile

data class SyncSafetyBackupEntry(
    val file: PlatformFile,
    val fileName: String,
    val timestampMillis: Long,
    val sizeBytes: Long
)

interface SyncBackupFileProvider {
    operator fun invoke(): PlatformFile
}

interface SyncSafetyBackupFileProvider {
    operator fun invoke(): PlatformFile
    fun listBackups(): List<SyncSafetyBackupEntry>
    fun deleteBackup(entry: SyncSafetyBackupEntry): Boolean
    fun deleteBackups(entries: List<SyncSafetyBackupEntry>): Int
    fun pruneBackups(maxToKeep: Int): Int
}

object SyncSafetyBackupRetention {
    const val DEFAULT_LIMIT = 5
    val LIMIT_OPTIONS = listOf(3, 5, 10)
    const val KEEP_NEWEST_BULK_COUNT = 3

    fun normalizeLimit(limit: Int): Int {
        return if (limit in LIMIT_OPTIONS) limit else DEFAULT_LIMIT
    }

    fun selectBackupsToDelete(
        backups: List<SyncSafetyBackupEntry>,
        maxToKeep: Int
    ): List<SyncSafetyBackupEntry> {
        val effectiveKeep = maxToKeep.coerceAtLeast(1)
        val sortedNewestFirst = backups.sortedWith(
            compareByDescending<SyncSafetyBackupEntry> { it.timestampMillis }
                .thenByDescending { it.fileName }
        )
        return sortedNewestFirst.drop(effectiveKeep)
    }

    fun parseTimestamp(fileName: String): Long? {
        return fileName
            .removePrefix("pre_sync_")
            .removeSuffix(".zip")
            .toLongOrNull()
    }
}
