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

object GermanStrings : Strings {

    override val appName: String = "Eiji"

    override val hiragana: String = "Hiragana"
    override val katakana: String = "Katakana"

    override val kunyomi: String = "Kun"
    override val onyomi: String = "On"

    override val loading: String = "Laden"

    override val letterPracticeTypeWriting: String = "Schreiben"
    override val letterPracticeTypeReading: String = "Karteikarten"
    override val vocabPracticeTypeFlashcard: String = "Karteikarten"
    override val vocabPracticeTypeReadingPicker: String = "Lesungsauswahl"
    override val vocabPracticeTypeWriting: String = "Schreiben"

    override val reviewStateDone: String = "Erledigt"
    override val reviewStateDue: String = "Fällig"
    override val reviewStateNew: String = "Neu"

    override val home: HomeStrings = GermanHomeStrings
    override val commonDashboard = GermanCommonDashboardStrings
    override val dailyLimit: DailyLimitStrings = GermanDailyLimitStrings
    override val tutorialDialog: TutorialDialogStrings = GermanTutorialDialogStrings

    override val stats: StatsStrings = GermanStatsStrings
    override val search: SearchStrings = GermanSearchStrings
    override val alternativeDialog: AlternativeDialogStrings = GermanAlternativeDialogStrings

    override val settings: SettingsStrings = GermanSettingsStrings
    override val reminderDialog: ReminderDialogStrings = GermanReminderDialogStrings
    override val about: AboutStrings = GermanAboutStrings
    override val backup: BackupStrings = GermanBackupStrings
    override val desktopMigration: DesktopMigrationStrings = GermanDesktopMigrationStrings
    override val feedback: FeedbackStrings = GermanFeedbackStrings
    override val sponsor: SponsorStrings = GermanSponsorStrings

    override val account: AccountScreenStrings = GermanAccountScreenStrings
    override val sync: SyncScreenStrings = GermanSyncScreenStrings
    override val syncDialog: SyncDialogStrings = GermanSyncDialogStrings
    override val syncSnackbar: SyncSnackbarStrings = GermanSyncSnackbarStrings

    override val deckPicker: DeckPickerStrings = GermanDeckPickerStrings
    override val deckEdit: DeckEditStrings = GermanDeckEditStrings
    override val deckDetails: DeckDetailsStrings = GermanDeckDetailsStrings
    override val commonPractice: CommonPracticeStrings = GermanCommonPracticeStrings
    override val letterPractice: LetterPracticeStrings = GermanLetterPracticeStrings
    override val vocabPractice: VocabPracticeStrings = GermanVocabPracticeStrings
    override val info: InfoScreenStrings = GermanInfoScreenStrings

    override val urlPickerMessage: String = "Öffnen mit"
    override val urlPickerErrorMessage: String = "Webbrowser nicht gefunden"

    override val reminderNotification: ReminderNotificationStrings =
        GermanReminderNotificationStrings

}

object GermanHomeStrings : HomeStrings {
    override val screenTitle: String = "Eiji"
    override val generalDashboardTabLabel: String = "Start"
    override val lettersDashboardTabLabel: String = "Zeichen"
    override val vocabDashboardTabLabel: String = "Vokabeln"
    override val statsTabLabel: String = "Statistik"
    override val searchTabLabel: String = "Suche"
    override val settingsTabLabel: String = "Einstellungen"
}

object GermanCommonDashboardStrings : CommonDashboardStrings {

    override val emptyScreenMessage: (inlineIconId: String) -> AnnotatedString = { inlineIconId ->
        buildAnnotatedString {
            append("Erstelle ein Deck über die Schaltfläche ")
            appendInlineContent(inlineIconId)
            append(". Decks helfen dir, deinen Lernfortschritt zu verfolgen")
        }
    }

    override val mergeButton: String = "Zusammenführen"
    override val mergeCancelButton: String = "Abbrechen"
    override val mergeAcceptButton: String = "Zusammenführen"
    override val mergeTitle: String = "Mehrere Decks zusammenführen"
    override val mergeTitleHint: String = "Titel hier eingeben"
    override val mergeSelectedCount: (Int) -> String = { "$it ausgewählt" }
    override val mergeClearSelectionButton: String = "Leeren"

    override val mergeDialogTitle: String = "Zusammenführen bestätigen"
    override val mergeDialogMessage: (String, List<String>) -> String = { newTitle, mergedTitles ->
        "Folgende ${mergedTitles.size} Decks werden in das neue Deck \"$newTitle\" zusammengeführt: ${mergedTitles.joinToString()}"
    }
    override val mergeDialogCancelButton: String = "Abbrechen"
    override val mergeDialogAcceptButton: String = "Zusammenführen"

    override val sortButton: String = "Sortieren"
    override val sortCancelButton: String = "Abbrechen"
    override val sortAcceptButton: String = "Anwenden"
    override val sortTitle: String = "Reihenfolge der Decks ändern"
    override val sortByTimeTitle: String = "Nach letzter Wiederholung sortieren"

    override val itemTimeMessage: (Duration?) -> String = {
        "Letzte Wiederholung: " + when {
            it == null -> "Nie"
            it.inWholeDays == 1L -> "vor 1 Tag"
            it.inWholeDays > 0 -> "vor ${it.inWholeDays} Tagen"
            else -> "vor < 1 Tag"
        }
    }
    override val itemTotal: String = "Gesamt"
    override val itemDone: String = "Erledigt"
    override val itemReview: String = "Fällig"
    override val itemNew: String = "Neu"
    override val dailyPracticeTitle: String = "Tägliche Übung"
    override val dailyPracticeNew: (Int) -> String = { "Neu ($it)" }
    override val dailyPracticeDue: (Int) -> String = { "Fällig ($it)" }
    override val itemGraphProgressTitle: String = "Fortschritt"

    override val selectedPracticeTypeTemplate: (practiceType: String) -> String = {
        "Übungsart: $it"
    }
}

object GermanDailyLimitStrings : DailyLimitStrings {
    override val enableSwitchTitle: String = "Tageslimit"
    override val enableSwitchDescription: String =
        "Anzahl der täglichen Wiederholungen begrenzen"
    override val lettersSectionTitle: String = "Zeichen"
    override val vocabSectionTitle: String = "Vokabeln"
    override val combinedLimitSwitchTitle: String = "Kombiniertes Limit"
    override val combinedLimitSwitchDescription: String = "Limit für alle Übungsarten teilen"
    override val newLabel: String = "Neu"
    override val dueLabel: String = "Fällig"
    override val noteMessage: String =
        "Hinweis: Schreib- und Leseübungen werden getrennt auf das Limit angerechnet"
    override val button: String = "Speichern"
    override val changesSavedMessage: String = "Gespeichert"
}

object GermanTutorialDialogStrings : TutorialDialogStrings {
    override val title: String = "Anleitung"

    override val page1: String = """
        • Die App nutzt das Spaced-Repetition-System (SRS) — eine effektive Lernmethode, die Wiederholungen optimal an dein Gedächtnis anpasst
        • Nach jeder Wiederholung plant SRS den nächsten Termin je nachdem, wie gut du dich erinnern konntest
        • Erinnerst du dich leicht, verlängert sich das Intervall. Fällt es schwer, wird es verkürzt
    """.trimIndent()

    override val page2Top: String = """
        • Um deine Erinnerungsfähigkeit einzuschätzen, bietet dir die App nach der Antwort verschiedene Bewertungsstufen
    """.trimIndent()

    override val page2Bottom: String = """
        • Wähle die Option, die am besten widerspiegelt, wie sicher du die Antwort wusstest
        • Durch ehrliche Selbsteinschätzung passt die App das Lerntempo optimal an dich an
    """.trimIndent()

    override val page3Top: String = """
        • Jeden Tag wird der Status jedes gelernten Elements aktualisiert
        • Die App schlägt neue Karten sowie fällige Wiederholungen vor
    """.trimIndent()

    override val page3Bottom: String = """
        • Du kannst ein Tageslimit festlegen, um dein Lernpensum angenehm zu halten
    """.trimIndent()

    override val page4Top: String = """
        • Erstelle zuerst ein Deck, um mit der App zu beginnen
        • Decks organisieren deine Lerninhalte. Es gibt Zeichen- und Vokabeldecks
    """.trimIndent()

    override val page4Bottom: String = """
        • Du kannst eigene Decks von Grund auf erstellen oder vorgefertigte Decks auswählen
    """.trimIndent()

    override val page5: String = """
        • Sobald ein Deck erstellt ist, kannst du mit dem Üben beginnen
        • Probiere alle verschiedenen Übungsmodi aus
        • Bleib konsequent — regelmäßiges Üben ist der Schlüssel zum Erfolg. Passe das Tageslimit bei Bedarf an
        • Viel Erfolg beim Japanischlernen! \(^_^)/
    """.trimIndent()
}

private val germanMonths = listOf(
    "Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug",
    "Sep", "Okt", "Nov", "Dez"
)

private fun formatGermanDuration(duration: Duration): String = when {
    duration.inWholeHours > 0 -> "${duration.inWholeHours} Std. ${duration.inWholeMinutes % 60} Min."
    duration.inWholeMinutes > 0 -> "${duration.inWholeMinutes} Min. ${duration.inWholeSeconds % 60} Sek."
    else -> "${duration.inWholeSeconds} Sek."
}

object GermanStatsStrings : StatsStrings {
    override val todayTitle: String = "Heute"
    override val monthTitle: String = "Dieser Monat"
    override val monthLabel: (day: LocalDate) -> String = {
        it.run { "${germanMonths[monthNumber - 1]} $year" }
    }
    override val yearTitle: String = "Dieses Jahr"
    override val yearDaysPracticedLabel = { practicedDays: Int, daysInYear: Int ->
        "Geübte Tage: $practicedDays/$daysInYear"
    }
    override val totalTitle: String = "Gesamt"
    override val timeSpentTitle: String = "Lernzeit"
    override val reviewsCountTitle: String = "Wiederholungen"
    override val formattedDuration: (Duration) -> String = { formatGermanDuration(it) }
    override val uniqueLettersReviewed: String = "Verschiedene Zeichen"
    override val uniqueWordsReviewed: String = "Verschiedene Wörter"
}

object GermanSearchStrings : SearchStrings {
    override val inputHint: String = "Kanji, Kana, Romaji oder Bedeutung"
    override val exactMatchTitle: String = "Exakter Treffer"
    override val charactersTitle: (count: Int) -> String = { "Zeichen ($it)" }
    override val wordsTitle: (count: Int) -> String = { "Wörter ($it)" }
    override val recentSearchesTitle: String = "Letzte Suchen"
    override val clearHistory: String = "Leeren"
    override val emptyInputMessage: String = "Suche nach Kanji, Kana, Romaji oder englischer Bedeutung"
    override val noResultsTitle: String = "Keine Ergebnisse"
    override val noResultsSubtitle: (query: String) -> String = { "Keine Treffer für „$it“" }
    override val clearInputContentDescription: String = "Suche leeren"
    override val removeHistoryItemContentDescription: String = "Entfernen"
    override val radicalsSheetTitle: String = "Nach Radikalen suchen"
    override val radicalsFoundCharacters: String = "Gefundene Zeichen"
    override val radicalsEmptyFoundCharacters: String = "Nichts gefunden"
    override val radicalSheetRadicalsSectionTitle: String = "Radikale"
}

object GermanAlternativeDialogStrings : AlternativeDialogStrings {
    override val title: String = "Alternative Ausdrücke"
    override val readingsTitle: String = "Lesungen"
    override val meaningsTitle: String = "Bedeutungen"
    override val reportButton: String = "Melden"
    override val closeButton: String = "Schließen"
}

object GermanSettingsStrings : SettingsStrings {
    override val analyticsTitle: String = "Analyse"
    override val analyticsMessage: String = "Anonyme Nutzungsdaten senden"
    override val themeTitle: String = "Design"
    override val themeSystem: String = "System"
    override val themeLight: String = "Hell"
    override val themeDark: String = "Dunkel"
    override val themeAmoled: String = "OLED"
    override val accentColorTitle: String = "Akzentfarbe"
    override val accentColorSystem: String = "System"
    override val accentColorPresets: String = "Vorlagen"
    override val accentColorCustom: String = "Benutzerdefiniert"
    override val accentColorCoral: String = "Koralle"
    override val accentColorCrimson: String = "Karmesin"
    override val accentColorBlue: String = "Blau"
    override val accentColorIndigo: String = "Indigo"
    override val accentColorTeal: String = "Petrol"
    override val accentColorGreen: String = "Grün"
    override val accentColorAmber: String = "Bernstein"
    override val accentColorPurple: String = "Violett"
    override val accentColorHue: String = "Farbton"
    override val accentColorSaturation: String = "Sättigung"
    override val accentColorLightness: String = "Helligkeit"
    override val accentColorHexLabel: String = "Hex"
    override val accentColorReset: String = "Zurücksetzen"
    override val languageTitle: String = "Sprache"
    override val languageEnglish: String = "English"
    override val languageJapanese: String = "日本語 (Japanisch)"
    override val languageRussian: String = "Русский (Russisch)"
    override val languageGerman: String = "Deutsch"
    override val navBarStyleTitle: String = "Navigationsleisten-Stil"
    override val navBarStyleDescription: String = "Stil, Beschriftungen und Haptik der unteren Leiste"
    override val navBarStylePreviewLabel: String = "Live-Vorschau"
    override val navBarStyleFloatingIsland: String = "Schwebende Insel"
    override val navBarStyleFloatingIslandDesc: String = "Abgerundete schwebende Leiste mit Pille"
    override val navBarStyleClassicDocked: String = "Klassisch angedockt (M3)"
    override val navBarStyleClassicDockedDesc: String = "Material-3-Leiste über volle Breite mit Labels"
    override val navBarStyleDockedActivePill: String = "Angedockt mit aktiver Pille"
    override val navBarStyleDockedActivePillDesc: String = "Nur Symbole, aktiver Tab mit Label in Pille"
    override val navBarStyleCompactFloatingPill: String = "Kompakte schwebende Pille"
    override val navBarStyleCompactFloatingPillDesc: String = "Schmale zentrierte Pille nur mit Symbolen"
    override val navBarStyleDockedTopIndicator: String = "Oberer Indikator"
    override val navBarStyleDockedTopIndicatorDesc: String = "Dünne obere Linie und gefülltes aktives Symbol"
    override val navBarStyleFloatingGlass: String = "Schwebendes Glas"
    override val navBarStyleFloatingGlassDesc: String = "Halbtransparente Leiste über die volle Breite"
    override val navBarShowLabelsTitle: String = "Beschriftungen anzeigen"
    override val navBarShowLabelsAlways: String = "Immer"
    override val navBarShowLabelsActiveOnly: String = "Nur aktiv"
    override val navBarShowLabelsNever: String = "Nie"
    override val navBarHapticTitle: String = "Haptisches Feedback bei Tab-Wechsel"
    override val navBarHapticDescription: String = "Leichte Vibration beim Wechseln der Tabs"
    override val hapticFeedbackTitle: String = "Haptisches Feedback"
    override val hapticFeedbackDescription: String = "Leichte Vibration beim Tippen auf Elemente"
    override val reminderTitle: String = "Erinnerung"
    override val reminderEnabled: String = "Aktiviert"
    override val reminderDisabled: String = "Deaktiviert"
    override val defaultTab: String = "Start-Tab"
    override val feedbackTitle: String = "Feedback"
    override val account: String = "Konto"
    override val sync: String = "Google Drive-Synchronisierung"
    override val backupTitle: String = "Sicherung & Wiederherstellung"
    override val aboutTitle: String = "Über die App"
    override val pickerDialogCancel: String = "Abbrechen"
    override val pickerDialogApply: String = "Anwenden"
    override val sectionAppearance: String = "Erscheinungsbild"
    override val sectionLearning: String = "Lernen"
    override val sectionDataAndSync: String = "Daten & Synchronisierung"
    override val sectionApp: String = "App"
    override val themeDescription: String = "Helles, dunkles oder tiefschwarzes OLED-Design wählen"
    override val accentColorDescription: String = "Farbe für Akzente und aktive Elemente anpassen"
    override val languageDescription: String = "Oberflächensprache (Wörterbuch bleibt auf Englisch)"
    override val defaultTabDescription: String = "Startbildschirm beim Öffnen der App"
    override val dailyResetTimeDescription: String = "Uhrzeit für das Zurücksetzen der Tagesziele"
    override val reminderDescription: String = "Tägliche Benachrichtigung für deine Lernroutine"
    override val backupDescription: String = "Stapel und Fortschritt lokal sichern oder wiederherstellen"
    override val accountDescription: String = "Anmeldestatus verwalten"
    override val syncDescription: String = "Lernfortschritt geräteübergreifend synchronisieren"
    override val syncPlayServicesUnavailableDescription: String =
        "Erfordert Google Play-Dienste (auf diesem Gerät nicht verfügbar)"
    override val feedbackDescription: String = "Problem melden oder Verbesserung vorschlagen"
    override val aboutDescription: String = "Version, Open-Source-Lizenzen und Danksagungen"
}

object GermanReminderDialogStrings : ReminderDialogStrings {
    override val title: String = "Erinnerung"
    override val noPermissionLabel: String = "Benachrichtigungsberechtigung fehlt"
    override val noPermissionButton: String = "Erlauben"
    override val enabledLabel: String = "Aktiviert"
    override val timeLabel: String = "Uhrzeit"
    override val cancelButton: String = "Schließen"
    override val applyButton: String = "Anwenden"
}

object GermanAboutStrings : AboutStrings {
    override val title: String = "Über die App"
    override val version: (versionName: String) -> String = { "Version: $it" }
    override val forkNotice: String = "Eiji ist ein inoffizieller Fork von Kanji Dojo von syt0r."
    override val licenseSummary: String = "Lizenziert unter GNU GPL-3.0"
    override val forkChangesTitle: String = "Änderungen in diesem Fork"
    override val forkChangesItems: List<String> = listOf(
        "Überarbeitete SQL-Suche mit Ranking für Kanji, Kana, Romaji und Englisch",
        "Modernisierte Oberfläche, Animationen, OLED-Design, System-/Akzentfarben und Fluent-Icons",
        "Benutzeroberfläche auf Englisch, Russisch, Deutsch und Japanisch",
        "Google-Drive-Sync über den privaten App-Ordner (drive.appdata) mit lokalen Sicherheitskopien",
        "Kanji-Vorschau durch Gedrückthalten in der Schreibübung und neu gestaltete Statistik"
    )
    override val versionChangesTitle: String = "Versionsverlauf"
    override val versionChangesDescription: String = "Änderungshistorie der App"
    override val versionChangesButton: String = "Schließen"
    override val githubTitle: String = "Eiji auf GitHub"
    override val githubDescription: String = "Quellcode, Releases und Issue-Tracker"
    override val originalGithubTitle: String = "Original Kanji Dojo (syt0r)"
    override val originalGithubDescription: String = "Ursprüngliches Repository, auf dem dieser Fork basiert"
    override val licenseRowTitle: String = "Lizenz: GNU GPL-3.0"
    override val licenseRowDescription: String = "Freie Open-Source-Lizenz"
    override val creditsTitle: String = "Danksagungen"
    override val creditsDescription: String = "Inter, Noto Sans JP, Wörterbücher und Open-Source-Bibliotheken"
    override val licenseTitle: String = "Lizenz"
    override val licenseNotFound: String = "Lizenztext nicht gefunden"
    override val licenseCloseButton: String = "Schließen"
}

object GermanBackupStrings : BackupStrings {
    override val title: String = "Sicherung & Wiederherstellung"
    override val backupButton: String = "Sicherung erstellen"
    override val restoreButton: String = "Aus Sicherung wiederherstellen"
    override val dataDirectoryLabel: String = "Datenordner"
    override val unknownError: String = "Unbekannter Fehler"
    override val restoreVersionMessage: (Long, Long) -> String = { backupVersion, currentVersion ->
        "Datenbankversion: $backupVersion (Aktuell: $currentVersion)"
    }
    override val restoreTimeMessage: (LocalDateTime) -> String = {
        "Erstellt am: ${it.format(CommonDateTimeFormat)}"
    }
    override val restoreNote: String =
        "Hinweis: Der gesamte aktuelle Fortschritt wird durch die ausgewählte Sicherung ersetzt"
    override val restoreApplyButton: String = "Wiederherstellen"
    override val completeMessage: String = "Fertig"
}

object GermanFeedbackStrings : FeedbackStrings {
    override val title: String = "Feedback"
    override val topicTitle: String = "Thema"
    override val topicGeneral: String = "Allgemein"
    override val topicExpression: (id: Long, screen: FeedbackScreen) -> String = { id, screen ->
        val screenName: String = when (screen) {
            FeedbackScreen.WritingPractice -> "Schreibübung"
            FeedbackScreen.ReadingPractice -> "Leseübung"
            FeedbackScreen.Search -> "Suche"
            FeedbackScreen.CharacterInfo -> "Zeicheninfo"
            FeedbackScreen.VocabPractice -> "Vokabelübung"
        }
        "$screenName, Eintrag $id"
    }
    override val githubIssuesDescription: String =
        "Fehlerberichte, Wörterbuchkorrekturen und Funktionswünsche für Eiji werden über GitHub Issues verwaltet."
    override val githubIssuesButton: String = "GitHub Issues öffnen"
}

object GermanSponsorStrings : SponsorStrings {
    override val message: String = """
        Die Entwicklung von Kanji Dojo begann 2021 durch eine einzelne Person und bleibt für alle kostenlos, die Japanisch lernen möchten.

        Wenn dir die App gefällt, ziehe bitte in Betracht, das Projekt finanziell zu unterstützen — jeder Beitrag zählt.

        Finanzielle Unterstützung hilft dabei, mehr Zeit in Entwicklung, neue Funktionen, Vertonung und Übersetzungen zu investieren.
    """.trimIndent()
    override val forkNotice: String =
        "Unterstützung geht an den ursprünglichen Autor von Kanji Dojo, syt0r. Der Maintainer dieses Forks bittet nicht um Geld."
}

object GermanDeckPickerStrings : DeckPickerStrings {

    override val title: String = "Deck auswählen"

    override val customDeckButton: String = "Leer erstellen"
    override val kanaTitle: String = "Kana"

    override val kanaDescription = { urlColor: Color ->
        buildAnnotatedString {
            append(
                "Japanische Kana-Zeichen sind Silbenschriften des japanischen Schriftsystems. Es gibt zwei Hauptarten von Kana:\n" +
                    " • Hiragana – für einheimische japanische Wörter und grammatische Endungen\n" +
                    " • Katakana – häufig für Fremdwörter, Namen und Fachbegriffe\n" +
                    "Kana-Zeichen bilden Lauteinheiten und sind unverzichtbar zum Lesen und Schreiben auf Japanisch. "
            )
            withClickableUrl(
                url = "https://de.wikipedia.org/wiki/Kana",
                color = urlColor
            ) {
                append("Mehr Infos.")
            }
        }
    }
    override val hiragana: String = "Hiragana"
    override val katakana: String = "Katakana"

    override val jltpTitle: String = "JLPT"
    override val jlptDescription: StringResolveScope<AnnotatedString> = {
        buildAnnotatedString {
            append("Der Japanese-Language Proficiency Test (JLPT) ist eine standardisierte Prüfung zur Bewertung von Japanischkenntnissen für Nicht-Muttersprachler. ")
            withClickableUrl(
                url = "https://de.wikipedia.org/wiki/Japanese-Language_Proficiency_Test",
                color = MaterialTheme.extraColorScheme.link
            ) {
                append("Mehr Infos.")
            }
        }
    }
    override val jlptItem: (level: Int) -> String = { "JLPT・N$it" }

    override val gradeTitle: String = "Schulstufen"
    override val gradeDescription = { urlColor: Color ->
        buildAnnotatedString {
            withClickableUrl("https://de.wikipedia.org/wiki/J%C5%8Dy%C5%8D-Kanji", urlColor) {
                append("Jōyō-Kanji")
            }
            append(" ist eine offizielle Liste von 2.136 häufig verwendeten Schriftzeichen des japanischen Bildungsministeriums. ")
            append("Alle diese Zeichen werden in japanischen Schulen gelehrt:\n")
            append(" • 1.026 Kanji in der Grundschule (Klasse 1–6, ")
            withClickableUrl("https://de.wikipedia.org/wiki/Ky%C5%8Diku-Kanji", urlColor) {
                append("Kyōiku-Kanji")
            }
            append(")\n")
            append(" • 1.110 weitere Kanji in der Mittel- und Oberstufe (Klasse 7–12)")
        }
    }
    override val gradeItemNumbered: (Int) -> String = { "Klasse $it" }
    override val gradeItemSecondary: String = "Sekundarstufe"
    override val gradeItemNames: String = "Namens-Kanji (Jinmeiyō)"
    override val gradeItemNamesVariants: String = "Jinmeiyō-Varianten der Jōyō-Kanji"

    override val wanikaniTitle: String = "WaniKani"
    override val wanikaniDescription = { urlColor: Color ->
        buildAnnotatedString {
            append("Kanji-Listen nach den Stufen der Website WaniKani von Tofugu. ")
            withClickableUrl("https://www.wanikani.com/kanji?difficulty=pleasant", urlColor) {
                append("Mehr Infos. ")
            }
        }
    }
    override val wanikaniItem: (Int) -> String = { "WaniKani Stufe $it" }

    override val vocabOtherTitle: String = "Sonstiges"
    override val vocabOtherDescription: AnnotatedString = buildAnnotatedString {
        append("Eine Sammlung kleiner Vokabeldecks zu alltäglichen Themen für den Einstieg")
    }

    override val vocabDeckItemWordsCountLabel: (words: Int) -> String = { "$it Wörter" }

    override val vocabDeckTitleTime: String = "Zeit"
    override val vocabDeckTitleWeek: String = "Wochentage"
    override val vocabDeckTitleCommonVerbs: String = "Häufige Verben"
    override val vocabDeckTitleColors: String = "Farben"
    override val vocabDeckTitleRegularFood: String = "Alltägliches Essen"
    override val vocabDeckTitleJapaneseFood: String = "Japanisches Essen"
    override val vocabDeckTitleGrammarTerms: String = "Grammatikbegriffe"
    override val vocabDeckTitleAnimals: String = "Tiere"
    override val vocabDeckTitleBody: String = "Körper"
    override val vocabDeckTitleCommonPlaces: String = "Orte"
    override val vocabDeckTitleCities: String = "Städte"
    override val vocabDeckTitleTransport: String = "Verkehr"

}

object GermanDeckEditStrings : DeckEditStrings {
    override val createTitle: String = "Deck erstellen"
    override val ediTitle: String = "Deck bearbeiten"
    override val searchHint: String = "Kana oder Kanji eingeben"
    override val editingModeSearchTitle: String = "Suche"
    override val editingModeRemovalTitle: String = "Entfernen"
    override val editingModeDetailsTitle: String = "Details"
    override val vocabDetailsEmptyMessage: (inlineIconId: String) -> AnnotatedString = {
        buildAnnotatedString {
            append("Keine Karten. Speichere das Deck und nutze das Symbol ")
            appendInlineContent(it)
            append(" in der Suche, beim Üben oder an anderen Stellen der App, um Karten hinzuzufügen")
        }
    }
    override val completeMessage: String = "Fertig"
    override val saveTitle: String = "Änderungen speichern"
    override val saveInputHint: String = "Deck-Titel"
    override val saveButtonDefault: String = "Speichern"
    override val saveButtonCompleted: String = "Fertig"
    override val deleteTitle: String = "Löschen bestätigen"
    override val deleteMessage: (deckTitle: String) -> String = {
        "Möchtest du das Deck \"$it\" wirklich löschen?"
    }
    override val deleteButtonDefault: String = "Löschen"
    override val deleteButtonCompleted: String = "Fertig"

    override val unknownTitle: String = "Unbekannte Zeichen"
    override val unknownMessage: (characters: List<String>) -> String = {
        "Einige Zeichen wurden nicht gefunden: ${it.joinToString()}"
    }
    override val unknownButton: String = "Schließen"

    override val leaveConfirmationTitle: String = "Verlassen bestätigen"
    override val leaveConfirmationMessage: String = "Alle Änderungen gehen verloren"
    override val leaveConfirmationCancel: String = "Abbrechen"
    override val leaveConfirmationAccept: String = "Verlassen"
}

object GermanDeckDetailsStrings : DeckDetailsStrings {
    override val emptyListMessage: String = "Hier ist nichts"
    override val detailsGroupTitle: (index: Int) -> String = { "Gruppe $it" }
    override val firstTimeReviewMessage: (LocalDateTime?) -> String = {
        "Erste Wiederholung: " + when (it) {
            null -> "Nie"
            else -> groupDetailsDateTimeFormatter(it)
        }
    }
    override val lastTimeReviewMessage: (LocalDateTime?) -> String = {
        "Letzte Wiederholung: " + when (it) {
            null -> "Nie"
            else -> groupDetailsDateTimeFormatter(it)
        }
    }
    override val groupDetailsButton: String = "Start"

    override val expectedReviewDate: (LocalDate?) -> String =
        { "Nächste Wiederholung: ${it ?: "-"}" }
    override val lastReviewDate: (LocalDateTime?) -> String = {
        "Letzte Wiederholung: ${it?.date ?: "-"}"
    }
    override val repetitions: (Int) -> String = { "Wiederholungen: $it" }
    override val lapses: (Int) -> String = { "Fehlversuche: $it" }

    override val dialogCommon: LetterDeckDetailDialogCommonStrings =
        GermanLetterDeckDetailDialogCommonStrings
    override val filterDialog: FilterDialogStrings = GermanFilterDialogStrings
    override val sortDialog: SortDialogStrings = GermanSortDialogStrings
    override val layoutDialog: PracticePreviewLayoutDialogStrings =
        GermanPracticePreviewLayoutDialogStrings

    override val multiselectTitle: (selectedCount: Int) -> String = { "$it ausgewählt" }
    override val multiselectDataNotLoaded: String = "Wird geladen, bitte warten…"
    override val multiselectNoSelected: String = "Mindestens eine Gruppe auswählen"

    override val filterAllLabel: String = "Alle"
    override val filterNoneLabel: String = "Keine"
    override val kanaGroupsModeActivatedLabel: String = "Kana-Gruppenmodus"
    override val shareLetterDeckClipboardMessage: String =
        "Zeichen des Decks in die Zwischenablage kopiert"

}

object GermanLetterDeckDetailDialogCommonStrings : LetterDeckDetailDialogCommonStrings {
    override val buttonCancel: String = "Abbrechen"
    override val buttonApply: String = "Anwenden"
}

object GermanFilterDialogStrings : FilterDialogStrings {
    override val title: String = "Filter"
}

object GermanSortDialogStrings : SortDialogStrings {
    override val title: String = "Sortierung"
    override val sortOptionAddOrder: String = "Hinzugefügt"
    override val sortOptionAddOrderHint: String = "↑ Neue zuletzt\n↓ Neue zuerst"
    override val sortOptionFrequency: String = "Häufigkeit"
    override val sortOptionFrequencyHint: String =
        "Häufigkeit eines Zeichens in Zeitungen\n↑ Häufige zuerst\n↓ Seltene zuerst"
    override val sortOptionName: String = "Name"
    override val sortOptionNameHint: String = "↑ Aufsteigend\n↓ Absteigend"
    override val sortOptionReviewTime: String = "Fälligkeit"
    override val sortOptionReviewTimeHint: String =
        "↑ Nie wiederholte zuerst\n↓ Am spätesten fällige zuerst"
}

object GermanPracticePreviewLayoutDialogStrings : PracticePreviewLayoutDialogStrings {
    override val title: String = "Layout"
    override val singleCharacterOptionLabel: String = "Einzelzeichen"
    override val groupsOptionLabel: String = "Gruppen"
    override val kanaGroupsTitle: String = "Kana-Gruppen"
    override val kanaGroupsSubtitle: String =
        "Gruppen nach Kana-Tabelle bilden, wenn alle Kana-Zeichen enthalten sind"
}

object GermanCommonPracticeStrings : CommonPracticeStrings {
    override val configurationTitle: String = "Übungseinstellungen"
    override val configurationSelectedItemsLabel: String = "Ausgewählt:"
    override val configurationCharactersPreview: String = "Zeichenvorschau"
    override val shuffleConfigurationTitle: String = "Mischen"
    override val shuffleConfigurationMessage: String = "Zufällige Reihenfolge"
    override val configurationCompleteButton: String = "Start"

    override val additionalKanaReadingsNote: (List<String>) -> String = {
        "Hinweis: kann auch als ${it.joinToString()} geschrieben werden"
    }

    override val formattedSrsInterval: (Duration) -> String = {
        formattedSrsDuration(it, dayLabel = "T", hourLabel = "Std", minuteLabel = "Min", secondLabel = "Sek")
    }
    override val flashcardRevealButton: String = "Antwort zeigen"
    override val againButton: String = "Nochmal"
    override val hardButton: String = "Schwer"
    override val goodButton: String = "Gut"
    override val easyButton: String = "Leicht"

    override val summaryTimeSpentValue: (Duration) -> String = { formatGermanDuration(it) }

    override val earlyFinishDialogTitle: String = "Übung beenden?"
    override val earlyFinishDialogMessage: String =
        "Zur Zusammenfassung wechseln? Dein aktueller Fortschritt ist bereits gespeichert"
    override val earlyFinishDialogCancelButton: String = "Abbrechen"
    override val earlyFinishDialogAcceptButton: String = "Beenden"
}

object GermanLetterPracticeStrings : LetterPracticeStrings {
    override val configurationTitle: (practiceType: String) -> String = { "Zeichenübung・$it" }
    override val hintStrokesTitle: String = "Strichhinweise"
    override val hintStrokesMessage: String = "Wann Hilfsstriche angezeigt werden"
    override val hintStrokeNewOnlyMode: String = "Nur für neue"
    override val hintStrokeAllMode: String = "Für alle"
    override val hintStrokeNoneMode: String = "Nie"
    override val inputModeTitle: String = "Eingabemodus"
    override val inputModeMessage: String =
        "Jeden Strich einzeln oder das gesamte Zeichen prüfen"
    override val inputModeStroke: String = "Strich"
    override val inputModeCharacter: String = "Zeichen"
    override val kanaRomajiTitle: String = "Romaji in Kana-Übung"
    override val kanaRomajiMessage: String =
        "Bei Kana-Wiederholungen Romaji statt Kana anzeigen"
    override val noTranslationLayoutTitle: String = "Ohne Übersetzung"
    override val noTranslationLayoutMessage: String =
        "Zeichenbedeutungen während der Schreibübung ausblenden"
    override val leftHandedModeTitle: String = "Linkshändermodus"
    override val leftHandedModeMessage: String =
        "Passt die Position des Eingabefelds im Querformat an"

    override val headerWordsMessage: (count: Int) -> String = {
        "Beispiele ($it)"
    }
    override val studyFinishedButton: String = "Zusammenfassung"
    override val noKanjiTranslationsLabel: String = "[Keine Übersetzungen]"

    override val altStrokeEvaluatorTitle: String = "Strenge Strichprüfung"
    override val altStrokeEvaluatorMessage: String = "Alternativer Algorithmus zur Strichbewertung"

    override val allowPeekingTitle: String = "Spicken auf das Kanji erlauben"
    override val allowPeekingMessage: String =
        "Taste gedrückt halten, um das ganze Zeichen anzuzeigen. Spicken zählt als Fehler."
    override val peekButton: String = "Gedrückt halten zum Spicken"
    override val peekedMistakeNote: String = "Gespickt — als Fehler gewertet"

    override val variantsTitle: String = "Varianten: "
    override val variantsHint: String = "Tippen zum Anzeigen"
    override val unicodeTitle: (String) -> String = { "Unicode: $it" }
    override val strokeCountTitle: (count: Int) -> String = { "Strichanzahl: $it" }
}

object GermanVocabPracticeStrings : VocabPracticeStrings {
    override val configurationTitle: (practiceType: String) -> String = {
        "Vokabelübung・$it"
    }
    override val readingMeaningConfigurationTitle: String = "Bedeutungen immer zeigen"
    override val readingMeaningConfigurationMessage: String =
        "Bedeutung auch vor der Antwortauswahl anzeigen"
    override val translationInFrontConfigurationTitle: String = "Übersetzung vorne"
    override val translationInFrontConfigurationMessage: String =
        "Übersetzung statt Wort auf der Vorderseite der Karte zeigen"
    override val writingKanaReadingConfigurationTitle: String = "Kana-Lesung anzeigen"
    override val writingKanaReadingConfigurationMessage: String =
        "Kana-Lesung bereits vor der Eingabe anzeigen"
    override val detailsButton: String = "Details"
}

object GermanInfoScreenStrings : InfoScreenStrings {
    override val strokesMessage: (count: Int) -> AnnotatedString = {
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(it.toString()) }
            if (it == 1) append(" Strich")
            else append(" Striche")
        }
    }
    override val clipboardCopyMessage: String = "Kopiert"
    override val radicalsSectionTitle: (count: Int) -> String = { "Radikale ($it)" }
    override val noRadicalsMessage: String = "Keine Radikale"
    override val wordsSectionTitle: (count: Int) -> String = { "Ausdrücke ($it)" }
    override val romajiMessage: (romaji: List<String>) -> String = {
        "Romaji-Lesungen: ${it.joinToString()}"
    }
    override val gradeMessage: (grade: Int) -> String = {
        when {
            it <= 6 -> "Jōyō-Kanji, gelehrt in Klasse $it"
            it == 8 -> "Jōyō-Kanji, gelehrt in der Mittelschule"
            it >= 9 -> "Jinmeiyō-Kanji, verwendet in Namen"
            else -> throw IllegalStateException("Unknown grade $it")
        }
    }
    override val jlptMessage: (level: Int) -> String = { "JLPT-Stufe $it" }
    override val frequencyMessage: (frequency: Int) -> String = {
        "Platz $it der 2500 häufigsten Kanji in Zeitungen"
    }
    override val radicalsHeader: String = "Radikale"
    override val vocabHeader: String = "Vokabeln"
    override val sentencesHeader: String = "Sätze"
    override val addToDeckButton: String = "Zum Deck"
    override val lettersHeader: String = "Zeichen"
    override val senseHeader: String = "Bedeutungen"
}

object GermanReminderNotificationStrings : ReminderNotificationStrings {
    override val channelName: String = "Lern-Erinnerungen"
    override val title: String = "Zeit zum Wiederholen!"
    override val noDetailsMessage: String = "Setze jetzt dein Japanischlernen fort"
    override val newOnlyMessage: (Int) -> String = {
        "$it neue Karten heute zu lernen"
    }
    override val dueOnlyMessage: (Int) -> String = {
        "$it fällige Karten heute zu wiederholen"
    }
    override val message: (Int, Int) -> String = { new, due ->
        "$new neue und $due fällige Karten heute zu wiederholen"
    }
}

object GermanAccountScreenStrings : AccountScreenStrings {
    override val title = "Konto"
    override val loggedOutMessage = "Abgemeldet"
    override val signInButton = "Anmelden"
    override val signOutButton = "Abmelden"
    override val refreshButton = "Aktualisieren"
    override val emailTitle = "E-Mail"
    override val subscriptionTitle = "Abonnement"
    override val subscriptionStatusActive = "Aktiv"
    override val subscriptionStatusExpired = "Abgelaufen"
    override val subscriptionStatusInactive = "Inaktiv"
    override val subscriptionValidUntilTemplate = "Gültig bis %s"
    override val issueNoConnectionTitle = "Keine Verbindung"
    override val issueNoConnectionMessage = "Zwischengespeicherte Daten werden angezeigt"
    override val issueSessionExpiredTitle = "Sitzung abgelaufen"
    override val issueSessionExpiredMessage = "Tippen, um erneut anzumelden"
    override val issueSubscriptionOutdatedTitle = "Abostatus veraltet"
    override val issueSubscriptionOutdatedMessage = "Tippen zum Aktualisieren"
    override val issueOtherTitle = "Fehler"
    override val issueOtherMessageFallback = "Unbekannter Fehler"
}

object GermanSyncScreenStrings : SyncScreenStrings {
    override val title = "Google Drive-Synchronisierung"
    override val guideTitle = "Fortschritt über Google Drive synchronisieren"
    override val googleDriveSubtitle = "Privater App-Datenordner (drive.appdata)"
    override val guideMessage =
        "Melde dich mit Google an, um Decks, SRS-Fortschritt und Einstellungen geräteübergreifend im privaten App-Ordner deines Google Drive zu sichern."
    override val offlineNote =
        "Optional: Eiji funktioniert ohne Anmeldung vollständig offline. Es wird nur auf den privaten App-Ordner von Eiji zugegriffen."
    override val signInButton = "Mit Google anmelden"
    override val signingInMessage = "Warte auf Google-Anmeldung..."
    override val cancelSignInButton = "Abbrechen"
    override val signOutButton = "Abmelden"
    override val connectedAccountTitle = "Google Drive verbunden"
    override val connectedAccountFallback = "Privater App-Datenordner"
    override val notConfiguredTitle = "Google-Sync nicht konfiguriert"
    override val notConfiguredMessage =
        "Google-OAuth-Zugangsdaten für Desktop wurden beim Build nicht angegeben."
    override val playServicesMissingTitle = "Google Play-Dienste nicht verfügbar"
    override val playServicesMissingMessage =
        "Google Drive-Synchronisierung auf Android erfordert Google Play-Dienste, die auf diesem Gerät fehlen oder deaktiviert sind. Lokale Sicherung & Wiederherstellung bleiben verfügbar."
    override val safetyBackupNote =
        "Vor dem Übernehmen von Cloud-Daten wird automatisch eine lokale Sicherheitskopie erstellt."
    override val syncButton = "Jetzt synchronisieren"
    override val statusTitle = "Status"
    override val statusMessageIdle = "Auto-Sync ist deaktiviert. Tippe auf „Jetzt synchronisieren“."
    override val statusMessageLoading = "Prüfe Google Drive auf Updates..."
    override val statusMessageDataDiffer = "Lokale und Cloud-Daten unterscheiden sich"
    override val statusMessageLocalNewer = "Lokale Änderungen zum Hochladen bereit"
    override val statusMessageUpToDate = "Mit Google Drive synchronisiert"
    override val statusMessageError = "Synchronisierungsfehler"
    override val statusMessageUploading = "Lade zu Google Drive hoch..."
    override val statusMessageDownloading = "Lade von Google Drive herunter..."
    override val statusMessageCanceled = "Abgebrochen. Tippe auf „Jetzt synchronisieren“, um es erneut zu versuchen."
    override val localDataTitle = "Lokale Daten"
    override val localDataIdTemplate = "ID: %s"
    override val localDataTimestampTemplate = "Aktualisiert: %s"

    override val errorNoConnectionTitle = "Keine Verbindung"
    override val errorNoConnectionMessage =
        "Google Drive ist nicht erreichbar. Dein lokaler Fortschritt bleibt offline sicher."
    override val errorSessionExpiredTitle = "Autorisierung abgelaufen"
    override val errorSessionExpiredMessage = "Melde dich erneut mit Google an, um weiter zu synchronisieren."
    override val errorOtherTitle = "Synchronisierungsfehler"
    override val errorOtherMessageFallback = "Unbekannter Fehler"

    override val safetyBackupsTitle = "Aus Sicherheitskopie wiederherstellen"
    override val safetyBackupsSubtitle =
        "Automatisch erstellte lokale Sicherungen vor dem Übernehmen von Cloud-Daten"
    override val safetyBackupsSummaryTemplate = "Sicherungen: %s · %s"
    override val safetyBackupsKeepLabel = "Sicherheitskopien behalten"
    override val safetyBackupsEmpty = "Keine lokalen Sicherheitskopien gefunden."
    override val safetyBackupRestoreButton = "Wiederherstellen"
    override val safetyBackupRestoreConfirmTitle = "Sicherheitskopie wiederherstellen?"
    override val safetyBackupRestoreConfirmMessage =
        "Deine aktuellen lokalen Daten werden durch das Backup vom %s (%s) ersetzt."
    override val safetyBackupRestoreConfirmButton = "Wiederherstellen"
    override val safetyBackupRestoreSuccess = "Sicherheitskopie wiederhergestellt."
    override val safetyBackupRestoreError = "Wiederherstellung fehlgeschlagen: %s"
    override val safetyBackupDeleteButton = "Löschen"
    override val safetyBackupDeleteConfirmTitle = "Sicherheitskopie löschen?"
    override val safetyBackupDeleteConfirmMessage =
        "Backup vom %s (%s) löschen? Dies kann nicht rückgängig gemacht werden."
    override val safetyBackupDeleteConfirmButton = "Löschen"
    override val safetyBackupsDeleteOlderButton = "Alle älter als die neuesten 3 löschen"
    override val safetyBackupsDeleteOlderConfirmTitle = "Ältere Sicherheitskopien löschen?"
    override val safetyBackupsDeleteOlderConfirmMessage =
        "%s ältere Sicherheitskopien löschen und die neuesten 3 behalten? Dies kann nicht rückgängig gemacht werden."
    override val safetyBackupsDeleteAllButton = "Alle löschen"
    override val safetyBackupsDeleteAllConfirmTitle = "Alle Sicherheitskopien löschen?"
    override val safetyBackupsDeleteAllConfirmMessage =
        "Alle %s Sicherheitskopien (%s) löschen? Dies kann nicht rückgängig gemacht werden."
    override val safetyBackupDeleteError = "Löschen fehlgeschlagen: %s"
}

object GermanSyncDialogStrings : SyncDialogStrings {
    override val title = "Google Drive-Synchronisierung"
    override val buttonCancel = "Abbrechen"
    override val buttonUpload = "Lokal hochladen"
    override val buttonDownload = "Von Drive laden"
    override val buttonSyncSettings = "Sync-Einstellungen öffnen"
    override val uploadingMessage = "Backup wird zu Google Drive hochgeladen..."
    override val downloadingMessage = "Lokale Sicherheitskopie wird erstellt und Daten von Google Drive werden wiederhergestellt..."
    override val conflictRemoteNewerTitle = "Neuere Cloud-Daten gefunden"
    override val conflictRemoteNewerMessage =
        "Das Backup auf Google Drive ist neuer als deine lokale Kopie. Cloud-Daten übernehmen?"
    override val conflictIncompatibleTitle = "Synchronisierungskonflikt"
    override val conflictIncompatibleMessage =
        "Lokale Daten und Google Drive-Daten haben sich unterschiedlich entwickelt und können nicht automatisch zusammengeführt werden. Wähle, welche Kopie behalten werden soll."
    override val conflictConfirmUploadTitle = "Upload zu Google Drive bestätigen"
    override val conflictConfirmUploadMessage =
        "Prüfe lokale und Cloud-Daten vor dem Hochladen."
    override val conflictLocalEmptyWarning =
        "Warnung: Lokale Daten sind leer (0 Decks, 0 Wiederholungen). Hochladen könnte Cloud-Daten mit leeren Daten überschreiben."
    override val conflictRemoteEmptyWarning =
        "Warnung: Cloud-Daten sind leer (0 Decks, 0 Wiederholungen). Herunterladen löscht deinen lokalen Fortschritt."
    override val conflictLocalSectionTitle = "Dieses Gerät (Lokal)"
    override val conflictRemoteSectionTitle = "Google Drive (Cloud)"
    override val conflictCountsTemplate = "Decks: %s · Wiederholungen: %s"
    override val conflictCountsUnknown = "Decks / Wiederholungen: unbekannt (älteres Backup)"
    override val conflictNoRemoteBackup = "Noch kein Cloud-Backup"
    override val conflictUpdatedTemplate = "Aktualisiert: %s"
    override val conflictRemoteTimeLabel = "Zeitstempel des Cloud-Backups"
    override val safetyBackupNotice =
        "Vor dem Anwenden von Cloud-Daten wird automatisch eine lokale Sicherheitskopie gespeichert."
    override val errorNoNetworkTitle = "Kein Netzwerk"
    override val errorNoNetworkMessage = "Keine Verbindung zu Google Drive möglich."
    override val errorNotAuthenticatedTitle = "Autorisierung abgelaufen"
    override val errorNotAuthenticatedMessage = "Melde dich in den Sync-Einstellungen erneut mit Google an."
    override val errorUnexpectedErrorTitle = "Unerwarteter Fehler"
    override val errorUnexpectedErrorMessage = "Unbekanntes Problem"
    override val errorUnsupportedDataTitle = "Cloud-Daten nicht unterstützt"
    override val errorUnsupportedDataMessage =
        "Das Backup auf Google Drive wurde mit einer neueren Version von Eiji erstellt und ist nicht kompatibel. Aktualisiere die App oder überschreibe es mit deiner lokalen Kopie."
}

object GermanSyncSnackbarStrings : SyncSnackbarStrings {
    override val errorNoConnection = "Keine Verbindung"
    override val errorNotAuthenticated = "Google-Autorisierung abgelaufen"
    override val errorDataNotSupported = "Cloud-Daten nicht unterstützt"
    override val errorMessageTemplate = "Sync-Fehler: %s"
    override val errorMessageNoReason = "Sync-Fehler"
    override val actionButton = "Details"
}

object GermanDesktopMigrationStrings : DesktopMigrationStrings {
    override val title: String = "Daten aus Kanji Dojo kopieren?"
    override val message: String =
        "Eiji speichert seine Desktop-Daten in einem eigenen Ordner. Auf diesem Computer wurden vorhandene Kanji-Dojo-Daten gefunden."
    override val sourceFolderLabel: String = "Ursprünglicher Kanji-Dojo-Ordner"
    override val targetFolderLabel: String = "Neuer Eiji-Ordner"
    override val foundItemsTitle: String = "Gefundene Daten zum Kopieren:"
    override val itemDatabase: String = "Fortschrittsdatenbank (user_data.sqlite)"
    override val itemPreferences: String = "Einstellungen (user.preferences_pb)"
    override val itemBackups: String = "Lokale Sicherungen (backups)"
    override val itemSyncSafetyBackups: String = "Sync-Sicherheitskopien (sync_safety_backups)"
    override val copyOnlyNote: String =
        "Dateien werden nur kopiert. Der ursprüngliche Kanji-Dojo-Ordner wird nicht verschoben, verändert oder gelöscht."
    override val copyButton: String = "Daten nach Eiji kopieren"
    override val startFreshButton: String = "Neu beginnen"
    override val copyingMessage: String = "Daten werden kopiert..."
    override val errorPrefix: String = "Kopieren fehlgeschlagen:"
}
