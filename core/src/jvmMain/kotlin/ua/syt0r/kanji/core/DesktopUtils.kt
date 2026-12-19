package ua.syt0r.kanji.core

import java.io.File

fun getUserDataDirectory(
    osName: String = System.getProperty("os.name").orEmpty(),
    userDir: String = System.getProperty("user.home").orEmpty()
): File {
    return when {
        osName.contains("linux", true) -> {
            File(userDir, ".local/share/eiji")
        }

        osName.contains("windows", true) -> {
            File(userDir, "AppData/Local/Eiji")
        }

        osName.contains("mac", true) -> {
            File(userDir, "Library/Application Support/Eiji")
        }

        else -> File("EijiData")
    }
}

fun getLegacyKanjiDojoDataDirectory(
    osName: String = System.getProperty("os.name").orEmpty(),
    userDir: String = System.getProperty("user.home").orEmpty()
): File {
    return when {
        osName.contains("linux", true) -> {
            File(userDir, ".local/share/kanji-dojo")
        }

        osName.contains("windows", true) -> {
            File(userDir, "AppData/Local/Kanji Dojo")
        }

        osName.contains("mac", true) -> {
            File(userDir, "Library/KanjiDojo")
        }

        else -> File("KanjiDojoData")
    }
}

fun getUserPreferencesFile(dataDir: File = getUserDataDirectory()): File {
    return File(dataDir, "user.preferences_pb")
}