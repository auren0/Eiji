import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.logger.LoggerConfiguration
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class LoggerPreKoinTest {

    @BeforeTest
    fun setUp() {
        stopKoin()
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `Logger does not throw before Koin is started`() {
        Logger.d("pre-koin debug message")
        Logger.logMethod()
    }

    @Test
    fun `Logger works after Koin is started`() {
        startKoin {
            modules(module { single { LoggerConfiguration(isEnabled = true) } })
        }
        Logger.d("post-koin debug message")
        Logger.logMethod()
    }

}
