package ua.syt0r.kanji.core.logger

import org.koin.mp.KoinPlatformTools
import kotlin.time.measureTime

object Logger {

    private fun isEnabled(): Boolean {
        val koin = KoinPlatformTools.defaultContext().getOrNull() ?: return false
        return koin.getOrNull<LoggerConfiguration>()?.isEnabled == true
    }

    fun d(message: String) {
        if (isEnabled()) platformLogMessage(message)
    }

    fun logMethod() {
        if (isEnabled()) platformLogMethod()
    }

    fun e(message: String) {
        platformLogError(message)
    }

}

expect fun platformLogMessage(message: String)
expect fun platformLogMethod()
expect fun platformLogError(message: String)

data class LoggerConfiguration(
    val isEnabled: Boolean
)

inline fun <T> runWithTimeLog(variableName: String, block: () -> T): T {
    val value: T
    val time = measureTime { value = block() }
    Logger.d("Loaded $variableName, loadingTime[$time]")
    return value
}