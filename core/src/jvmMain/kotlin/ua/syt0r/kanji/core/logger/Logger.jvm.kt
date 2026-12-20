package ua.syt0r.kanji.core.logger


actual fun platformLogMessage(message: String) {
    println(
        buildString {
            append(createBaseMessage())
            append(" ")
            append(message)
        }
    )
}


actual fun platformLogMethod() {
    println(createBaseMessage())
}

actual fun platformLogError(message: String) {
    System.err.println(createBaseMessage() + " $message")
}

private fun createBaseMessage() = buildString {

    val threadName = Thread.currentThread().name
    val stackTrace = Thread.currentThread().stackTrace
    val invokingStackTrace = stackTrace.getOrNull(5) ?: stackTrace.lastOrNull()

    append(threadName)
    if (invokingStackTrace != null) {
        append(" ")
        append(invokingStackTrace.className.run { substring(lastIndexOf(".") + 1) })
        append(":")
        append(invokingStackTrace.methodName)
    }

}