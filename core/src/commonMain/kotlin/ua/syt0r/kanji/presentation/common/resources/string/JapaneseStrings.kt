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
import kotlin.time.Duration

object JapaneseStrings : Strings {

    override val appName: String = "Eiji"

    override val hiragana: String = "ひらがな"
    override val katakana: String = "カタカナ"

    override val kunyomi: String = "訓読み"
    override val onyomi: String = "音読み"

    override val loading: String = "読み込み中"

    override val letterPracticeTypeWriting: String = "書く事"
    override val letterPracticeTypeReading: String = "読む事"
    override val vocabPracticeTypeFlashcard: String = "フラッシュカード"
    override val vocabPracticeTypeReadingPicker: String = "読み取りピッカー"
    override val vocabPracticeTypeWriting: String = "書く事"

    override val reviewStateDone: String = "完了"
    override val reviewStateDue: String = "復習"
    override val reviewStateNew: String = "未習"

    override val home: HomeStrings = JapaneseHomeStrings
    override val commonDashboard = JapaneseCommonDashboardStrings
    override val dailyLimit = JapaneseDailyLimitStrings
    override val tutorialDialog: TutorialDialogStrings = JapaneseTutorialDialogStrings
    override val stats: StatsStrings = JapaneseStatsStrings
    override val search: SearchStrings = JapaneseSearchStrings
    override val alternativeDialog: AlternativeDialogStrings = JapaneseAlternativeDialogStrings

    override val settings: SettingsStrings = JapaneseSettingsStrings
    override val reminderDialog: ReminderDialogStrings = JapaneseReminderDialogStrings
    override val about: AboutStrings = JapaneseAboutStrings
    override val backup: BackupStrings = JapaneseBackupStrings
    override val desktopMigration: DesktopMigrationStrings = JapaneseDesktopMigrationStrings
    override val feedback: FeedbackStrings = JapaneseFeedbackStrings
    override val sponsor: SponsorStrings = JapaneseSponsorStrings
    override val account: AccountScreenStrings = JapaneseAccountScreenStrings
    override val sync: SyncScreenStrings = JapaneseSyncScreenStrings
    override val syncDialog: SyncDialogStrings = JapaneseSyncDialogStrings
    override val syncSnackbar: SyncSnackbarStrings = JapaneseSyncSnackbarStrings

    override val deckPicker: DeckPickerStrings = JapaneseDeckPickerStrings
    override val deckEdit: DeckEditStrings = JapaneseDeckEditStrings
    override val deckDetails: DeckDetailsStrings = JapaneseDeckDetailsStrings
    override val commonPractice: CommonPracticeStrings = JapaneseCommonPracticeStrings
    override val letterPractice: LetterPracticeStrings = JapaneseLetterPracticeStrings
    override val vocabPractice: VocabPracticeStrings = JapaneseVocabPracticeStrings
    override val info: InfoScreenStrings = JapaneseInfoScreenStrings

    override val urlPickerMessage: String = "開く"
    override val urlPickerErrorMessage: String = "ブラウザーが見つかりません"

    override val reminderNotification: ReminderNotificationStrings =
        JapaneseReminderNotificationStrings

}

object JapaneseHomeStrings : HomeStrings {
    override val screenTitle: String = JapaneseStrings.appName
    override val generalDashboardTabLabel: String = "ホーム"
    override val lettersDashboardTabLabel: String = "文字"
    override val vocabDashboardTabLabel: String = "単語"
    override val statsTabLabel: String = "統計"
    override val searchTabLabel: String = "検索"
    override val settingsTabLabel: String = "設定"
}

object JapaneseCommonDashboardStrings : CommonDashboardStrings {
    override val emptyScreenMessage: (inlineIconId: String) -> AnnotatedString = {
        buildAnnotatedString {
            append("アプリを使うにはデッキが必要です。")
            appendInlineContent(it)
            append("　ボタンを押して、デッキを作成してください。")
        }
    }

    override val mergeButton: String = "統合"
    override val mergeCancelButton: String = "キャンセル"
    override val mergeAcceptButton: String = "統合"
    override val mergeTitle: String = "複数のデッキを1つに統合"
    override val mergeTitleHint: String = "タイトルを入力"
    override val mergeSelectedCount: (Int) -> String = { "$it 個選択中" }
    override val mergeClearSelectionButton: String = "クリア"

    override val mergeDialogTitle: String = "統合の確認"
    override val mergeDialogMessage: (String, List<String>) -> String = { newTitle, mergedTitles ->
        "以下の${mergedTitles.size}個のデッキが新しいデッキ「$newTitle」に統合されます: ${mergedTitles.joinToString()}"
    }
    override val mergeDialogCancelButton: String = "キャンセル"
    override val mergeDialogAcceptButton: String = "統合"

    override val sortButton: String = "並べ替え"
    override val sortCancelButton: String = "キャンセル"
    override val sortAcceptButton: String = "適用"
    override val sortTitle: String = "デッキの順序を変更"
    override val sortByTimeTitle: String = "最終練習時間で並べ替える"

    override val itemTimeMessage: (Duration?) -> String = {
        "最終練習日: " + when {
            it == null -> "なし"
            it.inWholeDays > 0 -> "${it.inWholeDays}日前"
            else -> "1日以内"
        }
    }

    override val itemTotal: String = "合計"
    override val itemDone: String = "完了"
    override val itemReview: String = "復習"
    override val itemNew: String = "未習"
    override val dailyPracticeTitle: String = "クイック練習"
    override val dailyPracticeNew: (Int) -> String = { "新しく学習 ($it)" }
    override val dailyPracticeDue: (Int) -> String = { "復習 ($it)" }
    override val itemGraphProgressTitle: String = "完了率"

    override val selectedPracticeTypeTemplate: (practiceType: String) -> String =
        { "練習タイプ: $it" }

}

object JapaneseDailyLimitStrings : DailyLimitStrings {
    override val enableSwitchTitle: String = "有効"
    override val enableSwitchDescription: String =
        "アプリによって促される毎日の練習の数を制限するには有効にします"
    override val lettersSectionTitle: String = "文字"
    override val vocabSectionTitle: String = "単語"
    override val combinedLimitSwitchTitle: String = "共通の上限"
    override val combinedLimitSwitchDescription: String = "すべての練習タイプで共通の上限を設定"
    override val newLabel: String = "新しい"
    override val dueLabel: String = "期限"
    override val noteMessage: String = "注意: 書く練習と読み練習は、制限に別々に加増されます"
    override val button: String = "保存"
    override val changesSavedMessage: String = "完了"
}


object JapaneseTutorialDialogStrings : TutorialDialogStrings {
    override val title: String = "チュートリアル"

    override val page1: String = """
        • このアプリは、復習のタイミングを最適化するSRS（間隔反復システム）を使っています
        • 復習を行うと、SRSがあなたの記憶力に応じて次の復習を予定します
        • 簡単に思い出せたら、復習の間隔は長くなり、難しかったら短くなります
    """.trimIndent()

    override val page2Top: String = """
        • あなたの記憶力を評価するために、復習後にいくつかの評価オプションが表示されます
    """.trimIndent()

    override val page2Bottom: String = """
        • 自分の記憶力に最も合ったオプションを選んでください
        • 自己評価することで、アプリがあなたに合ったペースで学習を調整できます
    """.trimIndent()

    override val page3Top: String = """
        • 毎日、復習した項目のステータスが更新されます
        • アプリは、新しい項目と復習の期限が過ぎた項目を復習させてくれます
    """.trimIndent()

    override val page3Bottom: String = """
        • 負担を抑えるために、1日の制限を設定できます
    """.trimIndent()

    override val page4Top: String = """
        • アプリを使い始めるには、デッキを作成してください
        • デッキは、マスターしたい項目を整理するために使用します。アプリには文字デッキと単語デッキがあります
    """.trimIndent()

    override val page4Bottom: String = """
        • 自分でデッキを作成するか、いくつかの事前に作られたデッキを選ぶことができます
    """.trimIndent()

    override val page5: String = """
        • デッキが作成されたら、復習を始められます
        • いくつかの練習モードがあるので、全部試してみてください
        • 一貫性が大切です。毎日少しずつ練習することが進歩の鍵です。無理しないように、1日の制限を下げることも検討してください
        • 日本語マスターへの道、がんばってください！\(^_^)/ 
    """.trimIndent()
}


private fun formatDuration(duration: Duration): String = when {
    duration.inWholeHours > 0 -> "${duration.inWholeHours}時 ${duration.inWholeMinutes % 60}分"
    duration.inWholeMinutes > 0 -> "${duration.inWholeMinutes}分 ${duration.inWholeSeconds % 60}秒"
    else -> "${duration.inWholeSeconds}秒"
}

object JapaneseStatsStrings : StatsStrings {
    override val todayTitle: String = "今日"
    override val monthTitle: String = "今月"
    override val monthLabel: (day: LocalDate) -> String =
        { "${it.year}年${it.monthNumber}月" }
    override val yearTitle: String = "今年"
    override val yearDaysPracticedLabel = { practicedDays: Int, daysInYear: Int ->
        "練習日数: $practicedDays/$daysInYear"
    }
    override val totalTitle: String = "合計"
    override val timeSpentTitle: String = "練習時間"
    override val reviewsCountTitle: String = "練習回数"
    override val formattedDuration: (Duration) -> String = { formatDuration(it) }
    override val uniqueLettersReviewed: String = "練習した異なる文字の数"
    override val uniqueWordsReviewed: String = "練習した異なる単語の数"
}


object JapaneseSearchStrings : SearchStrings {
    override val inputHint: String = "漢字・かな・ローマ字・意味で検索"
    override val exactMatchTitle: String = "完全一致"
    override val charactersTitle: (count: Int) -> String = { "文字 ($it)" }
    override val wordsTitle: (count: Int) -> String = { "単語 ($it)" }
    override val recentSearchesTitle: String = "最近の検索"
    override val clearHistory: String = "クリア"
    override val emptyInputMessage: String = "漢字・かな・ローマ字・英語の意味で検索できます"
    override val noResultsTitle: String = "見つかりませんでした"
    override val noResultsSubtitle: (query: String) -> String = { "「$it」に一致する結果はありません" }
    override val clearInputContentDescription: String = "検索をクリア"
    override val removeHistoryItemContentDescription: String = "削除"
    override val radicalsSheetTitle: String = "部首で検索"
    override val radicalsFoundCharacters: String = "見つかった文字"
    override val radicalsEmptyFoundCharacters: String = "何も見つかりませんでした"
    override val radicalSheetRadicalsSectionTitle: String = "部首"
}

object JapaneseAlternativeDialogStrings : AlternativeDialogStrings {
    override val title: String = "別の単語"
    override val readingsTitle: String = "読み方"
    override val meaningsTitle: String = "意味"
    override val reportButton: String = "報告"
    override val closeButton: String = "閉じる"
}

object JapaneseSettingsStrings : SettingsStrings {
    override val analyticsTitle: String = "分析レポート"
    override val analyticsMessage: String = "アプリを向上させるために匿名データの送信を許可する"
    override val themeTitle: String = "テーマ"
    override val themeSystem: String = "システムに従う"
    override val themeLight: String = "ライト"
    override val themeDark: String = "ダーク"
    override val themeAmoled: String = "OLED（純黒）"
    override val accentColorTitle: String = "アクセントカラー"
    override val accentColorSystem: String = "システム"
    override val accentColorPresets: String = "プリセット"
    override val accentColorCustom: String = "カスタム"
    override val accentColorCoral: String = "コーラル"
    override val accentColorCrimson: String = "クリムゾン"
    override val accentColorBlue: String = "ブルー"
    override val accentColorIndigo: String = "インディゴ"
    override val accentColorTeal: String = "ティール"
    override val accentColorGreen: String = "グリーン"
    override val accentColorAmber: String = "アンバー"
    override val accentColorPurple: String = "パープル"
    override val accentColorHue: String = "色相"
    override val accentColorSaturation: String = "彩度"
    override val accentColorLightness: String = "明度"
    override val accentColorHexLabel: String = "Hex"
    override val accentColorReset: String = "リセット"
    override val languageTitle: String = "言語"
    override val languageEnglish: String = "English"
    override val languageJapanese: String = "日本語"
    override val languageRussian: String = "Русский"
    override val languageGerman: String = "Deutsch"
    override val navBarStyleTitle: String = "ナビゲーションバーのスタイル"
    override val navBarStyleDescription: String = "下部バーのレイアウト、ラベル、触覚フィードバック"
    override val navBarStylePreviewLabel: String = "ライブプレビュー"
    override val navBarStyleFloatingIsland: String = "フローティングアイランド"
    override val navBarStyleFloatingIslandDesc: String = "スライドするピル付きの丸いフローティングバー"
    override val navBarStyleClassicDocked: String = "クラシックドック (M3)"
    override val navBarStyleClassicDockedDesc: String = "ラベル付きの標準Material 3バー"
    override val navBarStyleDockedActivePill: String = "ドック・アクティブピル"
    override val navBarStyleDockedActivePillDesc: String = "アイコン表示、選択タブのみピル内にラベル表示"
    override val navBarStyleCompactFloatingPill: String = "コンパクトピル"
    override val navBarStyleCompactFloatingPillDesc: String = "中央揃えのスリムなアイコンバー"
    override val navBarStyleDockedTopIndicator: String = "トップインジケーター"
    override val navBarStyleDockedTopIndicatorDesc: String = "上部の細いラインと塗りつぶしアイコン"
    override val navBarStyleFloatingGlass: String = "フローティンググラス"
    override val navBarStyleFloatingGlassDesc: String = "全幅の半透明フローティングバー"
    override val navBarShowLabelsTitle: String = "ラベル表示"
    override val navBarShowLabelsAlways: String = "常に表示"
    override val navBarShowLabelsActiveOnly: String = "選択中のみ"
    override val navBarShowLabelsNever: String = "非表示"
    override val navBarHapticTitle: String = "タブ切替時の触覚フィードバック"
    override val navBarHapticDescription: String = "タブを切り替えるときに軽く振動する"
    override val hapticFeedbackTitle: String = "触覚フィードバック"
    override val hapticFeedbackDescription: String = "ボタンや項目のタップ時に軽く振動する"
    override val reminderTitle: String = "リマインダー通知"
    override val reminderEnabled: String = "有効"
    override val reminderDisabled: String = "無効"
    override val defaultTab: String = "デフォルトのタブ"
    override val feedbackTitle: String = "フィードバック"
    override val account: String = "アカウント"
    override val sync: String = "Googleドライブ同期"
    override val backupTitle: String = "バックアップと復元"
    override val aboutTitle: String = "このアプリについて"
    override val pickerDialogCancel: String = "キャンセル"
    override val pickerDialogApply: String = "適用"
    override val sectionAppearance: String = "外観"
    override val sectionLearning: String = "学習"
    override val sectionDataAndSync: String = "データと同期"
    override val sectionApp: String = "アプリ"
    override val themeDescription: String = "ライト、ダーク、またはOLED（純黒）テーマを選択"
    override val accentColorDescription: String = "ボタンや強調表示のアクセントカラーを設定"
    override val languageDescription: String = "表示言語（辞書の内容は英語のまま）"
    override val defaultTabDescription: String = "アプリ起動時に最初に開くタブ"
    override val dailyResetTimeDescription: String = "毎日の学習上限がリセットされる時刻"
    override val reminderDescription: String = "学習を続けるための毎日の通知"
    override val backupDescription: String = "デッキと学習履歴をローカルに保存・復元"
    override val accountDescription: String = "サインイン状態の管理"
    override val syncDescription: String = "端末間で学習進捗を同期"
    override val syncPlayServicesUnavailableDescription: String =
        "Google Play開発者サービスが必要です（この端末では利用不可）"
    override val feedbackDescription: String = "不具合の報告や改善の提案"
    override val aboutDescription: String = "バージョン、ライセンス、クレジット情報"
}

object JapaneseReminderDialogStrings : ReminderDialogStrings {
    override val title: String = "リマインダー通知"
    override val noPermissionLabel: String = "通知の権限がありません"
    override val noPermissionButton: String = "許可"
    override val enabledLabel: String = "通知"
    override val timeLabel: String = "時間"
    override val cancelButton: String = "キャンセル"
    override val applyButton: String = "適用"
}

object JapaneseAboutStrings : AboutStrings {
    override val title: String = "このアプリについて"
    override val version: (versionName: String) -> String = { "バージョン: $it" }
    override val forkNotice: String = "Eijiはsyt0rによるKanji Dojoの非公式フォークです。"
    override val licenseSummary: String = "GNU GPL-3.0ライセンス"
    override val forkChangesTitle: String = "このフォークでの主な変更点"
    override val forkChangesItems: List<String> = listOf(
        "SQLランキングによる検索の刷新（漢字・かな・ローマ字・英語）",
        "UIとアニメーションの刷新、OLEDテーマ、システム/カスタムアクセントカラー、Fluentアイコン",
        "英語・ロシア語・ドイツ語・日本語のUI言語対応",
        "専用アプリフォルダ（drive.appdata）によるGoogleドライブ同期と安全バックアップ",
        "書き取り練習での長押しヒント表示と統計画面の刷新"
    )
    override val githubTitle: String = "EijiのGitHubページ"
    override val githubDescription: String = "ソースコード、リリース、バグ報告"
    override val originalGithubTitle: String = "オリジナル Kanji Dojo (syt0r)"
    override val originalGithubDescription: String = "このフォークの元となったリポジトリ"
    override val licenseRowTitle: String = "ライセンス: GNU GPL-3.0"
    override val licenseRowDescription: String = "フリー・オープンソースソフトウェアライセンス"
    override val versionChangesTitle: String = "変更履歴"
    override val versionChangesDescription: String = "アプリの変更履歴"
    override val versionChangesButton: String = "閉じる"
    override val creditsTitle: String = "クレジット"
    override val creditsDescription: String = "Inter、Noto Sans JP、辞書およびオープンソースライブラリ"
    override val licenseTitle: String = "ライセンス"
    override val licenseNotFound: String = "ライセンステキストが見つかりません"
    override val licenseCloseButton: String = "閉じる"
}

object JapaneseBackupStrings : BackupStrings {
    override val title: String = "バックアップ"
    override val backupButton: String = "バックアップ作成"
    override val restoreButton: String = "バックアップからリストア"
    override val unknownError: String = "不明なエラー"
    override val restoreVersionMessage: (Long, Long) -> String = { backupVersion, currentVersion ->
        "データベースバージョン：$backupVersion（現在のバージョン：$currentVersion）"
    }
    override val restoreTimeMessage: (LocalDateTime) -> String = {
        "作成時間：${it.format(CommonDateTimeFormat)}"
    }
    override val restoreNote: String =
        "注意！すべての現在の進捗は、選択したバックアップからの進捗で置き換えられます"
    override val restoreApplyButton: String = "リストア"
    override val completeMessage: String = "完了"
    override val dataDirectoryLabel: String = "データフォルダ"
}

object JapaneseFeedbackStrings : FeedbackStrings by EnglishFeedbackStrings {
    override val title: String = "フィードバック"
    override val topicTitle: String = "トピック"
    override val topicGeneral: String = "全般"
    override val githubIssuesDescription: String =
        "Eijiの不具合報告、辞書の修正依頼、機能リクエストはGitHub Issuesで受け付けています。"
    override val githubIssuesButton: String = "GitHub Issuesを開く"
}

object JapaneseSponsorStrings : SponsorStrings {
    override val message: String = """
        Kanji Dojoの開発は2021年に個人によって始まり、日本語を学びたいすべての人に向けて無料で提供され続けています。

        アプリが役に立ったと感じられたら、ぜひプロジェクトへのご支援をご検討ください。
    """.trimIndent()
    override val forkNotice: String =
        "支援はオリジナルのKanji Dojo作者syt0rに届きます。このフォークのメンテナーは寄付を求めていません。"
}

object JapaneseDeckPickerStrings : DeckPickerStrings {

    override val title: String = "選択"

    override val customDeckButton: String = "空のデッキを作る"
    override val kanaTitle: String = "かな"

    override val kanaDescription = { urlColor: Color ->
        buildAnnotatedString {
            append("かなは、いちばんやさしい日本語の文字です。かなはふたつに分けることができます。\n")
            append("・平仮名（ひらがな）─ 日本語のことばや音をつたえるときにつかいます。\n")
            append("・片仮名（かたかな）─ 外国のことばなどを書くときにつかいます。")
            withClickableUrl(
                url = "https://ja.wikibooks.org/wiki/%E3%81%B2%E3%82%89%E3%81%8C%E3%81%AA%E3%83%BB%E3%82%AB%E3%82%BF%E3%82%AB%E3%83%8A",
                color = urlColor
            ) {
                append("もっと知る")
            }
        }
    }
    override val hiragana: String = JapaneseStrings.hiragana
    override val katakana: String = JapaneseStrings.katakana

    override val jltpTitle: String = "日本語能力試験"
    override val jlptDescription: StringResolveScope<AnnotatedString> = {
        buildAnnotatedString {
            append("日本語能力試験 (JLPT) は、日本語を母語としない人のための日本語の試験です。N5からN1までの難しさがあります。")
            withClickableUrl(
                url = "https://ja.wikipedia.org/wiki/%E6%97%A5%E6%9C%AC%E8%AA%9E%E8%83%BD%E5%8A%9B%E8%A9%A6%E9%A8%93",
                color = MaterialTheme.extraColorScheme.link
            ) {
                append("詳細情報")
            }
        }
    }
    override val jlptItem: (level: Int) -> String = { "JLPT N$it" }

    override val gradeTitle: String = "常用漢字"
    override val gradeDescription = { urlColor: Color ->
        buildAnnotatedString {
            withClickableUrl(
                url = "https://ja.wikipedia.org/wiki/%E5%B8%B8%E7%94%A8%E6%BC%A2%E5%AD%97",
                color = urlColor
            ) {
                append("常用漢字")
            }
            append("は、2,136字から成る、よく使われる漢字の表です。内容は以下の通りです。\n")
            append("・最初の1,026字は小学校1年から6年までに学習（")
            withClickableUrl(
                url = "https://ja.wikipedia.org/wiki/%E6%95%99%E8%82%B2%E6%BC%A2%E5%AD%97",
                color = urlColor
            ) {
                append("教育漢字")
            }
            append("）。\n")
            append("・以降の1,110字は中学校以降に学習。")
        }
    }
    override val gradeItemNumbered: (Int) -> String = { "小学校${it}年" }
    override val gradeItemSecondary: String = "中学校以降"
    override val gradeItemNames: String = "人名用漢字(一)"
    override val gradeItemNamesVariants: String = "人名用漢字(二)（常用漢字の異体字）"

    override val wanikaniTitle: String = EnglishDeckPickerStrings.wanikaniTitle
    override val wanikaniDescription = { urlColor: Color ->
        buildAnnotatedString {
            append("Tofuguが運営するWaniKaniに準拠したレベル別の漢字の一覧です。")
            withClickableUrl("https://www.wanikani.com/kanji?difficulty=pleasant", urlColor) {
                append("詳細情報")
            }
        }
    }
    override val wanikaniItem: (Int) -> String = { "WaniKani レベル$it" }

    override val vocabOtherTitle: String = "その他"
    override val vocabOtherDescription: AnnotatedString =
        AnnotatedString("よく使うテーマの小さな単語デッキの集まり。言葉を学び始めるのに役立ちます。")

    override val vocabDeckItemWordsCountLabel: (words: Int) -> String = { "${it}語" }
    override val vocabDeckTitleTime: String = "時間"
    override val vocabDeckTitleWeek: String = "曜日"
    override val vocabDeckTitleCommonVerbs: String = "よく使う動詞"
    override val vocabDeckTitleColors: String = "色"
    override val vocabDeckTitleRegularFood: String = "普段の食べ物"
    override val vocabDeckTitleJapaneseFood: String = "日本の食べ物"
    override val vocabDeckTitleGrammarTerms: String = "文法用語"
    override val vocabDeckTitleAnimals: String = "動物"
    override val vocabDeckTitleBody: String = "体"
    override val vocabDeckTitleCommonPlaces: String = "よく行く場所"
    override val vocabDeckTitleCities: String = "都市"
    override val vocabDeckTitleTransport: String = "交通"

}

object JapaneseDeckEditStrings : DeckEditStrings {
    override val createTitle: String = "デッキの作成"
    override val ediTitle: String = "デッキの編集"
    override val searchHint: String = "文字を入力"
    override val editingModeSearchTitle: String = "検索"
    override val editingModeDetailsTitle: String = "詳細"
    override val editingModeRemovalTitle: String = "削除"
    override val vocabDetailsEmptyMessage: (inlineIconId: String) -> AnnotatedString = {
        buildAnnotatedString {
            append("カードなし。新しいカードを追加するには、このデッキを保存して、")
            appendInlineContent(it)
            append(" アイコンを検索画面や書き取り練習中、アプリ内の他の場所などで使用してください。")
        }
    }
    override val completeMessage: String = "完了"
    override val saveTitle: String = "変更の保存"
    override val saveInputHint: String = "名前"
    override val saveButtonDefault: String = "保存"
    override val saveButtonCompleted: String = "完了"
    override val deleteTitle: String = "削除の確認"
    override val deleteMessage: (practiceTitle: String) -> String = {
        "デッキ「$it」を削除してもよろしいですか？"
    }
    override val deleteButtonDefault: String = "削除"
    override val deleteButtonCompleted: String = "完了"
    override val unknownTitle: String = "不明な文字"
    override val unknownMessage: (characters: List<String>) -> String = {
        "${it.joinToString()} のデータが見つかりませんでした"
    }
    override val unknownButton: String = "OK"

    override val leaveConfirmationTitle: String = "編集をやめますか？"
    override val leaveConfirmationMessage: String = "現在の変化は失われます"
    override val leaveConfirmationCancel: String = "キャンセル"
    override val leaveConfirmationAccept: String = "やめる"

}

object JapaneseDeckDetailsStrings : DeckDetailsStrings {
    override val emptyListMessage: String = "何もありません"
    override val detailsGroupTitle: (index: Int) -> String = { "グループ $it" }
    override val firstTimeReviewMessage: (LocalDateTime?) -> String = {
        "初めて練習した時間: " + when (it) {
            null -> "なし"
            else -> groupDetailsDateTimeFormatter(it)
        }
    }
    override val lastTimeReviewMessage: (LocalDateTime?) -> String = {
        "最後に練習した時間: " + when (it) {
            null -> "なし"
            else -> groupDetailsDateTimeFormatter(it)
        }
    }
    override val groupDetailsButton: String = "練習を開始"
    override val expectedReviewDate: (LocalDate?) -> String = {
        "予定の復習日: ${it ?: "-"}"
    }
    override val lastReviewDate: (LocalDateTime?) -> String = {
        "最後の復習日: ${it?.date ?: "-"}"
    }
    override val repetitions: (Int) -> String = { "連続正解回数: $it" }
    override val lapses: (Int) -> String = { "忘却回数: $it" }

    override val dialogCommon: LetterDeckDetailDialogCommonStrings =
        JapaneseLetterDeckDetailDialogCommonStrings
    override val filterDialog: FilterDialogStrings = JapaneseFilterDialogStrings
    override val sortDialog: SortDialogStrings = JapaneseSortDialogStrings
    override val layoutDialog: PracticePreviewLayoutDialogStrings =
        JapanesePracticePreviewLayoutDialogStrings

    override val multiselectTitle: (selectedCount: Int) -> String = { "$it 個選択中" }
    override val multiselectDataNotLoaded: String = "しばらくお待ちください…"
    override val multiselectNoSelected: String = "少なくとも1つ選んでください"

    override val filterAllLabel: String = "すべて"
    override val filterNoneLabel: String = "何も"
    override val kanaGroupsModeActivatedLabel: String = "仮名グループモード"

    override val shareLetterDeckClipboardMessage: String =
        "デッキからの文字がクリップボードにコピーされました"
}

object JapaneseLetterDeckDetailDialogCommonStrings : LetterDeckDetailDialogCommonStrings {
    override val buttonCancel: String = "キャンセル"
    override val buttonApply: String = "適用"
}

object JapaneseFilterDialogStrings : FilterDialogStrings {
    override val title: String = "表示する文字"
}

object JapaneseSortDialogStrings : SortDialogStrings {
    override val title: String = "順序"
    override val sortOptionAddOrder: String = "追加順"
    override val sortOptionAddOrderHint: String = "↑ 新しい文字が最後\n↓ 新しい文字が最初"
    override val sortOptionFrequency: String = "頻出順"
    override val sortOptionFrequencyHint: String =
        "新聞で使われる頻度\n↑ 頻度が高い文字が最初\n↓ 頻度が高い文字が最後"
    override val sortOptionName: String = "符号順"
    override val sortOptionNameHint: String = "↑ 小さい文字が最初\n↓ 小さい文字が最後"
    override val sortOptionReviewTime: String = "予想復習時間"
    override val sortOptionReviewTimeHint: String =
        "↑ 一度も復習していないカードが最初\n↓ 予定が最も遠いカードが最初"
}

object JapanesePracticePreviewLayoutDialogStrings : PracticePreviewLayoutDialogStrings {
    override val title: String = "レイアウト"
    override val singleCharacterOptionLabel: String = "リスト"
    override val groupsOptionLabel: String = "グループ"
    override val kanaGroupsTitle: String = "仮名グループ"
    override val kanaGroupsSubtitle: String =
        "すべての仮名が含まれている場合、五十音に従ってグループのサイズを設定します"
}

object JapaneseCommonPracticeStrings : CommonPracticeStrings {

    override val configurationTitle: String = "練習の設定"
    override val configurationSelectedItemsLabel: String = "練習の数:"
    override val configurationCharactersPreview: String = "文字のプレビュー"
    override val shuffleConfigurationTitle: String = "順序のシャッフル"
    override val shuffleConfigurationMessage: String = "復習順をランダムにする"
    override val configurationCompleteButton: String = "開始"

    override val additionalKanaReadingsNote: (List<String>) -> String = {
        "注：${it.joinToString { "「$it」" }}と書くこともあります"
    }

    override val formattedSrsInterval: (Duration) -> String = {
        val duration = formattedSrsDuration(
            duration = it,
            dayLabel = "日",
            hourLabel = "時",
            minuteLabel = "分",
            secondLabel = "秒",
            separator = ""
        )
        "${duration}後"
    }
    override val flashcardRevealButton: String = "答えを見る"
    override val againButton: String = "もう一度"
    override val hardButton: String = "難しい"
    override val goodButton: String = "正解"
    override val easyButton: String = "簡単"

    override val summaryTimeSpentValue: (Duration) -> String = { formatDuration(it) }

    override val earlyFinishDialogTitle: String = "練習を終了しますか？"
    override val earlyFinishDialogMessage: String =
        "まとめに移動します。現在の進捗はすでに保存されています"
    override val earlyFinishDialogCancelButton: String = "キャンセル"
    override val earlyFinishDialogAcceptButton: String = "終了"

}

object JapaneseLetterPracticeStrings : LetterPracticeStrings {
    override val configurationTitle: (practiceType: String) -> String = { "文字練習・$it" }
    override val hintStrokesTitle: String = "字画のヒント表示"
    override val hintStrokesMessage: String = "ヒントを表示する条件を設定する"
    override val hintStrokeNewOnlyMode: String = "新規のみ"
    override val hintStrokeAllMode: String = "常時"
    override val hintStrokeNoneMode: String = "しない"
    override val inputModeTitle: String = "入力モード"
    override val inputModeMessage: String = "字画ごとに検証するか、文字全体を検証するかを選択する"
    override val inputModeStroke: String = "字画"
    override val inputModeCharacter: String = "文字"
    override val kanaRomajiTitle: String = "ローマ字を表示"
    override val kanaRomajiMessage: String =
        "かなを練習するときは、かなの代わりにローマ字単語を表示する"
    override val noTranslationLayoutTitle: String = "翻訳の非表示"
    override val noTranslationLayoutMessage: String = "書く練習で字義の翻訳を隠す"
    override val leftHandedModeTitle: String = "左手モード"
    override val leftHandedModeMessage: String = "書く練習で横画面の場合、書く場所を左に移す"

    override val headerWordsMessage: (count: Int) -> String = { "単語 ($it)" }
    override val studyFinishedButton: String = "復習"
    override val altStrokeEvaluatorTitle: String = "代替字画認識"
    override val altStrokeEvaluatorMessage: String =
        "オリジナルの字画認識の代わりに代替のアルゴリズムを使う"

    override val allowPeekingTitle: String = "漢字のチラ見を許可"
    override val allowPeekingMessage: String =
        "ボタンを押している間、漢字全体を表示します。見ると間違いとして記録されます。"
    override val peekButton: String = "長押しで漢字を見る"
    override val peekedMistakeNote: String = "チラ見したため間違いとして記録されます"
    override val noKanjiTranslationsLabel: String = "[翻訳なし]"

    override val variantsTitle: String = "異体字"
    override val variantsHint: String = "クリックして表示"
    override val unicodeTitle: (String) -> String = EnglishLetterPracticeStrings.unicodeTitle
    override val strokeCountTitle: (count: Int) -> String = { "${it}画" }
}

object JapaneseVocabPracticeStrings : VocabPracticeStrings {
    override val configurationTitle: (String) -> String = { "単語練習・$it" }
    override val readingMeaningConfigurationTitle: String = "常に意味の表示"
    override val readingMeaningConfigurationMessage: String =
        "回答が選択されていない場合の意味の表示を選択してください"
    override val translationInFrontConfigurationTitle: String = "表に翻訳を置く"
    override val translationInFrontConfigurationMessage: String =
        "フラッシュカードが隠れているときに単語の代わりに翻訳を表示する"
    override val writingKanaReadingConfigurationTitle: String = "かなの読み方の表示"
    override val writingKanaReadingConfigurationMessage: String =
        "答えを入力する前でもかなの読み方を表示します"
    override val detailsButton: String = "詳細"
}

object JapaneseInfoScreenStrings : InfoScreenStrings {
    override val strokesMessage: (count: Int) -> AnnotatedString = {
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${it}画") }
        }
    }
    override val clipboardCopyMessage: String = "コピーしました"
    override val radicalsSectionTitle: (count: Int) -> String = { "部首 ($it)" }
    override val noRadicalsMessage: String = "部首なし"
    override val wordsSectionTitle: (count: Int) -> String = { "単語 ($it)" }
    override val romajiMessage: (romaji: List<String>) -> String = {
        "ローマ字: ${it.joinToString { "「$it」" }}"
    }
    override val gradeMessage: (grade: Int) -> String = {
        when {
            it <= 6 -> "常用漢字，小学校${it}年で学習"
            it == 8 -> "常用漢字，中学校以降で学習"
            it >= 9 -> "人名用漢字"
            else -> throw IllegalStateException("Unknown grade $it")
        }
    }
    override val jlptMessage: (level: Int) -> String = { "JLPT レベル$it" }
    override val frequencyMessage: (frequency: Int) -> String = {
        "新聞頻出漢字の2500中${it}番目"
    }
    override val radicalsHeader: String = "部首"
    override val vocabHeader: String = "単語"
    override val sentencesHeader: String = "例文"
    override val addToDeckButton: String = "デッキに追加"
    override val lettersHeader: String = "文字"
    override val senseHeader: String = "意味"

}

object JapaneseReminderNotificationStrings : ReminderNotificationStrings {
    override val channelName: String = "リマインダー通知"
    override val title: String = "勉強の時間です！"
    override val noDetailsMessage: String = "日本語の学習を続ける"
    override val newOnlyMessage: (Int) -> String = {
        "今日は未習うカードが${it}枚あります"
    }
    override val dueOnlyMessage: (Int) -> String = {
        "今日は復習するカードが${it}枚あります"
    }
    override val message: (Int, Int) -> String = { new, due ->
        "今日は未習うカードが${new}枚、復習するカードが${due}枚あります"
    }
}

object JapaneseAccountScreenStrings : AccountScreenStrings {
    override val title = "アカウント"
    override val loggedOutMessage = "ログインしていません"
    override val signInButton = "ログイン"
    override val signOutButton = "ログアウト"
    override val refreshButton = "更新"
    override val emailTitle = "メールアドレス"
    override val subscriptionTitle = "サブスクリプション"
    override val subscriptionStatusActive = "アクティブ"
    override val subscriptionStatusExpired = "期限切れ"
    override val subscriptionStatusInactive = "非アクティブ"
    override val subscriptionValidUntilTemplate = "有効期限: %s"
    override val issueNoConnectionTitle = "接続なし"
    override val issueNoConnectionMessage = "キャッシュされたデータを表示中"
    override val issueSessionExpiredTitle = "セッションの有効期限が切れました"
    override val issueSessionExpiredMessage = "再ログインするにはクリックしてください"
    override val issueSubscriptionOutdatedTitle = "サブスクリプションの状態が古いです"
    override val issueSubscriptionOutdatedMessage = "更新するにはクリックしてください"
    override val issueOtherTitle = "エラー"
    override val issueOtherMessageFallback = "不明なエラー"
}

object JapaneseSyncScreenStrings : SyncScreenStrings {
    override val title = "Googleドライブ同期"
    override val guideTitle = "Googleドライブで学習進捗を同期"
    override val googleDriveSubtitle = "アプリ専用データフォルダ (drive.appdata)"
    override val guideMessage =
        "Googleにログインすると、ご自身のGoogleドライブのアプリ専用フォルダを使ってデッキ、SRSの進捗、設定を端末間でバックアップ・同期できます。"
    override val offlineNote =
        "任意：ログインなしでもEijiは完全にオフラインで利用できます。Eijiの専用フォルダ以外に一切アクセスしません。"
    override val signInButton = "Googleでログイン"
    override val signingInMessage = "Googleのログインを待機中..."
    override val cancelSignInButton = "キャンセル"
    override val signOutButton = "ログアウト"
    override val connectedAccountTitle = "Googleドライブ接続済み"
    override val connectedAccountFallback = "アプリ専用データフォルダ"
    override val notConfiguredTitle = "Google同期が未設定です"
    override val notConfiguredMessage =
        "ビルド時にデスクトップ用のGoogle OAuth認証情報が設定されていません。"
    override val playServicesMissingTitle = "Google Play開発者サービスが利用できません"
    override val playServicesMissingMessage =
        "AndroidでのGoogleドライブ同期にはGoogle Play開発者サービスが必要です。この端末では利用できないため、ローカルのバックアップと復元をご利用ください。"
    override val safetyBackupNote =
        "クラウドのデータを適用する前に、ローカルの安全バックアップが自動で保存されます。"
    override val syncButton = "今すぐ同期"
    override val statusTitle = "ステータス"
    override val statusMessageIdle = "自動同期は無効です。「今すぐ同期」から手動で実行してください。"
    override val statusMessageLoading = "Googleドライブの更新を確認中..."
    override val statusMessageDataDiffer = "ローカルデータとクラウドデータが異なります"
    override val statusMessageLocalNewer = "アップロード可能なローカル変更があります"
    override val statusMessageUpToDate = "Googleドライブと同期済み"
    override val statusMessageError = "同期エラー"
    override val statusMessageUploading = "Googleドライブにアップロード中..."
    override val statusMessageDownloading = "Googleドライブからダウンロード中..."
    override val statusMessageCanceled =
        "キャンセルされました。「今すぐ同期」をタップして再試行してください。"
    override val localDataTitle = "ローカルデータ"
    override val localDataIdTemplate = "ID: %s"
    override val localDataTimestampTemplate = "更新日時: %s"

    override val errorNoConnectionTitle = "接続なし"
    override val errorNoConnectionMessage =
        "Googleドライブに接続できませんでした。ローカルのデータはオフラインで安全に保持されます。"
    override val errorSessionExpiredTitle = "認証の有効期限切れ"
    override val errorSessionExpiredMessage = "同期を再開するにはGoogleで再ログインしてください。"
    override val errorOtherTitle = "同期エラー"
    override val errorOtherMessageFallback = "不明なエラー"

    override val safetyBackupsTitle = "安全バックアップから復元"
    override val safetyBackupsSubtitle =
        "クラウドデータ適用前に自動保存されたローカルバックアップ"
    override val safetyBackupsSummaryTemplate = "バックアップ: %s件 · %s"
    override val safetyBackupsKeepLabel = "安全バックアップの保持数"
    override val safetyBackupsEmpty = "ローカルの安全バックアップはありません。"
    override val safetyBackupRestoreButton = "復元"
    override val safetyBackupRestoreConfirmTitle = "安全バックアップを復元しますか？"
    override val safetyBackupRestoreConfirmMessage =
        "現在のローカルデータは %s（%s）のバックアップで置き換えられます。"
    override val safetyBackupRestoreConfirmButton = "復元"
    override val safetyBackupRestoreSuccess = "安全バックアップを復元しました。"
    override val safetyBackupRestoreError = "復元に失敗しました: %s"
    override val safetyBackupDeleteButton = "削除"
    override val safetyBackupDeleteConfirmTitle = "安全バックアップを削除しますか？"
    override val safetyBackupDeleteConfirmMessage =
        "%s（%s）のバックアップを削除しますか？この操作は取り消せません。"
    override val safetyBackupDeleteConfirmButton = "削除"
    override val safetyBackupsDeleteOlderButton = "最新3件より古いものをすべて削除"
    override val safetyBackupsDeleteOlderConfirmTitle = "古い安全バックアップを削除しますか？"
    override val safetyBackupsDeleteOlderConfirmMessage =
        "最新3件を残して古いバックアップ（%s件）を削除しますか？この操作は取り消せません。"
    override val safetyBackupsDeleteAllButton = "すべて削除"
    override val safetyBackupsDeleteAllConfirmTitle = "すべての安全バックアップを削除しますか？"
    override val safetyBackupsDeleteAllConfirmMessage =
        "すべての安全バックアップ（%s件、%s）を削除しますか？この操作は取り消せません。"
    override val safetyBackupDeleteError = "削除に失敗しました: %s"
}

object JapaneseSyncDialogStrings : SyncDialogStrings {
    override val title = "Googleドライブ同期"
    override val buttonCancel = "キャンセル"
    override val buttonUpload = "ローカルをアップロード"
    override val buttonDownload = "ドライブから復元"
    override val buttonSyncSettings = "同期設定を開く"
    override val uploadingMessage = "Googleドライブにバックアップをアップロード中..."
    override val downloadingMessage = "ローカルの安全バックアップを作成し、Googleドライブから復元中..."
    override val conflictRemoteNewerTitle = "新しいクラウドデータが見つかりました"
    override val conflictRemoteNewerMessage =
        "Googleドライブのバックアップはローカルより新しいです。クラウドデータを適用しますか？"
    override val conflictIncompatibleTitle = "データの競合"
    override val conflictIncompatibleMessage =
        "ローカルとGoogleドライブの両方でデータが変更されており、自動マージできません。残すデータを選択してください。"
    override val conflictConfirmUploadTitle = "Googleドライブへのアップロードを確認"
    override val conflictConfirmUploadMessage =
        "アップロードする前にローカルとクラウドのデータを確認してください。"
    override val conflictLocalEmptyWarning =
        "警告：ローカルデータが空です（デッキ 0、復習 0）。アップロードするとクラウドのデータが空のデータで上書きされる可能性があります。"
    override val conflictRemoteEmptyWarning =
        "警告：クラウドデータが空です（デッキ 0、復習 0）。復元するとローカルの学習履歴が消去されます。"
    override val conflictLocalSectionTitle = "この端末（ローカル）"
    override val conflictRemoteSectionTitle = "Googleドライブ（クラウド）"
    override val conflictCountsTemplate = "デッキ: %s ・ 復習: %s"
    override val conflictCountsUnknown = "デッキ / 復習: 不明（旧バックアップ）"
    override val conflictNoRemoteBackup = "クラウドにバックアップがありません"
    override val conflictUpdatedTemplate = "更新日時: %s"
    override val conflictRemoteTimeLabel = "クラウドのバックアップ日時"
    override val safetyBackupNotice =
        "クラウドデータを適用する前に、ローカルの安全バックアップが自動で保存されます。"
    override val errorNoNetworkTitle = "ネットワークなし"
    override val errorNoNetworkMessage = "Googleドライブに接続できませんでした。"
    override val errorNotAuthenticatedTitle = "認証の有効期限切れ"
    override val errorNotAuthenticatedMessage = "続行するには同期設定からGoogleで再ログインしてください。"
    override val errorUnexpectedErrorTitle = "予期しないエラー"
    override val errorUnexpectedErrorMessage = "不明な問題が発生しました"
    override val errorUnsupportedDataTitle = "クラウドデータは非対応です"
    override val errorUnsupportedDataMessage =
        "Googleドライブのバックアップはより新しいバージョンのEijiで作成されており、このバージョンでは読み込めません。アプリを更新するか、ローカルデータで上書きしてください。"
}

object JapaneseSyncSnackbarStrings : SyncSnackbarStrings {
    override val errorNoConnection = "接続なし"
    override val errorNotAuthenticated = "Google認証の有効期限切れ"
    override val errorDataNotSupported = "クラウドデータが非対応です"
    override val errorMessageTemplate = "同期エラー: %s"
    override val errorMessageNoReason = "同期エラー"
    override val actionButton = "詳細"
}

object JapaneseDesktopMigrationStrings : DesktopMigrationStrings {
    override val title: String = "Kanji Dojoからデータをコピーしますか？"
    override val message: String =
        "Eijiはデスクトップデータを専用フォルダに保存します。このコンピュータに既存のKanji Dojoデータが見つかりました。"
    override val sourceFolderLabel: String = "元のKanji Dojoフォルダ"
    override val targetFolderLabel: String = "新しいEijiフォルダ"
    override val foundItemsTitle: String = "コピー可能なデータ："
    override val itemDatabase: String = "学習データベース (user_data.sqlite)"
    override val itemPreferences: String = "設定 (user.preferences_pb)"
    override val itemBackups: String = "ローカルバックアップ (backups)"
    override val itemSyncSafetyBackups: String = "同期用安全バックアップ (sync_safety_backups)"
    override val copyOnlyNote: String =
        "ファイルはコピーのみ行われます。元のKanji Dojoフォルダは移動・変更・削除されません。"
    override val copyButton: String = "Eijiにコピー"
    override val startFreshButton: String = "新規開始"
    override val copyingMessage: String = "データをコピーしています..."
    override val errorPrefix: String = "コピーに失敗しました："
}
