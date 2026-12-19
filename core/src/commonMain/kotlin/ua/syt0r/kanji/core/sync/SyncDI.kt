package ua.syt0r.kanji.core.sync

import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import ua.syt0r.kanji.core.sync.google.DefaultGoogleDriveSyncApi
import ua.syt0r.kanji.core.sync.google.GoogleDriveSyncApi
import ua.syt0r.kanji.core.sync.use_case.ApplyRemoteSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.CreateTrackingChangesSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultApplyRemoteSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultCreateTrackingChangesSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultGetLocalSyncDataInfoUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultGetLocalSyncDataSummaryUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultHandleSyncIntentUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultRefreshSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.DefaultUploadSyncDataUseCase
import ua.syt0r.kanji.core.sync.use_case.GetLocalSyncDataInfoUseCase
import ua.syt0r.kanji.core.sync.use_case.GetLocalSyncDataSummaryUseCase
import ua.syt0r.kanji.core.sync.use_case.HandleSyncIntentUseCase
import ua.syt0r.kanji.core.sync.use_case.RefreshSyncStateUseCase
import ua.syt0r.kanji.core.sync.use_case.UploadSyncDataUseCase

fun Module.addSyncDefinitions() {

    single<GoogleDriveSyncApi> {
        DefaultGoogleDriveSyncApi(
            googleAuthManager = get(),
            httpClient = get(),
            json = Json { ignoreUnknownKeys = true }
        )
    }

    single<SyncManager> {
        DefaultSyncManager(
            googleAuthManager = get(),
            handleSyncIntentUseCase = get()
        )
    }

    factory<GetLocalSyncDataInfoUseCase> {
        DefaultGetLocalSyncDataInfoUseCase(
            appPreferences = get()
        )
    }

    factory<GetLocalSyncDataSummaryUseCase> {
        DefaultGetLocalSyncDataSummaryUseCase(
            userDataDatabaseManager = get()
        )
    }

    factory<CreateTrackingChangesSyncStateUseCase> {
        DefaultCreateTrackingChangesSyncStateUseCase(
            appPreferences = get(),
            getLocalSyncDataInfoUseCase = get()
        )
    }

    factory<HandleSyncIntentUseCase> {
        DefaultHandleSyncIntentUseCase(
            refreshSyncStateUseCase = get(),
            uploadSyncDataUseCase = get(),
            applyRemoteSyncDataUseCase = get(),
            createTrackingChangesSyncStateUseCase = get()
        )
    }

    factory<RefreshSyncStateUseCase> {
        DefaultRefreshSyncStateUseCase(
            appPreferences = get(),
            getLocalSyncDataInfoUseCase = get(),
            getLocalSyncDataSummaryUseCase = get(),
            googleDriveSyncApi = get()
        )
    }

    factory<UploadSyncDataUseCase> {
        DefaultUploadSyncDataUseCase(
            appPreferences = get(),
            getLocalSyncDataInfoUseCase = get(),
            getLocalSyncDataSummaryUseCase = get(),
            googleDriveSyncApi = get(),
            syncBackupFileProvider = get(),
            platformFileHandler = get(),
            backupManager = get(),
            syncSafetyBackupFileProvider = get()
        )
    }

    factory<ApplyRemoteSyncDataUseCase> {
        DefaultApplyRemoteSyncDataUseCase(
            googleDriveSyncApi = get(),
            getLocalSyncDataInfoUseCase = get(),
            syncBackupFileProvider = get(),
            syncSafetyBackupFileProvider = get(),
            platformFileHandler = get(),
            backupManager = get(),
            appPreferences = get()
        )
    }

}
