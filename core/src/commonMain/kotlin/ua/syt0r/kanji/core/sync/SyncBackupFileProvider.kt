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
}
