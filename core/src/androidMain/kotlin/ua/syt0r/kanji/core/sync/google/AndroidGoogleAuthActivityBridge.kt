package ua.syt0r.kanji.core.sync.google

import android.content.IntentSender
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.ref.WeakReference

class AndroidGoogleAuthActivityBridge {

    private var activityRef: WeakReference<AppCompatActivity>? = null
    private var launcher: ActivityResultLauncher<IntentSenderRequest>? = null
    private var pendingDeferred: CompletableDeferred<ActivityResult>? = null

    val currentActivity: AppCompatActivity?
        get() = activityRef?.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    fun attach(activity: AppCompatActivity) {
        activityRef = WeakReference(activity)
        launcher = activity.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            pendingDeferred?.complete(result)
            pendingDeferred = null
        }
    }

    fun detach(activity: AppCompatActivity) {
        if (activityRef?.get() === activity) {
            pendingDeferred?.cancel()
            pendingDeferred = null
            launcher = null
            activityRef = null
        }
    }

    suspend fun launchIntentSender(intentSender: IntentSender): ActivityResult {
        val deferred = CompletableDeferred<ActivityResult>()
        withContext(Dispatchers.Main) {
            val activeLauncher = launcher
                ?: error("Activity is not attached for Google authorization")
            pendingDeferred?.cancel()
            pendingDeferred = deferred
            activeLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
        }
        return deferred.await()
    }

}
