package ua.syt0r.kanji.core.user_data.preferences

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalTime
import ua.syt0r.kanji.core.suspended_property.BooleanSuspendedPropertyType
import ua.syt0r.kanji.core.suspended_property.EnumSuspendedPropertyType.Companion.enumSuspendedPropertyType
import ua.syt0r.kanji.core.suspended_property.InstantSuspendedPropertyType
import ua.syt0r.kanji.core.suspended_property.IntSuspendedPropertyType
import ua.syt0r.kanji.core.suspended_property.LocalTimeSuspendedPropertyType
import ua.syt0r.kanji.core.suspended_property.StringSuspendedPropertyType
import ua.syt0r.kanji.core.suspended_property.SuspendedProperty
import ua.syt0r.kanji.core.suspended_property.SuspendedPropertyCreatorScope
import ua.syt0r.kanji.core.suspended_property.jsonPojoSuspendedPropertyType
import ua.syt0r.kanji.core.sync.SyncSafetyBackupRetention
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class AppPreferences(
    creatorScope: SuspendedPropertyCreatorScope
) : PreferencesContract.AppPreferences,
    SuspendedPropertyCreatorScope by creatorScope {

    @OptIn(ExperimentalUuidApi::class)
    override val localDataId: SuspendedProperty<String> = createProperty(
        type = StringSuspendedPropertyType,
        key = "local_data_id",
        initialValue = { Uuid.random().toHexDashString() },
        saveInitialValue = true
    )

    override val localDataTimestamp: SuspendedProperty<Instant?> = createNullableProperty(
        type = InstantSuspendedPropertyType,
        key = "local_data_timestamp",
        initialValue = { null }
    )

    override val lastSyncedDataInfo: SuspendedProperty<PreferencesSyncDataInfo?> =
        createNullableProperty(
            type = jsonPojoSuspendedPropertyType(),
            key = "last_synced_data_info_json",
            initialValue = { null },
            enableBackup = false
        )

    override val syncSafetyBackupsLimit: SuspendedProperty<Int> = createProperty(
        type = IntSuspendedPropertyType,
        key = "sync_safety_backups_limit",
        initialValue = { SyncSafetyBackupRetention.DEFAULT_LIMIT },
        enableBackup = false
    )

    override val analyticsEnabled: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "analytics_enabled",
        initialValue = { true },
        enableBackup = false
    )

    override val practiceType: SuspendedProperty<PreferencesLetterPracticeType> = createProperty(
        type = enumSuspendedPropertyType<PreferencesLetterPracticeType>(),
        key = "practice_type",
        initialValue = { PreferencesLetterPracticeType.Writing }
    )

    override val filterNew: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "filter_new",
        initialValue = { true }
    )

    override val filterDue: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "filter_due",
        initialValue = { true }
    )

    override val filterDone: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "filter_done",
        initialValue = { true }
    )

    override val sortOption: SuspendedProperty<PreferencesLetterSortOption> = createProperty(
        type = enumSuspendedPropertyType<PreferencesLetterSortOption>(),
        key = "sort_option",
        initialValue = { PreferencesLetterSortOption.AddOrder }
    )

    override val isSortDescending: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "is_desc",
        initialValue = { false }
    )

    override val practicePreviewLayout: SuspendedProperty<PreferencesDeckDetailsLetterLayout> =
        createProperty(
            type = enumSuspendedPropertyType<PreferencesDeckDetailsLetterLayout>(),
            key = "practice_preview_layout2",
            initialValue = { PreferencesDeckDetailsLetterLayout.Groups }
        )

    override val kanaGroupsEnabled: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "kana_groups_enabled",
        initialValue = { true }
    )

    override val theme: SuspendedProperty<PreferencesTheme> = createProperty(
        type = enumSuspendedPropertyType<PreferencesTheme>(),
        key = "theme",
        initialValue = { PreferencesTheme.System }
    )

    override val accentColor: SuspendedProperty<PreferencesAccentColor> = createProperty(
        type = enumSuspendedPropertyType<PreferencesAccentColor>(),
        key = "accent_color",
        initialValue = { PreferencesAccentColor.System },
        enableBackup = false
    )

    override val customAccentColorHex: SuspendedProperty<String> = createProperty(
        type = StringSuspendedPropertyType,
        key = "custom_accent_color_hex",
        initialValue = { "#D9624C" },
        enableBackup = false
    )

    override val language: SuspendedProperty<PreferencesLanguage> = createProperty(
        type = enumSuspendedPropertyType<PreferencesLanguage>(),
        key = "app_language",
        initialValue = { PreferencesLanguage.English },
        enableBackup = false
    )

    override val navigationBarStyle: SuspendedProperty<PreferencesNavigationBarStyle> = createProperty(
        type = enumSuspendedPropertyType<PreferencesNavigationBarStyle>(),
        key = "navigation_bar_style",
        initialValue = { PreferencesNavigationBarStyle.FloatingIsland },
        enableBackup = false
    )

    override val navigationBarLabelMode: SuspendedProperty<PreferencesNavigationBarLabelMode> =
        createProperty(
            type = enumSuspendedPropertyType<PreferencesNavigationBarLabelMode>(),
            key = "navigation_bar_label_mode",
            initialValue = { PreferencesNavigationBarLabelMode.Never },
            enableBackup = false
        )

    override val navigationBarHapticEnabled: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "navigation_bar_haptic_enabled",
        initialValue = { true },
        enableBackup = false
    )

    override val hapticFeedbackEnabled: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "haptic_feedback_enabled",
        initialValue = { true },
        enableBackup = false
    )

    override val dailyLimitEnabled: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "daily_limit_enabled",
        initialValue = { true },
        affectSync = true
    )

    override val dailyLimitConfigurationJson: SuspendedProperty<String> = createProperty(
        type = StringSuspendedPropertyType,
        key = "daily_limit_configuration",
        initialValue = { "" },
        affectSync = true
    )

    override val reminderEnabled: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "reminder_enabled",
        initialValue = { false },
        enableBackup = false
    )

    override val reminderTime: SuspendedProperty<LocalTime> = createProperty(
        type = LocalTimeSuspendedPropertyType,
        key = "reminder_time",
        initialValue = { LocalTime(hour = 9, minute = 0) },
        affectSync = true
    )

    override val defaultHomeTab: SuspendedProperty<PreferencesDefaultHomeTab> = createProperty(
        type = enumSuspendedPropertyType(),
        key = "default_home_tab",
        affectSync = true,
        initialValue = { PreferencesDefaultHomeTab.GeneralDashboard }
    )

    override val lastAppVersionWhenChangesDialogShown: SuspendedProperty<String> = createProperty(
        type = StringSuspendedPropertyType,
        key = "last_changes_dialog_version_shown",
        initialValue = { "" }
    )

    override val tutorialSeen: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "tutorial_seen",
        initialValue = { false }
    )

    override val generalDashboardStudyTargets: SuspendedProperty<Map<String, Boolean>> =
        createProperty(
            type = jsonPojoSuspendedPropertyType(),
            key = "general_dashboard_study_targets",
            initialValue = { emptyMap() },
            affectSync = true
        )

    override val letterDashboardPracticeType: SuspendedProperty<PreferencesLetterPracticeType> =
        createProperty(
            type = enumSuspendedPropertyType<PreferencesLetterPracticeType>(),
            key = "letter_dashboard_practice_type",
            initialValue = { PreferencesLetterPracticeType.Writing }
        )

    override val letterDashboardSortByTime: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "letter_dashboard_sort_by_time",
        initialValue = { false }
    )

    override val vocabDashboardPracticeType: SuspendedProperty<PreferencesVocabPracticeType> =
        createProperty(
            type = enumSuspendedPropertyType<PreferencesVocabPracticeType>(),
            key = "vocab_dashboard_practice_type",
            initialValue = { PreferencesVocabPracticeType.Flashcard }
        )

    override val vocabDashboardSortByTime: SuspendedProperty<Boolean> = createProperty(
        type = BooleanSuspendedPropertyType,
        key = "vocab_dashboard_sort_by_time",
        initialValue = { false }
    )

    override val dailyResetTime: SuspendedProperty<LocalTime> = createProperty(
        type = LocalTimeSuspendedPropertyType,
        key = "daily_reset_time",
        initialValue = { LocalTime(0, 0) },
        affectSync = true
    )

    override val searchHistory: SuspendedProperty<List<String>> = createProperty(
        type = jsonPojoSuspendedPropertyType(),
        key = "search_history",
        initialValue = { emptyList() },
        enableBackup = false
    )

}
