package ua.syt0r.kanji.desktopApp

import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.LocalWindowExceptionHandlerFactory
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowExceptionHandler
import androidx.compose.ui.window.WindowExceptionHandlerFactory
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.compose.resources.painterResource
import org.koin.core.context.GlobalContext
import org.koin.core.context.loadKoinModules
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import ua.syt0r.kanji.core.DesktopDataMigration
import ua.syt0r.kanji.core.theme_manager.refreshDesktopSystemAccentAsync
import ua.syt0r.kanji.di.appModules
import ua.syt0r.kanji.presentation.KanjiDojoApp
import ua.syt0r.kanji.presentation.common.resources.string.resolveString
import ua.syt0r.kanji.presentation.common.theme.LocalDesktopWindow
import ua.syt0r.kanji.presentation.screen.main.screen.credits.GetCreditLibrariesUseCase
import java.awt.event.WindowEvent
import java.awt.event.WindowFocusListener

val desktopAppModule = module {
    factory<GetCreditLibrariesUseCase> { JvmGetCreditLibrariesUseCase }
}

private fun ensureKoinStarted(koinModuleList: List<Module>) {
    if (GlobalContext.getOrNull() == null) {
        startKoin { loadKoinModules(koinModuleList) }
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalComposeUiApi::class)
fun main(args: Array<String>) {
    DesktopCrashReporter.installDefaultUncaughtExceptionHandler()
    val isSmokeTest = DesktopCrashReporter.isSmokeTestMode()

    try {
        val initialMigrationPlan = DesktopDataMigration.inspectMigration()
        val koinModuleList = appModules.plus(desktopAppModule)
        if (initialMigrationPlan == null) {
            ensureKoinStarted(koinModuleList)
        }

        application {
            val windowExceptionHandlerFactory = remember {
                WindowExceptionHandlerFactory { window ->
                    WindowExceptionHandler { throwable ->
                        window.isVisible = false
                        DesktopCrashReporter.reportFatalAndExit("UI runtime", throwable)
                    }
                }
            }

            CompositionLocalProvider(
                LocalWindowExceptionHandlerFactory provides windowExceptionHandlerFactory
            ) {
                var pendingMigrationPlan by remember { mutableStateOf(initialMigrationPlan) }

                val windowState = rememberWindowState(
                    size = DpSize(1000.dp, 600.dp)
                )

                Window(
                    onCloseRequest = { exitApplication() },
                    state = windowState,
                    visible = !isSmokeTest,
                    title = resolveString { appName },
                    icon = painterResource(Res.drawable.windowIcon)
                ) {
                    DisposableEffect(window) {
                        val listener = object : WindowFocusListener {
                            override fun windowGainedFocus(e: WindowEvent?) {
                                refreshDesktopSystemAccentAsync()
                            }
                            override fun windowLostFocus(e: WindowEvent?) = Unit
                        }
                        window.addWindowFocusListener(listener)
                        refreshDesktopSystemAccentAsync()
                        onDispose { window.removeWindowFocusListener(listener) }
                    }

                    CompositionLocalProvider(LocalDesktopWindow provides window) {
                        val plan = pendingMigrationPlan
                        if (plan != null) {
                            DesktopMigrationPromptScreen(
                                plan = plan,
                                onComplete = {
                                    try {
                                        ensureKoinStarted(koinModuleList)
                                        pendingMigrationPlan = null
                                    } catch (t: Throwable) {
                                        DesktopCrashReporter.reportFatalAndExit(
                                            context = "Koin initialization after migration",
                                            throwable = t
                                        )
                                    }
                                }
                            )
                        } else {
                            KanjiDojoApp(
                                windowSizeClass = calculateWindowSizeClass()
                            )
                        }
                    }

                }
            }

        }
    } catch (t: Throwable) {
        DesktopCrashReporter.reportFatalAndExit("Application startup", t)
    }

}
