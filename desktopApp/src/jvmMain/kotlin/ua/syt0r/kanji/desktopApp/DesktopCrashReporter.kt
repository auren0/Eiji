package ua.syt0r.kanji.desktopApp

import ua.syt0r.kanji.core.getUserDataDirectory
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean
import javax.swing.JOptionPane
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.SwingUtilities
import kotlin.system.exitProcess

internal object DesktopCrashReporter {

    private val fatalReportInProgress = AtomicBoolean(false)

    val crashLogFile: File
        get() = File(getUserDataDirectory(), "logs/crash.log")

    fun isSmokeTestMode(): Boolean {
        return System.getProperty("eiji.smokeTest").equals("true", ignoreCase = true) ||
            System.getenv("EIJI_SMOKE_TEST").equals("true", ignoreCase = true)
    }

    fun installDefaultUncaughtExceptionHandler() {
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val context = "Uncaught exception on thread '${thread.name}'"
            writeCrashLog(context, throwable)
            if (isSmokeTestMode()) {
                exitProcess(1)
            }
        }
    }

    fun writeCrashLog(context: String, throwable: Throwable): File? {
        val stackTrace = StringWriter().also { sw ->
            throwable.printStackTrace(PrintWriter(sw))
        }.toString()

        val entry = buildString {
            appendLine("=== Eiji Crash Report ===")
            appendLine("Timestamp: ${Instant.now()}")
            appendLine("Context: $context")
            appendLine("App version: ${System.getProperty("jpackage.app-version") ?: "dev"}")
            appendLine("OS: ${System.getProperty("os.name")} ${System.getProperty("os.version")} (${System.getProperty("os.arch")})")
            appendLine("Java: ${System.getProperty("java.version")} (${System.getProperty("java.vendor")})")
            appendLine(stackTrace.trimEnd())
            appendLine()
        }

        System.err.println(entry)
        System.err.flush()

        return runCatching {
            val file = crashLogFile
            file.parentFile?.mkdirs()
            file.appendText(entry, Charsets.UTF_8)
            file
        }.onFailure { ioError ->
            System.err.println("Failed to write crash log: ${ioError.message}")
        }.getOrNull()
    }

    fun reportFatalAndExit(context: String, throwable: Throwable): Nothing {
        val logFile = writeCrashLog(context, throwable)

        if (fatalReportInProgress.compareAndSet(false, true) &&
            !isSmokeTestMode() &&
            !GraphicsEnvironment.isHeadless()
        ) {
            showCrashDialog(context, throwable, logFile)
        }

        exitProcess(1)
    }

    private fun showCrashDialog(context: String, throwable: Throwable, logFile: File?) {
        val rootCause = generateSequence(throwable) { it.cause }.last()
        val summary = buildString {
            appendLine("Eiji encountered a fatal error during $context:")
            appendLine()
            appendLine("${throwable::class.java.name}: ${throwable.message ?: "(no message)"}")
            if (rootCause !== throwable) {
                appendLine("Caused by ${rootCause::class.java.name}: ${rootCause.message ?: "(no message)"}")
            }
            appendLine()
            if (logFile != null) {
                appendLine("Full stack trace saved to:")
                appendLine(logFile.absolutePath)
                appendLine()
            }
            val trace = StringWriter().also { sw ->
                throwable.printStackTrace(PrintWriter(sw))
            }.toString()
            append(trace)
        }

        val showBlock = Runnable {
            runCatching {
                val textArea = JTextArea(summary).apply {
                    isEditable = false
                    lineWrap = true
                    wrapStyleWord = true
                    caretPosition = 0
                }
                val scrollPane = JScrollPane(textArea).apply {
                    preferredSize = Dimension(640, 360)
                }
                JOptionPane.showMessageDialog(
                    null,
                    scrollPane,
                    "Eiji — Startup Error",
                    JOptionPane.ERROR_MESSAGE
                )
            }
        }

        if (SwingUtilities.isEventDispatchThread()) {
            showBlock.run()
        } else {
            runCatching { SwingUtilities.invokeAndWait(showBlock) }
        }
    }

}
