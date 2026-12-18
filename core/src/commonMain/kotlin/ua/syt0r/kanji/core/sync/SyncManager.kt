package ua.syt0r.kanji.core.sync

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import ua.syt0r.kanji.core.logger.Logger
import ua.syt0r.kanji.core.sync.google.GoogleAuthManager
import ua.syt0r.kanji.core.sync.google.GoogleAuthState
import ua.syt0r.kanji.core.sync.use_case.HandleSyncIntentUseCase

interface SyncManager {
    val state: StateFlow<SyncFeatureState>
    fun syncAfterPractice()
}

class DefaultSyncManager(
    private val googleAuthManager: GoogleAuthManager,
    private val handleSyncIntentUseCase: HandleSyncIntentUseCase,
    dispatcher: CoroutineDispatcher = Dispatchers.IO
) : SyncManager {

    private val workerScope = CoroutineScope(dispatcher)

    private val _state = MutableStateFlow<SyncFeatureState>(SyncFeatureState.Loading)
    override val state: StateFlow<SyncFeatureState> = _state

    init {
        workerScope.launch { handleStateUpdates() }
    }

    override fun syncAfterPractice() {
        when (val current = _state.value) {
            is SyncFeatureState.Enabled -> {
                Logger.d("Triggering auto-sync after practice session")
                current.autoSync()
            }

            else -> Unit
        }
    }

    private suspend fun handleStateUpdates() {
        syncFeatureStateFlow().collectLatest { syncFeatureState ->
            Logger.d("syncFeatureState[$syncFeatureState]")
            _state.value = syncFeatureState
        }
    }

    private fun syncFeatureStateFlow(): Flow<SyncFeatureState> {
        return googleAuthManager.state
            .distinctUntilChangedBy { authState ->
                when (authState) {
                    GoogleAuthState.Loading -> 0
                    is GoogleAuthState.SignedIn -> 1
                    GoogleAuthState.SignedOut,
                    GoogleAuthState.SigningIn,
                    is GoogleAuthState.Error -> 2
                }
            }
            .transformLatest { authState ->
                when (authState) {
                    GoogleAuthState.Loading -> {
                        emit(SyncFeatureState.Loading)
                    }

                    GoogleAuthState.SignedOut,
                    GoogleAuthState.SigningIn,
                    is GoogleAuthState.Error -> {
                        emit(SyncFeatureState.Disabled)
                    }

                    is GoogleAuthState.SignedIn -> coroutineScope {
                        val enabledState = SyncEnabledState(
                            coroutineScope = this,
                            handleSyncIntentUseCase = handleSyncIntentUseCase,
                            googleAuthManager = googleAuthManager
                        )
                        emit(enabledState)
                    }
                }
            }
    }

}

private class SyncEnabledState(
    private val coroutineScope: CoroutineScope,
    private val handleSyncIntentUseCase: HandleSyncIntentUseCase,
    private val googleAuthManager: GoogleAuthManager
) : SyncFeatureState.Enabled {

    private data class IntentData(
        val intent: SyncIntent,
        val result: CompletableDeferred<SyncState>? = null
    )

    private val intentJobChannel = Channel<IntentData>(
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private val _state = MutableStateFlow<SyncState>(SyncState.Refreshing(isSilent = true))
    override val state: StateFlow<SyncState> = _state

    init {
        coroutineScope.launch {
            intentJobChannel.consumeAsFlow().collectLatest {
                val last = handleSyncIntentUseCase(coroutineScope, it.intent)
                    .onEach { syncState ->
                        syncState.updateAppState()
                        _state.value = syncState
                    }
                    .last()

                it.result?.complete(last)
            }
        }
        // Sync automatically on app start (or right after signing in)
        coroutineScope.launch { intentJobChannel.send(IntentData(SyncIntent.AutoSync)) }
    }

    override fun sync(): CompletableDeferred<SyncState> {
        return handleIntent(SyncIntent.Sync)
    }

    override fun autoSync(): CompletableDeferred<SyncState> {
        return handleIntent(SyncIntent.AutoSync)
    }

    override fun resolveConflict(strategy: SyncConflictResolveStrategy) {
        handleIntent(SyncIntent.ResolveConflict(strategy))
    }

    override fun cancel() {
        handleIntent(SyncIntent.Cancel)
    }

    private fun handleIntent(intent: SyncIntent): CompletableDeferred<SyncState> {
        val completableDeferred = CompletableDeferred<SyncState>()
        coroutineScope.launch { intentJobChannel.send(IntentData(intent, completableDeferred)) }
        return completableDeferred
    }

    private suspend fun SyncState.updateAppState() {
        when (this) {
            is SyncState.Error.Api -> {
                if (issue == SyncIssue.NotAuthenticated) {
                    googleAuthManager.onAuthInvalidated()
                }
            }

            else -> Unit
        }
    }

}
