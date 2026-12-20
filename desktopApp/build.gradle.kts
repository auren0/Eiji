import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.reload.ComposeHotRun
import java.nio.file.Files
import java.util.concurrent.TimeUnit

plugins {
    kotlin("multiplatform")
    kotlin("plugin.compose")
    id("org.jetbrains.compose")
    id("org.jetbrains.compose.hot-reload")
    id("com.mikepenz.aboutlibraries.plugin")
}

kotlin {

    jvm()

    jvmToolchain(17)
    compilerOptions {
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_1)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_1)
    }

    sourceSets {

        jvmMain {
            dependencies {
                implementation(compose.components.resources)
                implementation(project(":core"))
            }
        }

    }

}

val mainClassKt = "ua.syt0r.kanji.desktopApp.MainKt"

compose.desktop {
    application {
        mainClass = mainClassKt
        buildTypes.release.proguard {
            configurationFiles.from(project.file("proguard-rules.pro"))
        }
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)

            packageName = "Eiji"
            packageVersion = AppVersion.desktopAppVersion
            vendor = "auren0"

            modules(
                "java.instrument",
                "java.management",
                "java.sql",
                "jdk.crypto.ec",
                "jdk.security.auth",
                "jdk.unsupported"
            )

            windows {
                upgradeUuid = "08ec9c42-f90f-465d-b7b8-0636db002d36"
                iconFile.set(File("windows_icon.ico"))
                menu = true
                shortcut = true
            }

            macOS {
                bundleID = "io.github.auren0.eiji"
                iconFile.set(File("mac_icon.icns"))
            }

            linux {
                val linuxIcon = File("src/jvmMain/composeResources/drawable/windowIcon.png")
                iconFile.set(linuxIcon)
            }

        }
    }
}

tasks.withType<ComposeHotRun>().configureEach {
    mainClass.set(mainClassKt)
    javaLauncher
}

compose.resources {
    generateResClass = always
    packageOfResClass = "ua.syt0r.kanji.desktopApp"
}

aboutLibraries {
    configPath = "core/credits"
    excludeFields = arrayOf("generated")
}

val smokeTestReleaseDistributable by tasks.registering {
    group = "verification"
    description = "Starts the packaged release app image headlessly (hidden window) for clean and legacy-migration profiles and fails on any startup exception."
    dependsOn("createReleaseDistributable")

    val releaseAppRoot = layout.buildDirectory.dir("compose/binaries/main-release/app")

    doLast {
        val osName = System.getProperty("os.name").orEmpty().lowercase()
        val appDir = releaseAppRoot.get().asFile
        val executable = when {
            osName.contains("win") -> File(appDir, "Eiji/Eiji.exe")
            osName.contains("mac") -> File(appDir, "Eiji.app/Contents/MacOS/Eiji")
            else -> File(appDir, "Eiji/bin/Eiji")
        }
        if (!executable.isFile) {
            throw GradleException("Release distributable executable not found: ${executable.absolutePath}")
        }

        fun runSmokeScenario(name: String, setupLegacy: Boolean) {
            val tempHome = Files.createTempDirectory("eiji-smoke-$name-").toFile()
            val stdoutFile = File(tempHome, "smoke-stdout.log")
            val stderrFile = File(tempHome, "smoke-stderr.log")
            try {
                val eijiDataDir = when {
                    osName.contains("win") -> File(tempHome, "AppData/Local/Eiji")
                    osName.contains("mac") -> File(tempHome, "Library/Application Support/Eiji")
                    else -> File(tempHome, ".local/share/eiji")
                }
                if (setupLegacy) {
                    val legacyDir = when {
                        osName.contains("win") -> File(tempHome, "AppData/Local/Kanji Dojo")
                        osName.contains("mac") -> File(tempHome, "Library/KanjiDojo")
                        else -> File(tempHome, ".local/share/kanji-dojo")
                    }
                    legacyDir.mkdirs()
                    File(legacyDir, "user_data.sqlite").writeText("smoke-test-legacy-placeholder")
                }

                val pb = ProcessBuilder(executable.absolutePath)
                    .redirectOutput(stdoutFile)
                    .redirectError(stderrFile)
                pb.environment()["EIJI_SMOKE_TEST"] = "true"
                pb.environment()["_JAVA_OPTIONS"] = "-Duser.home=${tempHome.absolutePath} -Deiji.smokeTest=true"
                if (osName.contains("win")) {
                    pb.environment()["USERPROFILE"] = tempHome.absolutePath
                } else {
                    pb.environment()["HOME"] = tempHome.absolutePath
                }

                logger.lifecycle("[smokeTest:$name] Starting ${executable.absolutePath} with temp home ${tempHome.absolutePath}")
                val process = pb.start()
                val exitedEarly = process.waitFor(6, TimeUnit.SECONDS)
                val exitCode = if (exitedEarly) process.exitValue() else null
                if (!exitedEarly) {
                    process.destroy()
                    if (!process.waitFor(3, TimeUnit.SECONDS)) {
                        process.destroyForcibly()
                        process.waitFor(2, TimeUnit.SECONDS)
                    }
                }

                val stdout = stdoutFile.takeIf { it.exists() }?.readText().orEmpty()
                val stderr = stderrFile.takeIf { it.exists() }?.readText().orEmpty()
                val crashLogFile = File(eijiDataDir, "logs/crash.log")
                val crashLog = crashLogFile.takeIf { it.exists() }?.readText().orEmpty()

                val failureReasons = mutableListOf<String>()
                if (exitedEarly) {
                    failureReasons += "Process exited early during startup window with exit code $exitCode."
                }
                if (crashLog.isNotBlank()) {
                    failureReasons += "Crash log written to ${crashLogFile.absolutePath}:\n$crashLog"
                }
                val fatalStderrMarkers = listOf(
                    "Exception in thread",
                    "=== Eiji Crash Report ===",
                    "IllegalStateException",
                    "NoClassDefFoundError",
                    "ClassNotFoundException",
                    "UnsatisfiedLinkError",
                    "NoSuchMethodError",
                    "LinkageError"
                )
                val matchedMarker = fatalStderrMarkers.firstOrNull { stderr.contains(it) }
                if (matchedMarker != null) {
                    failureReasons += "Fatal error marker '$matchedMarker' detected in stderr."
                }
                if (!setupLegacy && !stdout.contains("KanjiDojoApp") && !stdout.contains("db version")) {
                    failureReasons += "Clean startup did not reach expected app/DB initialization logs in stdout."
                }

                if (failureReasons.isNotEmpty()) {
                    throw GradleException(
                        buildString {
                            appendLine("Smoke test scenario '$name' FAILED:")
                            failureReasons.forEach { appendLine("- $it") }
                            appendLine("--- STDOUT ---")
                            appendLine(stdout.ifBlank { "(empty)" })
                            appendLine("--- STDERR ---")
                            appendLine(stderr.ifBlank { "(empty)" })
                        }
                    )
                }

                logger.lifecycle("[smokeTest:$name] PASSED (survived 6s with no startup exceptions).")
            } finally {
                tempHome.deleteRecursively()
            }
        }

        runSmokeScenario(name = "clean", setupLegacy = false)
        runSmokeScenario(name = "legacy-migration", setupLegacy = true)
    }
}
