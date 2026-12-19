package ua.syt0r.kanji.core

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

enum class DesktopMigrationItem {
    Database,
    Preferences,
    Backups,
    SyncSafetyBackups
}

data class DesktopMigrationPlan(
    val legacyDir: File,
    val targetDir: File,
    val items: List<DesktopMigrationItem>
)

object DesktopDataMigration {

    const val USER_DB_FILE_NAME = "user_data.sqlite"
    const val PREFERENCES_FILE_NAME = "user.preferences_pb"
    const val BACKUPS_DIR_NAME = "backups"
    const val SYNC_SAFETY_BACKUPS_DIR_NAME = "sync_safety_backups"

    private val SQLITE_SIDECAR_SUFFIXES = listOf("-wal", "-shm", "-journal")

    fun inspectMigration(
        legacyDir: File = getLegacyKanjiDojoDataDirectory(),
        targetDir: File = getUserDataDirectory()
    ): DesktopMigrationPlan? {
        if (targetDir.exists()) return null
        if (!legacyDir.exists() || !legacyDir.isDirectory) return null
        if (sameCanonicalPath(legacyDir, targetDir)) return null

        val items = buildList {
            if (File(legacyDir, USER_DB_FILE_NAME).isFile) {
                add(DesktopMigrationItem.Database)
            }
            if (File(legacyDir, PREFERENCES_FILE_NAME).isFile) {
                add(DesktopMigrationItem.Preferences)
            }
            if (hasDirectoryContent(File(legacyDir, BACKUPS_DIR_NAME))) {
                add(DesktopMigrationItem.Backups)
            }
            if (hasDirectoryContent(File(legacyDir, SYNC_SAFETY_BACKUPS_DIR_NAME))) {
                add(DesktopMigrationItem.SyncSafetyBackups)
            }
        }

        if (items.isEmpty()) return null

        return DesktopMigrationPlan(
            legacyDir = legacyDir,
            targetDir = targetDir,
            items = items
        )
    }

    /**
     * Copies migratable data from the legacy Kanji Dojo directory to the Eiji directory.
     * Never moves, modifies, or deletes any files in [DesktopMigrationPlan.legacyDir].
     */
    fun copyLegacyData(plan: DesktopMigrationPlan) {
        if (sameCanonicalPath(plan.legacyDir, plan.targetDir)) return
        if (!plan.targetDir.exists() && !plan.targetDir.mkdirs()) {
            throw IllegalStateException("Could not create Eiji data directory: ${plan.targetDir.absolutePath}")
        }

        for (item in plan.items) {
            when (item) {
                DesktopMigrationItem.Database -> {
                    copyFileIfExists(
                        source = File(plan.legacyDir, USER_DB_FILE_NAME),
                        destination = File(plan.targetDir, USER_DB_FILE_NAME)
                    )
                    SQLITE_SIDECAR_SUFFIXES.forEach { suffix ->
                        copyFileIfExists(
                            source = File(plan.legacyDir, "$USER_DB_FILE_NAME$suffix"),
                            destination = File(plan.targetDir, "$USER_DB_FILE_NAME$suffix")
                        )
                    }
                }

                DesktopMigrationItem.Preferences -> {
                    copyFileIfExists(
                        source = File(plan.legacyDir, PREFERENCES_FILE_NAME),
                        destination = File(plan.targetDir, PREFERENCES_FILE_NAME)
                    )
                }

                DesktopMigrationItem.Backups -> {
                    copyDirectoryRecursively(
                        sourceDir = File(plan.legacyDir, BACKUPS_DIR_NAME),
                        targetDir = File(plan.targetDir, BACKUPS_DIR_NAME)
                    )
                }

                DesktopMigrationItem.SyncSafetyBackups -> {
                    copyDirectoryRecursively(
                        sourceDir = File(plan.legacyDir, SYNC_SAFETY_BACKUPS_DIR_NAME),
                        targetDir = File(plan.targetDir, SYNC_SAFETY_BACKUPS_DIR_NAME)
                    )
                }
            }
        }
    }

    /**
     * Marks the Eiji data folder as initialized without copying anything from the legacy folder.
     */
    fun skipMigration(targetDir: File = getUserDataDirectory()) {
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
    }

    private fun hasDirectoryContent(dir: File): Boolean {
        if (!dir.exists() || !dir.isDirectory) return false
        return dir.listFiles()?.isNotEmpty() == true
    }

    private fun copyFileIfExists(source: File, destination: File) {
        if (!source.isFile) return
        destination.parentFile?.mkdirs()
        Files.copy(
            source.toPath(),
            destination.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.COPY_ATTRIBUTES
        )
    }

    private fun copyDirectoryRecursively(sourceDir: File, targetDir: File) {
        if (!sourceDir.exists() || !sourceDir.isDirectory) return
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
        sourceDir.listFiles().orEmpty().forEach { child ->
            val targetChild = File(targetDir, child.name)
            when {
                Files.isSymbolicLink(child.toPath()) -> Unit
                child.isDirectory -> copyDirectoryRecursively(child, targetChild)
                child.isFile -> copyFileIfExists(child, targetChild)
            }
        }
    }

    private fun sameCanonicalPath(a: File, b: File): Boolean {
        return runCatching { a.canonicalFile == b.canonicalFile }.getOrDefault(false)
    }

}
