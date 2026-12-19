import ua.syt0r.kanji.core.DesktopDataMigration
import ua.syt0r.kanji.core.DesktopMigrationItem
import ua.syt0r.kanji.core.getLegacyKanjiDojoDataDirectory
import ua.syt0r.kanji.core.getUserDataDirectory
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopDataMigrationTest {

    @Test
    fun `getUserDataDirectory returns Eiji paths per OS`() {
        val winDir = getUserDataDirectory(osName = "Windows 11", userDir = "C:/Users/tester")
        assertEquals(File("C:/Users/tester", "AppData/Local/Eiji"), winDir)

        val linuxDir = getUserDataDirectory(osName = "Linux", userDir = "/home/tester")
        assertEquals(File("/home/tester", ".local/share/eiji"), linuxDir)

        val macDir = getUserDataDirectory(osName = "Mac OS X", userDir = "/Users/tester")
        assertEquals(File("/Users/tester", "Library/Application Support/Eiji"), macDir)

        val fallbackDir = getUserDataDirectory(osName = "UnknownOS", userDir = "/tmp")
        assertEquals(File("EijiData"), fallbackDir)
    }

    @Test
    fun `getLegacyKanjiDojoDataDirectory returns original Kanji Dojo paths per OS`() {
        val winDir = getLegacyKanjiDojoDataDirectory(osName = "Windows 11", userDir = "C:/Users/tester")
        assertEquals(File("C:/Users/tester", "AppData/Local/Kanji Dojo"), winDir)

        val linuxDir = getLegacyKanjiDojoDataDirectory(osName = "Linux", userDir = "/home/tester")
        assertEquals(File("/home/tester", ".local/share/kanji-dojo"), linuxDir)

        val macDir = getLegacyKanjiDojoDataDirectory(osName = "Mac OS X", userDir = "/Users/tester")
        assertEquals(File("/Users/tester", "Library/KanjiDojo"), macDir)
    }

    @Test
    fun `inspectMigration returns null when target folder already exists`() {
        val tempRoot = Files.createTempDirectory("eiji-migration-test-").toFile()
        try {
            val legacyDir = File(tempRoot, "Kanji Dojo").apply { mkdirs() }
            File(legacyDir, DesktopDataMigration.USER_DB_FILE_NAME).writeText("db-bytes")
            val targetDir = File(tempRoot, "Eiji").apply { mkdirs() }

            assertNull(DesktopDataMigration.inspectMigration(legacyDir, targetDir))
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `inspectMigration returns null when legacy folder has no user data`() {
        val tempRoot = Files.createTempDirectory("eiji-migration-test-").toFile()
        try {
            val legacyDir = File(tempRoot, "Kanji Dojo").apply { mkdirs() }
            File(legacyDir, "kanji_data.sqlite").writeText("dictionary-only")
            File(legacyDir, DesktopDataMigration.BACKUPS_DIR_NAME).mkdirs() // empty dir
            val targetDir = File(tempRoot, "Eiji")

            assertNull(DesktopDataMigration.inspectMigration(legacyDir, targetDir))
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `copyLegacyData copies all migratable items without modifying or deleting legacy folder`() {
        val tempRoot = Files.createTempDirectory("eiji-migration-test-").toFile()
        try {
            val legacyDir = File(tempRoot, "Kanji Dojo").apply { mkdirs() }
            val targetDir = File(tempRoot, "Eiji")

            val dbBytes = byteArrayOf(1, 2, 3, 4, 5)
            val walBytes = byteArrayOf(6, 7, 8)
            val prefsBytes = byteArrayOf(9, 10, 11)
            val manualBackupBytes = "manual-backup".encodeToByteArray()
            val safetyBackupBytes = "safety-backup".encodeToByteArray()

            File(legacyDir, DesktopDataMigration.USER_DB_FILE_NAME).writeBytes(dbBytes)
            File(legacyDir, "${DesktopDataMigration.USER_DB_FILE_NAME}-wal").writeBytes(walBytes)
            File(legacyDir, DesktopDataMigration.PREFERENCES_FILE_NAME).writeBytes(prefsBytes)
            File(legacyDir, "kanji_data.sqlite").writeText("should-not-copy")
            File(legacyDir, "sync_backup.zip").writeText("temp-should-not-copy")

            val legacyBackups = File(legacyDir, DesktopDataMigration.BACKUPS_DIR_NAME).apply { mkdirs() }
            File(legacyBackups, "nested").mkdirs()
            File(legacyBackups, "nested/kanji-dojo-backup-1.zip").writeBytes(manualBackupBytes)

            val legacySafety = File(legacyDir, DesktopDataMigration.SYNC_SAFETY_BACKUPS_DIR_NAME).apply { mkdirs() }
            File(legacySafety, "pre_sync_1000.zip").writeBytes(safetyBackupBytes)

            val plan = DesktopDataMigration.inspectMigration(legacyDir, targetDir)
            assertNotNull(plan)
            assertEquals(
                listOf(
                    DesktopMigrationItem.Database,
                    DesktopMigrationItem.Preferences,
                    DesktopMigrationItem.Backups,
                    DesktopMigrationItem.SyncSafetyBackups
                ),
                plan.items
            )

            DesktopDataMigration.copyLegacyData(plan)

            // Target has all copied items
            assertContentEquals(dbBytes, File(targetDir, DesktopDataMigration.USER_DB_FILE_NAME).readBytes())
            assertContentEquals(walBytes, File(targetDir, "${DesktopDataMigration.USER_DB_FILE_NAME}-wal").readBytes())
            assertContentEquals(prefsBytes, File(targetDir, DesktopDataMigration.PREFERENCES_FILE_NAME).readBytes())
            assertContentEquals(
                manualBackupBytes,
                File(targetDir, "${DesktopDataMigration.BACKUPS_DIR_NAME}/nested/kanji-dojo-backup-1.zip").readBytes()
            )
            assertContentEquals(
                safetyBackupBytes,
                File(targetDir, "${DesktopDataMigration.SYNC_SAFETY_BACKUPS_DIR_NAME}/pre_sync_1000.zip").readBytes()
            )

            // Excluded files were not copied
            assertFalse(File(targetDir, "kanji_data.sqlite").exists())
            assertFalse(File(targetDir, "sync_backup.zip").exists())

            // Legacy folder and all its files remain intact
            assertTrue(legacyDir.exists())
            assertContentEquals(dbBytes, File(legacyDir, DesktopDataMigration.USER_DB_FILE_NAME).readBytes())
            assertContentEquals(walBytes, File(legacyDir, "${DesktopDataMigration.USER_DB_FILE_NAME}-wal").readBytes())
            assertContentEquals(prefsBytes, File(legacyDir, DesktopDataMigration.PREFERENCES_FILE_NAME).readBytes())
            assertContentEquals(
                manualBackupBytes,
                File(legacyBackups, "nested/kanji-dojo-backup-1.zip").readBytes()
            )
            assertContentEquals(
                safetyBackupBytes,
                File(legacySafety, "pre_sync_1000.zip").readBytes()
            )
            assertTrue(File(legacyDir, "kanji_data.sqlite").exists())

            // Subsequent launch does not prompt again
            assertNull(DesktopDataMigration.inspectMigration(legacyDir, targetDir))
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `skipMigration creates target folder without touching legacy folder`() {
        val tempRoot = Files.createTempDirectory("eiji-migration-test-").toFile()
        try {
            val legacyDir = File(tempRoot, "Kanji Dojo").apply { mkdirs() }
            val legacyDb = File(legacyDir, DesktopDataMigration.USER_DB_FILE_NAME).apply {
                writeText("original-data")
            }
            val targetDir = File(tempRoot, "Eiji")

            assertNotNull(DesktopDataMigration.inspectMigration(legacyDir, targetDir))

            DesktopDataMigration.skipMigration(targetDir)

            assertTrue(targetDir.exists())
            assertFalse(File(targetDir, DesktopDataMigration.USER_DB_FILE_NAME).exists())
            assertTrue(legacyDb.exists())
            assertEquals("original-data", legacyDb.readText())
            assertNull(DesktopDataMigration.inspectMigration(legacyDir, targetDir))
        } finally {
            tempRoot.deleteRecursively()
        }
    }

}
