package ua.syt0r.kanji.presentation.common.resources.string

import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import ua.syt0r.kanji.presentation.common.CommonDateTimeFormat
import ua.syt0r.kanji.presentation.common.theme.extraColorScheme
import ua.syt0r.kanji.presentation.common.withClickableUrl
import ua.syt0r.kanji.presentation.screen.main.screen.feedback.FeedbackScreen
import kotlin.time.Duration

object RussianStrings : Strings {

    override val appName: String = "Eiji"

    override val hiragana: String = "Хирагана"
    override val katakana: String = "Катакана"

    override val kunyomi: String = "Кун"
    override val onyomi: String = "Он"

    override val loading: String = "Загрузка"

    override val letterPracticeTypeWriting: String = "Письмо"
    override val letterPracticeTypeReading: String = "Карточки"
    override val vocabPracticeTypeFlashcard: String = "Карточки"
    override val vocabPracticeTypeReadingPicker: String = "Выбор чтения"
    override val vocabPracticeTypeWriting: String = "Письмо"

    override val reviewStateDone: String = "Готово"
    override val reviewStateDue: String = "К повторению"
    override val reviewStateNew: String = "Новые"

    override val home: HomeStrings = RussianHomeStrings
    override val commonDashboard = RussianCommonDashboardStrings
    override val dailyLimit: DailyLimitStrings = RussianDailyLimitStrings
    override val tutorialDialog: TutorialDialogStrings = RussianTutorialDialogStrings

    override val stats: StatsStrings = RussianStatsStrings
    override val search: SearchStrings = RussianSearchStrings
    override val alternativeDialog: AlternativeDialogStrings = RussianAlternativeDialogStrings

    override val settings: SettingsStrings = RussianSettingsStrings
    override val reminderDialog: ReminderDialogStrings = RussianReminderDialogStrings
    override val about: AboutStrings = RussianAboutStrings
    override val backup: BackupStrings = RussianBackupStrings
    override val desktopMigration: DesktopMigrationStrings = RussianDesktopMigrationStrings
    override val feedback: FeedbackStrings = RussianFeedbackStrings
    override val sponsor: SponsorStrings = RussianSponsorStrings

    override val account: AccountScreenStrings = RussianAccountScreenStrings
    override val sync: SyncScreenStrings = RussianSyncScreenStrings
    override val syncDialog: SyncDialogStrings = RussianSyncDialogStrings
    override val syncSnackbar: SyncSnackbarStrings = RussianSyncSnackbarStrings

    override val deckPicker: DeckPickerStrings = RussianDeckPickerStrings
    override val deckEdit: DeckEditStrings = RussianDeckEditStrings
    override val deckDetails: DeckDetailsStrings = RussianDeckDetailsStrings
    override val commonPractice: CommonPracticeStrings = RussianCommonPracticeStrings
    override val letterPractice: LetterPracticeStrings = RussianLetterPracticeStrings
    override val vocabPractice: VocabPracticeStrings = RussianVocabPracticeStrings
    override val info: InfoScreenStrings = RussianInfoScreenStrings

    override val urlPickerMessage: String = "Открыть с помощью"
    override val urlPickerErrorMessage: String = "Браузер не найден"

    override val reminderNotification: ReminderNotificationStrings =
        RussianReminderNotificationStrings

}

object RussianHomeStrings : HomeStrings {
    override val screenTitle: String = "Eiji"
    override val generalDashboardTabLabel: String = "Главная"
    override val lettersDashboardTabLabel: String = "Знаки"
    override val vocabDashboardTabLabel: String = "Слова"
    override val statsTabLabel: String = "Статистика"
    override val searchTabLabel: String = "Поиск"
    override val settingsTabLabel: String = "Настройки"
}

object RussianCommonDashboardStrings : CommonDashboardStrings {

    override val emptyScreenMessage: (inlineIconId: String) -> AnnotatedString = { inlineIconId ->
        buildAnnotatedString {
            append("Создайте колоду, нажав на кнопку ")
            appendInlineContent(inlineIconId)
            append(". Колоды помогают отслеживать ваш прогресс")
        }
    }

    override val mergeButton: String = "Объединить"
    override val mergeCancelButton: String = "Отмена"
    override val mergeAcceptButton: String = "Объединить"
    override val mergeTitle: String = "Объединить несколько колод в одну"
    override val mergeTitleHint: String = "Введите название"
    override val mergeSelectedCount: (Int) -> String = { "Выбрано: $it" }
    override val mergeClearSelectionButton: String = "Сбросить"

    override val mergeDialogTitle: String = "Подтверждение объединения"
    override val mergeDialogMessage: (String, List<String>) -> String = { newTitle, mergedTitles ->
        "Следующие колоды (${mergedTitles.size}) будут объединены в новую колоду \"$newTitle\": ${mergedTitles.joinToString()}"
    }
    override val mergeDialogCancelButton: String = "Отмена"
    override val mergeDialogAcceptButton: String = "Объединить"

    override val sortButton: String = "Сортировка"
    override val sortCancelButton: String = "Отмена"
    override val sortAcceptButton: String = "Применить"
    override val sortTitle: String = "Изменить порядок колод"
    override val sortByTimeTitle: String = "Сортировать по времени последнего повторения"

    override val itemTimeMessage: (Duration?) -> String = {
        "Последнее повторение: " + when {
            it == null -> "Никогда"
            it.inWholeDays == 1L -> "1 день назад"
            it.inWholeDays > 0 -> "${it.inWholeDays} дн. назад"
            else -> "< 1 дня назад"
        }
    }
    override val itemTotal: String = "Всего"
    override val itemDone: String = "Выучено"
    override val itemReview: String = "Повтор"
    override val itemNew: String = "Новые"
    override val dailyPracticeTitle: String = "Занятие на сегодня"
    override val dailyPracticeNew: (Int) -> String = { "Новые ($it)" }
    override val dailyPracticeDue: (Int) -> String = { "Повтор ($it)" }
    override val itemGraphProgressTitle: String = "Прогресс"

    override val selectedPracticeTypeTemplate: (practiceType: String) -> String = {
        "Тип практики: $it"
    }
}

object RussianDailyLimitStrings : DailyLimitStrings {
    override val enableSwitchTitle: String = "Дневной лимит"
    override val enableSwitchDescription: String =
        "Ограничить количество карточек для повторения в день"
    override val lettersSectionTitle: String = "Знаки"
    override val vocabSectionTitle: String = "Слова"
    override val combinedLimitSwitchTitle: String = "Общий лимит"
    override val combinedLimitSwitchDescription: String = "Общий лимит на все режимы практики"
    override val newLabel: String = "Новые"
    override val dueLabel: String = "Повтор"
    override val noteMessage: String =
        "Примечание: повторения письма и чтения учитываются в лимите отдельно"
    override val button: String = "Сохранить"
    override val changesSavedMessage: String = "Готово"
}

object RussianTutorialDialogStrings : TutorialDialogStrings {
    override val title: String = "Обучение"

    override val page1: String = """
        • Приложение использует систему интервальных повторений (SRS) — эффективный метод запоминания, подбирающий время повторов под вашу память
        • После каждого повтора SRS планирует следующий показ в зависимости от того, насколько легко вы вспомнили ответ
        • Если вы легко вспомнили материал, интервал увеличивается. Если возникли трудности — сокращается
    """.trimIndent()

    override val page2Top: String = """
        • Для оценки того, насколько хорошо вы помните материал, после ответа предлагается несколько вариантов оценки
    """.trimIndent()

    override val page2Bottom: String = """
        • Выбирайте вариант, который лучше всего отражает, насколько уверенно вы вспомнили ответ
        • Честная самооценка позволяет приложению точно настроить темп обучения
    """.trimIndent()

    override val page3Top: String = """
        • Каждый день статус каждого изученного элемента обновляется
        • Приложение предложит повторить новые карточки и те, у которых подошёл срок повторения
    """.trimIndent()

    override val page3Bottom: String = """
        • Вы можете задать дневной лимит, чтобы нагрузка оставалась комфортной
    """.trimIndent()

    override val page4Top: String = """
        • Для начала работы создайте колоду
        • Колоды помогают организовать изучаемый материал. Есть колоды знаков и словарные колоды
    """.trimIndent()

    override val page4Bottom: String = """
        • Вы можете создать свою колоду с нуля или выбрать одну из готовых
    """.trimIndent()

    override val page5: String = """
        • Когда колода создана, можно начинать повторение
        • Попробуйте разные режимы практики
        • Занимайтесь регулярно — постоянство важнее объёма. При необходимости снижайте дневной лимит
        • Удачи в изучении японского! \(^_^)/
    """.trimIndent()
}

private val russianMonths = listOf(
    "Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг",
    "Сен", "Окт", "Ноя", "Дек"
)

private fun formatRussianDuration(duration: Duration): String = when {
    duration.inWholeHours > 0 -> "${duration.inWholeHours} ч ${duration.inWholeMinutes % 60} м"
    duration.inWholeMinutes > 0 -> "${duration.inWholeMinutes} м ${duration.inWholeSeconds % 60} с"
    else -> "${duration.inWholeSeconds} с"
}

object RussianStatsStrings : StatsStrings {
    override val todayTitle: String = "Сегодня"
    override val monthTitle: String = "Этот месяц"
    override val monthLabel: (day: LocalDate) -> String = {
        it.run { "${russianMonths[monthNumber - 1]}, $year" }
    }
    override val yearTitle: String = "Этот год"
    override val yearDaysPracticedLabel = { practicedDays: Int, daysInYear: Int ->
        "Дней занятий: $practicedDays/$daysInYear"
    }
    override val totalTitle: String = "Всего"
    override val timeSpentTitle: String = "Затрачено времени"
    override val reviewsCountTitle: String = "Повторений"
    override val formattedDuration: (Duration) -> String = { formatRussianDuration(it) }
    override val uniqueLettersReviewed: String = "Уникальных знаков"
    override val uniqueWordsReviewed: String = "Уникальных слов"
}

object RussianSearchStrings : SearchStrings {
    override val inputHint: String = "Кандзи, кана, ромадзи или значение"
    override val exactMatchTitle: String = "Точное совпадение"
    override val charactersTitle: (count: Int) -> String = { "Знаки ($it)" }
    override val wordsTitle: (count: Int) -> String = { "Слова ($it)" }
    override val recentSearchesTitle: String = "Недавние запросы"
    override val clearHistory: String = "Очистить"
    override val emptyInputMessage: String = "Ищите по кандзи, кане, ромадзи или значению на английском"
    override val noResultsTitle: String = "Ничего не найдено"
    override val noResultsSubtitle: (query: String) -> String = { "По запросу «$it» совпадений нет" }
    override val clearInputContentDescription: String = "Очистить поиск"
    override val removeHistoryItemContentDescription: String = "Удалить"
    override val radicalsSheetTitle: String = "Поиск по ключам"
    override val radicalsFoundCharacters: String = "Найденные знаки"
    override val radicalsEmptyFoundCharacters: String = "Ничего не найдено"
    override val radicalSheetRadicalsSectionTitle: String = "Ключи"
}

object RussianAlternativeDialogStrings : AlternativeDialogStrings {
    override val title: String = "Другие варианты"
    override val readingsTitle: String = "Чтения"
    override val meaningsTitle: String = "Значения"
    override val reportButton: String = "Сообщить"
    override val closeButton: String = "Закрыть"
}

object RussianSettingsStrings : SettingsStrings {
    override val analyticsTitle: String = "Аналитика"
    override val analyticsMessage: String = "Разрешить отправку анонимных данных об использовании"
    override val themeTitle: String = "Тема"
    override val themeSystem: String = "Системная"
    override val themeLight: String = "Светлая"
    override val themeDark: String = "Тёмная"
    override val themeAmoled: String = "OLED"
    override val accentColorTitle: String = "Акцентный цвет"
    override val accentColorSystem: String = "Системный"
    override val accentColorPresets: String = "Пресеты"
    override val accentColorCustom: String = "Свой цвет"
    override val accentColorCoral: String = "Коралловый"
    override val accentColorCrimson: String = "Алый"
    override val accentColorBlue: String = "Синий"
    override val accentColorIndigo: String = "Индиго"
    override val accentColorTeal: String = "Бирюзовый"
    override val accentColorGreen: String = "Зелёный"
    override val accentColorAmber: String = "Янтарный"
    override val accentColorPurple: String = "Фиолетовый"
    override val accentColorHue: String = "Оттенок"
    override val accentColorSaturation: String = "Насыщенность"
    override val accentColorLightness: String = "Яркость"
    override val accentColorHexLabel: String = "Hex"
    override val accentColorReset: String = "Сбросить"
    override val languageTitle: String = "Язык"
    override val languageEnglish: String = "English"
    override val languageJapanese: String = "日本語 (Японский)"
    override val languageRussian: String = "Русский"
    override val languageGerman: String = "Deutsch (Немецкий)"
    override val navBarStyleTitle: String = "Стиль панели навигации"
    override val navBarStyleDescription: String = "Вид нижней панели, подписи и тактильный отклик"
    override val navBarStylePreviewLabel: String = "Предпросмотр"
    override val navBarStyleFloatingIsland: String = "Плавающий остров"
    override val navBarStyleFloatingIslandDesc: String = "Скруглённая плавающая панель с капсулой"
    override val navBarStyleClassicDocked: String = "Классическая (M3)"
    override val navBarStyleClassicDockedDesc: String = "Закреплённая панель Material 3 с подписями"
    override val navBarStyleDockedActivePill: String = "Активная капсула"
    override val navBarStyleDockedActivePillDesc: String = "Только иконки, активная вкладка с подписью"
    override val navBarStyleCompactFloatingPill: String = "Компактная капсула"
    override val navBarStyleCompactFloatingPillDesc: String = "Узкая плавающая панель по центру"
    override val navBarStyleDockedTopIndicator: String = "Верхний индикатор"
    override val navBarStyleDockedTopIndicatorDesc: String = "Тонкая линия сверху и залитая иконка"
    override val navBarStyleFloatingGlass: String = "Плавающее стекло"
    override val navBarStyleFloatingGlassDesc: String = "Полупрозрачная панель во всю ширину"
    override val navBarShowLabelsTitle: String = "Показывать подписи"
    override val navBarShowLabelsAlways: String = "Всегда"
    override val navBarShowLabelsActiveOnly: String = "Активная"
    override val navBarShowLabelsNever: String = "Никогда"
    override val navBarHapticTitle: String = "Виброотклик при смене вкладки"
    override val navBarHapticDescription: String = "Лёгкая вибрация при переключении вкладок"
    override val hapticFeedbackTitle: String = "Виброотклик"
    override val hapticFeedbackDescription: String = "Лёгкая вибрация при нажатии кнопок и элементов"
    override val reminderTitle: String = "Напоминания"
    override val reminderEnabled: String = "Включены"
    override val reminderDisabled: String = "Выключены"
    override val defaultTab: String = "Начальная вкладка"
    override val feedbackTitle: String = "Обратная связь"
    override val account: String = "Аккаунт"
    override val sync: String = "Синхронизация Google Диск"
    override val backupTitle: String = "Резервная копия"
    override val aboutTitle: String = "О приложении"
    override val pickerDialogCancel: String = "Отмена"
    override val pickerDialogApply: String = "Применить"
    override val sectionAppearance: String = "Внешний вид"
    override val sectionLearning: String = "Обучение"
    override val sectionDataAndSync: String = "Данные и синхронизация"
    override val sectionApp: String = "Приложение"
    override val themeDescription: String = "Выбор светлой, тёмной или чёрной OLED-темы"
    override val accentColorDescription: String = "Настройка цвета акцентов и активных элементов"
    override val languageDescription: String = "Язык интерфейса (словарь остаётся на английском)"
    override val defaultTabDescription: String = "Экран, который открывается при запуске"
    override val dailyResetTimeDescription: String = "Время ежедневного сброса лимитов обучения"
    override val reminderDescription: String = "Ежедневное напоминание о практике"
    override val backupDescription: String = "Локальный экспорт и восстановление колод и прогресса"
    override val accountDescription: String = "Управление статусом входа"
    override val syncDescription: String = "Синхронизация прогресса между устройствами"
    override val syncPlayServicesUnavailableDescription: String =
        "Требуются сервисы Google Play (недоступны на устройстве)"
    override val feedbackDescription: String = "Сообщить об ошибке или предложить улучшение"
    override val aboutDescription: String = "Версия, лицензии и благодарности"
}

object RussianReminderDialogStrings : ReminderDialogStrings {
    override val title: String = "Напоминание"
    override val noPermissionLabel: String = "Нет разрешения на уведомления"
    override val noPermissionButton: String = "Разрешить"
    override val enabledLabel: String = "Включено"
    override val timeLabel: String = "Время"
    override val cancelButton: String = "Закрыть"
    override val applyButton: String = "Применить"
}

object RussianAboutStrings : AboutStrings {
    override val title: String = "О приложении"
    override val version: (versionName: String) -> String = { "Версия: $it" }
    override val forkNotice: String = "Eiji — неофициальный форк Kanji Dojo от syt0r."
    override val licenseSummary: String = "Лицензия GNU GPL-3.0"
    override val forkChangesTitle: String = "Изменения в этом форке"
    override val forkChangesItems: List<String> = listOf(
        "Переработанный поиск с ранжированием в SQL (кандзи, кана, ромадзи, английский)",
        "Обновлённый интерфейс, анимации, OLED-тема, системный/пользовательский акцент и иконки Fluent",
        "Языки интерфейса: английский, русский, немецкий и японский",
        "Синхронизация через скрытую папку Google Диска (drive.appdata) со страховочными копиями",
        "Подглядывание кандзи при удержании в практике письма и обновлённая статистика"
    )
    override val versionChangesTitle: String = "История изменений"
    override val versionChangesDescription: String = "Список изменений по версиям"
    override val versionChangesButton: String = "Закрыть"
    override val githubTitle: String = "Eiji на GitHub"
    override val githubDescription: String = "Исходный код, релизы и трекер ошибок"
    override val originalGithubTitle: String = "Оригинальный Kanji Dojo (syt0r)"
    override val originalGithubDescription: String = "Исходный репозиторий, на основе которого создан форк"
    override val licenseRowTitle: String = "Лицензия: GNU GPL-3.0"
    override val licenseRowDescription: String = "Свободная лицензия с открытым исходным кодом"
    override val creditsTitle: String = "Благодарности"
    override val creditsDescription: String = "Inter, Noto Sans JP, словари и открытые библиотеки"
    override val licenseTitle: String = "Лицензия"
    override val licenseNotFound: String = "Текст лицензии не найден"
    override val licenseCloseButton: String = "Закрыть"
}

object RussianBackupStrings : BackupStrings {
    override val title: String = "Резервная копия и восстановление"
    override val backupButton: String = "Создать резервную копию"
    override val restoreButton: String = "Восстановить из копии"
    override val dataDirectoryLabel: String = "Папка данных"
    override val unknownError: String = "Неизвестная ошибка"
    override val restoreVersionMessage: (Long, Long) -> String = { backupVersion, currentVersion ->
        "Версия базы данных: $backupVersion (текущая: $currentVersion)"
    }
    override val restoreTimeMessage: (LocalDateTime) -> String = {
        "Время создания: ${it.format(CommonDateTimeFormat)}"
    }
    override val restoreNote: String =
        "Внимание! Весь текущий прогресс будет заменён данными из выбранной резервной копии"
    override val restoreApplyButton: String = "Восстановить"
    override val completeMessage: String = "Готово"
}

object RussianFeedbackStrings : FeedbackStrings {
    override val title: String = "Обратная связь"
    override val topicTitle: String = "Тема"
    override val topicGeneral: String = "Общее"
    override val topicExpression: (id: Long, screen: FeedbackScreen) -> String = { id, screen ->
        val screenName: String = when (screen) {
            FeedbackScreen.WritingPractice -> "Практика письма"
            FeedbackScreen.ReadingPractice -> "Практика чтения"
            FeedbackScreen.Search -> "Поиск"
            FeedbackScreen.CharacterInfo -> "Информация о знаке"
            FeedbackScreen.VocabPractice -> "Практика слов"
        }
        "$screenName, запись $id"
    }
    override val githubIssuesDescription: String =
        "Сообщения об ошибках, правки словаря и предложения по Eiji принимаются в GitHub Issues."
    override val githubIssuesButton: String = "Открыть GitHub Issues"
}

object RussianSponsorStrings : SponsorStrings {
    override val message: String = """
        Разработка Kanji Dojo началась в 2021 году одним автором, и приложение остаётся бесплатным для всех желающих изучать японский язык.

        Если приложение оказалось полезным, вы можете поддержать проект финансово — любой вклад имеет значение.

        Финансовая поддержка помогает уделять больше времени развитию, новым функциям, озвучке и переводам.
    """.trimIndent()
    override val forkNotice: String =
        "Поддержка идёт оригинальному автору Kanji Dojo — syt0r. Автор этого форка не просит денег."
}

object RussianDeckPickerStrings : DeckPickerStrings {

    override val title: String = "Выбор колоды"

    override val customDeckButton: String = "Создать пустую"
    override val kanaTitle: String = "Кана"

    override val kanaDescription = { urlColor: Color ->
        buildAnnotatedString {
            append(
                "Японская кана — это слоговые азбуки, используемые в японском письме. Существует два вида каны:\n" +
                    " • Хирагана — для исконно японских слов и грамматических элементов\n" +
                    " • Катакана — в основном для заимствованных слов, имён и терминов\n" +
                    "Знаки каны передают звуки и являются основой чтения и письма. "
            )
            withClickableUrl(
                url = "https://ru.wikipedia.org/wiki/%D0%9A%D0%B0%D0%BD%D0%B0",
                color = urlColor
            ) {
                append("Подробнее.")
            }
        }
    }
    override val hiragana: String = "Хирагана"
    override val katakana: String = "Катакана"

    override val jltpTitle: String = "JLPT"
    override val jlptDescription: StringResolveScope<AnnotatedString> = {
        buildAnnotatedString {
            append("Japanese-Language Proficiency Test (JLPT) — стандартизированный экзамен для оценки уровня владения японским языком. ")
            withClickableUrl(
                url = "https://ru.wikipedia.org/wiki/%D0%AD%D0%BA%D0%B7%D0%B0%D0%BC%D0%B5%D0%BD_%D0%BD%D0%B0_%D0%BE%D0%BF%D1%80%D0%B5%D0%B4%D0%B5%D0%BB%D0%B5%D0%BD%D0%B8%D0%B5_%D1%83%D1%80%D0%BE%D0%B2%D0%BD%D1%8F_%D1%8F%D0%BF%D0%BE%D0%BD%D1%81%D0%BA%D0%BE%D0%B3%D0%BE_%D1%8F%D0%B7%D1%8B%D0%BA%D0%B0",
                color = MaterialTheme.extraColorScheme.link
            ) {
                append("Подробнее.")
            }
        }
    }
    override val jlptItem: (level: Int) -> String = { "JLPT・N$it" }

    override val gradeTitle: String = "Школьные классы"
    override val gradeDescription = { urlColor: Color ->
        buildAnnotatedString {
            withClickableUrl("https://ru.wikipedia.org/wiki/%D0%94%D0%B7%D1%91%D1%91_%D0%BA%D0%B0%D0%BD%D0%B4%D0%B7%D0%B8", urlColor) {
                append("Дзёё кандзи")
            }
            append(" — официальный список из 2 136 часто используемых иероглифов, утверждённый Министерством образования Японии. ")
            append("Все они изучаются в японских школах:\n")
            append(" • 1 026 кандзи — в начальной школе (1–6 классы, ")
            withClickableUrl("https://ru.wikipedia.org/wiki/%D0%9A%D1%91%D0%B8%D0%BA%D1%83_%D0%BA%D0%B0%D0%BD%D0%B4%D0%B7%D0%B8", urlColor) {
                append("кёику кандзи")
            }
            append(")\n")
            append(" • 1 110 кандзи — дополнительно в средней и старшей школе (7–12 классы)")
        }
    }
    override val gradeItemNumbered: (Int) -> String = { "$it класс" }
    override val gradeItemSecondary: String = "Средняя и старшая школа"
    override val gradeItemNames: String = "Кандзи для имён (Дзиммэйё)"
    override val gradeItemNamesVariants: String = "Варианты Дзиммэйё для Дзёё"

    override val wanikaniTitle: String = "WaniKani"
    override val wanikaniDescription = { urlColor: Color ->
        buildAnnotatedString {
            append("Списки кандзи по уровням сайта WaniKani от Tofugu. ")
            withClickableUrl("https://www.wanikani.com/kanji?difficulty=pleasant", urlColor) {
                append("Подробнее. ")
            }
        }
    }
    override val wanikaniItem: (Int) -> String = { "WaniKani Уровень $it" }

    override val vocabOtherTitle: String = "Другое"
    override val vocabOtherDescription: AnnotatedString = buildAnnotatedString {
        append("Подборка небольших словарных колод по базовым темам для быстрого старта")
    }

    override val vocabDeckItemWordsCountLabel: (words: Int) -> String = { "Слов: $it" }

    override val vocabDeckTitleTime: String = "Время"
    override val vocabDeckTitleWeek: String = "Дни недели"
    override val vocabDeckTitleCommonVerbs: String = "Частые глаголы"
    override val vocabDeckTitleColors: String = "Цвета"
    override val vocabDeckTitleRegularFood: String = "Обычная еда"
    override val vocabDeckTitleJapaneseFood: String = "Японская еда"
    override val vocabDeckTitleGrammarTerms: String = "Грамматические термины"
    override val vocabDeckTitleAnimals: String = "Животные"
    override val vocabDeckTitleBody: String = "Тело"
    override val vocabDeckTitleCommonPlaces: String = "Места"
    override val vocabDeckTitleCities: String = "Города"
    override val vocabDeckTitleTransport: String = "Транспорт"

}

object RussianDeckEditStrings : DeckEditStrings {
    override val createTitle: String = "Создать колоду"
    override val ediTitle: String = "Редактировать колоду"
    override val searchHint: String = "Введите кану или кандзи"
    override val editingModeSearchTitle: String = "Поиск"
    override val editingModeRemovalTitle: String = "Удаление"
    override val editingModeDetailsTitle: String = "Детали"
    override val vocabDetailsEmptyMessage: (inlineIconId: String) -> AnnotatedString = {
        buildAnnotatedString {
            append("Нет карточек. Чтобы добавить карточки, сохраните колоду и нажмите на значок ")
            appendInlineContent(it)
            append(" на экране поиска, во время практики и в других разделах")
        }
    }
    override val completeMessage: String = "Готово"
    override val saveTitle: String = "Сохранить изменения"
    override val saveInputHint: String = "Название колоды"
    override val saveButtonDefault: String = "Сохранить"
    override val saveButtonCompleted: String = "Готово"
    override val deleteTitle: String = "Удаление колоды"
    override val deleteMessage: (deckTitle: String) -> String = {
        "Вы уверены, что хотите удалить колоду «$it»?"
    }
    override val deleteButtonDefault: String = "Удалить"
    override val deleteButtonCompleted: String = "Готово"

    override val unknownTitle: String = "Неизвестные знаки"
    override val unknownMessage: (characters: List<String>) -> String = {
        "Некоторые знаки не найдены: ${it.joinToString()}"
    }
    override val unknownButton: String = "Закрыть"

    override val leaveConfirmationTitle: String = "Выйти без сохранения?"
    override val leaveConfirmationMessage: String = "Все несохранённые изменения будут потеряны"
    override val leaveConfirmationCancel: String = "Отмена"
    override val leaveConfirmationAccept: String = "Выйти"
}

object RussianDeckDetailsStrings : DeckDetailsStrings {
    override val emptyListMessage: String = "Здесь пока пусто"
    override val detailsGroupTitle: (index: Int) -> String = { "Группа $it" }
    override val firstTimeReviewMessage: (LocalDateTime?) -> String = {
        "Первое повторение: " + when (it) {
            null -> "Никогда"
            else -> groupDetailsDateTimeFormatter(it)
        }
    }
    override val lastTimeReviewMessage: (LocalDateTime?) -> String = {
        "Последнее повторение: " + when (it) {
            null -> "Никогда"
            else -> groupDetailsDateTimeFormatter(it)
        }
    }
    override val groupDetailsButton: String = "Начать"

    override val expectedReviewDate: (LocalDate?) -> String =
        { "Следующее повторение: ${it ?: "-"}" }
    override val lastReviewDate: (LocalDateTime?) -> String = {
        "Последнее повторение: ${it?.date ?: "-"}"
    }
    override val repetitions: (Int) -> String = { "Повторений: $it" }
    override val lapses: (Int) -> String = { "Ошибок: $it" }

    override val dialogCommon: LetterDeckDetailDialogCommonStrings =
        RussianLetterDeckDetailDialogCommonStrings
    override val filterDialog: FilterDialogStrings = RussianFilterDialogStrings
    override val sortDialog: SortDialogStrings = RussianSortDialogStrings
    override val layoutDialog: PracticePreviewLayoutDialogStrings =
        RussianPracticePreviewLayoutDialogStrings

    override val multiselectTitle: (selectedCount: Int) -> String = { "Выбрано: $it" }
    override val multiselectDataNotLoaded: String = "Загрузка, подождите…"
    override val multiselectNoSelected: String = "Выберите хотя бы одну группу"

    override val filterAllLabel: String = "Все"
    override val filterNoneLabel: String = "Ничего"
    override val kanaGroupsModeActivatedLabel: String = "Режим групп каны"
    override val shareLetterDeckClipboardMessage: String =
        "Знаки из колоды скопированы в буфер обмена"

}

object RussianLetterDeckDetailDialogCommonStrings : LetterDeckDetailDialogCommonStrings {
    override val buttonCancel: String = "Отмена"
    override val buttonApply: String = "Применить"
}

object RussianFilterDialogStrings : FilterDialogStrings {
    override val title: String = "Фильтр"
}

object RussianSortDialogStrings : SortDialogStrings {
    override val title: String = "Сортировка"
    override val sortOptionAddOrder: String = "Порядок добавления"
    override val sortOptionAddOrderHint: String = "↑ Новые в конце\n↓ Новые в начале"
    override val sortOptionFrequency: String = "Частотность"
    override val sortOptionFrequencyHint: String =
        "Частота встречаемости знака в газетах\n↑ Частые сначала\n↓ Редкие сначала"
    override val sortOptionName: String = "Название"
    override val sortOptionNameHint: String = "↑ По возрастанию\n↓ По убыванию"
    override val sortOptionReviewTime: String = "Срок повторения"
    override val sortOptionReviewTimeHint: String =
        "↑ Неизученные сначала\n↓ Самые поздние сначала"
}

object RussianPracticePreviewLayoutDialogStrings : PracticePreviewLayoutDialogStrings {
    override val title: String = "Вид"
    override val singleCharacterOptionLabel: String = "Отдельные знаки"
    override val groupsOptionLabel: String = "Группы"
    override val kanaGroupsTitle: String = "Группы каны"
    override val kanaGroupsSubtitle: String =
        "Группировать по таблице каны, если колода содержит всю кану"
}

object RussianCommonPracticeStrings : CommonPracticeStrings {
    override val configurationTitle: String = "Настройка практики"
    override val configurationSelectedItemsLabel: String = "Выбрано:"
    override val configurationCharactersPreview: String = "Предпросмотр знаков"
    override val shuffleConfigurationTitle: String = "Перемешать"
    override val shuffleConfigurationMessage: String = "Случайный порядок карточек"
    override val configurationCompleteButton: String = "Начать"

    override val additionalKanaReadingsNote: (List<String>) -> String = {
        "Примечание: также может записываться как ${it.joinToString()}"
    }

    override val formattedSrsInterval: (Duration) -> String = {
        formattedSrsDuration(it, dayLabel = "д", hourLabel = "ч", minuteLabel = "м", secondLabel = "с")
    }
    override val flashcardRevealButton: String = "Показать ответ"
    override val againButton: String = "Снова"
    override val hardButton: String = "Трудно"
    override val goodButton: String = "Хорошо"
    override val easyButton: String = "Легко"

    override val summaryTimeSpentValue: (Duration) -> String = { formatRussianDuration(it) }

    override val earlyFinishDialogTitle: String = "Завершить практику?"
    override val earlyFinishDialogMessage: String =
        "Перейти к итогам? Текущий прогресс уже сохранён"
    override val earlyFinishDialogCancelButton: String = "Отмена"
    override val earlyFinishDialogAcceptButton: String = "Завершить"
}

object RussianLetterPracticeStrings : LetterPracticeStrings {
    override val configurationTitle: (practiceType: String) -> String = { "Практика знаков・$it" }
    override val hintStrokesTitle: String = "Подсказка черт"
    override val hintStrokesMessage: String = "Когда показывать направляющие черты"
    override val hintStrokeNewOnlyMode: String = "Только для новых"
    override val hintStrokeAllMode: String = "Для всех"
    override val hintStrokeNoneMode: String = "Никогда"
    override val inputModeTitle: String = "Режим ввода"
    override val inputModeMessage: String =
        "Проверять каждую черту отдельно или весь знак целиком"
    override val inputModeStroke: String = "По чертам"
    override val inputModeCharacter: String = "Знак целиком"
    override val kanaRomajiTitle: String = "Ромадзи в практике каны"
    override val kanaRomajiMessage: String =
        "Показывать ромадзи вместо каны при повторении"
    override val noTranslationLayoutTitle: String = "Без перевода"
    override val noTranslationLayoutMessage: String =
        "Скрывать переводы знаков во время практики письма"
    override val leftHandedModeTitle: String = "Режим для левшей"
    override val leftHandedModeMessage: String =
        "Меняет расположение поля ввода в альбомной ориентации"

    override val headerWordsMessage: (count: Int) -> String = {
        "Примеры ($it)"
    }
    override val studyFinishedButton: String = "К итогам"
    override val noKanjiTranslationsLabel: String = "[Нет перевода]"

    override val altStrokeEvaluatorTitle: String = "Строгая проверка черт"
    override val altStrokeEvaluatorMessage: String = "Альтернативный алгоритм оценки написания"

    override val allowPeekingTitle: String = "Разрешить подсматривать кандзи"
    override val allowPeekingMessage: String =
        "Удерживайте кнопку, чтобы увидеть иероглиф целиком. Подсматривание засчитывается как ошибка."
    override val peekButton: String = "Удерживайте, чтобы подсмотреть"
    override val peekedMistakeNote: String = "Вы подсмотрели — засчитано как ошибка"

    override val variantsTitle: String = "Варианты: "
    override val variantsHint: String = "Нажмите, чтобы показать"
    override val unicodeTitle: (String) -> String = { "Unicode: $it" }
    override val strokeCountTitle: (count: Int) -> String = { "Черт: $it" }
}

object RussianVocabPracticeStrings : VocabPracticeStrings {
    override val configurationTitle: (practiceType: String) -> String = {
        "Практика слов・$it"
    }
    override val readingMeaningConfigurationTitle: String = "Всегда показывать значения"
    override val readingMeaningConfigurationMessage: String =
        "Показывать значения до выбора ответа"
    override val translationInFrontConfigurationTitle: String = "Перевод на лицевой стороне"
    override val translationInFrontConfigurationMessage: String =
        "Показывать перевод вместо слова на закрытой карточке"
    override val writingKanaReadingConfigurationTitle: String = "Показывать чтение каной"
    override val writingKanaReadingConfigurationMessage: String =
        "Показывать чтение каной до ввода ответа"
    override val detailsButton: String = "Подробнее"
}

object RussianInfoScreenStrings : InfoScreenStrings {
    override val strokesMessage: (count: Int) -> AnnotatedString = {
        buildAnnotatedString {
            append("Черт: ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(it.toString()) }
        }
    }
    override val clipboardCopyMessage: String = "Скопировано"
    override val radicalsSectionTitle: (count: Int) -> String = { "Ключи ($it)" }
    override val noRadicalsMessage: String = "Нет ключей"
    override val wordsSectionTitle: (count: Int) -> String = { "Выражения ($it)" }
    override val romajiMessage: (romaji: List<String>) -> String = {
        "Чтение ромадзи: ${it.joinToString()}"
    }
    override val gradeMessage: (grade: Int) -> String = {
        when {
            it <= 6 -> "Дзёё кандзи, изучается в $it классе"
            it == 8 -> "Дзёё кандзи, изучается в средней школе"
            it >= 9 -> "Дзиммэйё кандзи, используется в именах"
            else -> throw IllegalStateException("Unknown grade $it")
        }
    }
    override val jlptMessage: (level: Int) -> String = { "Уровень JLPT: N$it" }
    override val frequencyMessage: (frequency: Int) -> String = {
        "$it-й из 2500 самых частых кандзи в газетах"
    }
    override val radicalsHeader: String = "Ключи"
    override val vocabHeader: String = "Слова"
    override val sentencesHeader: String = "Предложения"
    override val addToDeckButton: String = "В колоду"
    override val lettersHeader: String = "Знаки"
    override val senseHeader: String = "Значения"
}

object RussianReminderNotificationStrings : ReminderNotificationStrings {
    override val channelName: String = "Напоминания о повторении"
    override val title: String = "Пора повторять!"
    override val noDetailsMessage: String = "Продолжите изучение японского языка"
    override val newOnlyMessage: (Int) -> String = {
        "Сегодня новых карточек: $it"
    }
    override val dueOnlyMessage: (Int) -> String = {
        "Сегодня карточек к повторению: $it"
    }
    override val message: (Int, Int) -> String = { new, due ->
        "Новых карточек: $new, к повторению: $due"
    }
}

object RussianAccountScreenStrings : AccountScreenStrings {
    override val title = "Аккаунт"
    override val loggedOutMessage = "Вход не выполнен"
    override val signInButton = "Войти"
    override val signOutButton = "Выйти"
    override val refreshButton = "Обновить"
    override val emailTitle = "E-mail"
    override val subscriptionTitle = "Подписка"
    override val subscriptionStatusActive = "Активна"
    override val subscriptionStatusExpired = "Истекла"
    override val subscriptionStatusInactive = "Неактивна"
    override val subscriptionValidUntilTemplate = "Действует до %s"
    override val issueNoConnectionTitle = "Нет подключения"
    override val issueNoConnectionMessage = "Показаны кэшированные данные"
    override val issueSessionExpiredTitle = "Сессия истекла"
    override val issueSessionExpiredMessage = "Нажмите, чтобы войти снова"
    override val issueSubscriptionOutdatedTitle = "Статус подписки устарел"
    override val issueSubscriptionOutdatedMessage = "Нажмите, чтобы обновить"
    override val issueOtherTitle = "Ошибка"
    override val issueOtherMessageFallback = "Неизвестная ошибка"
}

object RussianSyncScreenStrings : SyncScreenStrings {
    override val title = "Синхронизация Google Диск"
    override val guideTitle = "Синхронизация через Google Диск"
    override val googleDriveSubtitle = "Скрытая папка приложения (drive.appdata)"
    override val guideMessage =
        "Войдите через Google, чтобы сохранять и синхронизировать колоды, прогресс SRS и настройки между устройствами в приватной папке вашего Google Диска."
    override val offlineNote =
        "Необязательно: Eiji полностью работает офлайн без входа. Доступ запрашивается только к собственной папке приложения."
    override val signInButton = "Войти через Google"
    override val signingInMessage = "Ожидание входа через Google..."
    override val cancelSignInButton = "Отмена"
    override val signOutButton = "Выйти"
    override val connectedAccountTitle = "Google Диск подключён"
    override val connectedAccountFallback = "Приватная папка приложения"
    override val notConfiguredTitle = "Синхронизация Google не настроена"
    override val notConfiguredMessage =
        "Учётные данные Google OAuth для Desktop не заданы при сборке."
    override val playServicesMissingTitle = "Сервисы Google Play недоступны"
    override val playServicesMissingMessage =
        "Синхронизация с Google Диском на Android требует сервисы Google Play, которые отсутствуют или отключены на этом устройстве. Локальное резервное копирование по-прежнему доступно."
    override val safetyBackupNote =
        "Перед применением данных из облака автоматически сохраняется локальная резервная копия."
    override val syncButton = "Синхронизировать"
    override val statusTitle = "Статус"
    override val statusMessageIdle = "Автосинхронизация отключена. Нажмите «Синхронизировать» вручную."
    override val statusMessageLoading = "Проверка обновлений на Google Диске..."
    override val statusMessageDataDiffer = "Локальные и облачные данные различаются"
    override val statusMessageLocalNewer = "Есть локальные изменения для выгрузки"
    override val statusMessageUpToDate = "Синхронизировано с Google Диском"
    override val statusMessageError = "Ошибка синхронизации"
    override val statusMessageUploading = "Выгрузка на Google Диск..."
    override val statusMessageDownloading = "Загрузка с Google Диска..."
    override val statusMessageCanceled = "Отменено. Нажмите «Синхронизировать» для повтора."
    override val localDataTitle = "Локальные данные"
    override val localDataIdTemplate = "ID: %s"
    override val localDataTimestampTemplate = "Обновлено: %s"

    override val errorNoConnectionTitle = "Нет подключения"
    override val errorNoConnectionMessage =
        "Не удалось связаться с Google Диском. Локальный прогресс сохранён офлайн."
    override val errorSessionExpiredTitle = "Авторизация истекла"
    override val errorSessionExpiredMessage = "Войдите через Google снова, чтобы продолжить синхронизацию."
    override val errorOtherTitle = "Ошибка синхронизации"
    override val errorOtherMessageFallback = "Неизвестная ошибка"

    override val safetyBackupsTitle = "Восстановление из страховочной копии"
    override val safetyBackupsSubtitle =
        "Локальные копии, сохранённые перед применением данных из облака"
    override val safetyBackupsSummaryTemplate = "Копий: %s · %s"
    override val safetyBackupsKeepLabel = "Хранить страховочных копий"
    override val safetyBackupsEmpty = "Страховочные копии не найдены."
    override val safetyBackupRestoreButton = "Восстановить"
    override val safetyBackupRestoreConfirmTitle = "Восстановить страховочную копию?"
    override val safetyBackupRestoreConfirmMessage =
        "Текущие локальные данные будут заменены копией от %s (%s)."
    override val safetyBackupRestoreConfirmButton = "Восстановить"
    override val safetyBackupRestoreSuccess = "Страховочная копия восстановлена."
    override val safetyBackupRestoreError = "Ошибка восстановления: %s"
    override val safetyBackupDeleteButton = "Удалить"
    override val safetyBackupDeleteConfirmTitle = "Удалить страховочную копию?"
    override val safetyBackupDeleteConfirmMessage =
        "Удалить копию от %s (%s)? Это действие нельзя отменить."
    override val safetyBackupDeleteConfirmButton = "Удалить"
    override val safetyBackupsDeleteOlderButton = "Удалить все старше 3 последних"
    override val safetyBackupsDeleteOlderConfirmTitle = "Удалить старые страховочные копии?"
    override val safetyBackupsDeleteOlderConfirmMessage =
        "Удалить старые копии (%s) и оставить 3 последние? Это действие нельзя отменить."
    override val safetyBackupsDeleteAllButton = "Удалить все"
    override val safetyBackupsDeleteAllConfirmTitle = "Удалить все страховочные копии?"
    override val safetyBackupsDeleteAllConfirmMessage =
        "Удалить все страховочные копии (%s, %s)? Это действие нельзя отменить."
    override val safetyBackupDeleteError = "Ошибка удаления: %s"
}

object RussianSyncDialogStrings : SyncDialogStrings {
    override val title = "Синхронизация Google Диск"
    override val buttonCancel = "Отмена"
    override val buttonUpload = "Выгрузить локальные"
    override val buttonDownload = "Загрузить с Диска"
    override val buttonSyncSettings = "Настройки синхронизации"
    override val uploadingMessage = "Выгрузка копии на Google Диск..."
    override val downloadingMessage = "Создание страховочной копии и восстановление с Google Диска..."
    override val conflictRemoteNewerTitle = "В облаке есть более новые данные"
    override val conflictRemoteNewerMessage =
        "Резервная копия на Google Диске новее вашей локальной. Применить данные из облака?"
    override val conflictIncompatibleTitle = "Конфликт данных"
    override val conflictIncompatibleMessage =
        "Локальные и облачные данные разошлись и не могут быть объединены автоматически. Выберите, какую копию оставить."
    override val conflictConfirmUploadTitle = "Подтвердите выгрузку на Google Диск"
    override val conflictConfirmUploadMessage =
        "Проверьте локальные и облачные данные перед выгрузкой."
    override val conflictLocalEmptyWarning =
        "Внимание: локальные данные пусты (0 колод, 0 повторений). Выгрузка может перезаписать облако пустой базой."
    override val conflictRemoteEmptyWarning =
        "Внимание: облачная копия пуста (0 колод, 0 повторений). Загрузка сотрёт ваш локальный прогресс."
    override val conflictLocalSectionTitle = "Это устройство (локально)"
    override val conflictRemoteSectionTitle = "Google Диск (облако)"
    override val conflictCountsTemplate = "Колоды: %s · Повторения: %s"
    override val conflictCountsUnknown = "Колоды / Повторения: неизвестно (старая копия)"
    override val conflictNoRemoteBackup = "В облаке ещё нет копии"
    override val conflictUpdatedTemplate = "Обновлено: %s"
    override val conflictRemoteTimeLabel = "Время копии в облаке"
    override val safetyBackupNotice =
        "Перед применением облачных данных автоматически сохраняется локальная резервная копия."
    override val errorNoNetworkTitle = "Нет сети"
    override val errorNoNetworkMessage = "Не удалось подключиться к Google Диску."
    override val errorNotAuthenticatedTitle = "Авторизация истекла"
    override val errorNotAuthenticatedMessage = "Войдите через Google снова в настройках синхронизации."
    override val errorUnexpectedErrorTitle = "Неожиданная ошибка"
    override val errorUnexpectedErrorMessage = "Неизвестная проблема"
    override val errorUnsupportedDataTitle = "Формат данных в облаке не поддерживается"
    override val errorUnsupportedDataMessage =
        "Копия на Google Диске создана в более новой версии Eiji и несовместима с текущей. Обновите приложение или перезапишите облако локальной копией."
}

object RussianSyncSnackbarStrings : SyncSnackbarStrings {
    override val errorNoConnection = "Нет подключения"
    override val errorNotAuthenticated = "Авторизация Google истекла"
    override val errorDataNotSupported = "Формат данных не поддерживается"
    override val errorMessageTemplate = "Ошибка синхронизации: %s"
    override val errorMessageNoReason = "Ошибка синхронизации"
    override val actionButton = "Подробнее"
}

object RussianDesktopMigrationStrings : DesktopMigrationStrings {
    override val title: String = "Скопировать данные из Kanji Dojo?"
    override val message: String =
        "Eiji хранит данные на компьютере в отдельной папке. На этом компьютере найдены данные оригинального Kanji Dojo."
    override val sourceFolderLabel: String = "Исходная папка Kanji Dojo"
    override val targetFolderLabel: String = "Новая папка Eiji"
    override val foundItemsTitle: String = "Найденные данные для копирования:"
    override val itemDatabase: String = "База прогресса (user_data.sqlite)"
    override val itemPreferences: String = "Настройки (user.preferences_pb)"
    override val itemBackups: String = "Локальные резервные копии (backups)"
    override val itemSyncSafetyBackups: String = "Страховочные копии синхронизации (sync_safety_backups)"
    override val copyOnlyNote: String =
        "Файлы будут только скопированы. Исходная папка Kanji Dojo не будет перемещена, изменена или удалена."
    override val copyButton: String = "Скопировать в Eiji"
    override val startFreshButton: String = "Начать с чистого листа"
    override val copyingMessage: String = "Копирование данных..."
    override val errorPrefix: String = "Ошибка копирования:"
}
