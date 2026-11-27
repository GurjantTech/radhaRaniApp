package com.radharani.app.update

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.radharani.app.ads.AdsManager
import java.util.concurrent.TimeUnit

/**
 * Google Play In-App Updates.
 *
 *  • Flexible (default): Play asks the user, downloads in the background, then a banner offers "Restart".
 *  • Immediate: full-screen, required update — used when the release has update priority ≥ 4
 *    (set in Play Console) or the installed version is 14+ days old.
 *
 * Works only for installs from Google Play; sideloaded/debug builds simply report "no update".
 */
object InAppUpdateManager {

    private const val TAG = "InAppUpdate"
    private const val HIGH_PRIORITY = 4
    private const val IMMEDIATE_AFTER_STALE_DAYS = 14
    private val ASK_AGAIN_AFTER_DECLINE_MILLIS = TimeUnit.DAYS.toMillis(3)

    sealed interface State {
        data object Idle : State
        data class Downloading(val progress: Float) : State
        data object Downloaded : State
    }

    /** Observed by the update banner. */
    var state by mutableStateOf<State>(State.Idle)
        private set

    private var manager: AppUpdateManager? = null
    private var launcher: ActivityResultLauncher<IntentSenderRequest>? = null
    private var appContext: Context? = null
    private var lastRequestedType = AppUpdateType.FLEXIBLE

    private val installListener = InstallStateUpdatedListener { st ->
        state = when (st.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val total = st.totalBytesToDownload()
                State.Downloading(if (total > 0) st.bytesDownloaded().toFloat() / total else 0f)
            }
            InstallStatus.DOWNLOADED -> State.Downloaded
            else -> State.Idle
        }
    }

    /** Call from the activity's onCreate (before it is started). */
    fun register(activity: ComponentActivity) {
        appContext = activity.applicationContext
        val updates = AppUpdateManagerFactory.create(activity)
        manager = updates
        launcher = activity.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK && lastRequestedType == AppUpdateType.FLEXIBLE) {
                // User said "No thanks" — don't ask again for a few days.
                prefs()?.edit()?.putLong(KEY_DECLINED_AT, System.currentTimeMillis())?.apply()
            }
        }
        updates.registerListener(installListener)
        activity.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) = resumeIfNeeded()
            override fun onDestroy(owner: LifecycleOwner) {
                updates.unregisterListener(installListener)
            }
        })
    }

    /**
     * Checks Play for a newer version.
     * @param userInitiated true from the Settings button: ignores the "declined recently" pause
     *        and reports the result through [onResult].
     */
    fun checkForUpdate(userInitiated: Boolean = false, onResult: ((String) -> Unit)? = null) {
        val updates = manager ?: return
        updates.appUpdateInfo
            .addOnSuccessListener { info ->
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        state = State.Downloaded
                        onResult?.invoke("An update is ready — tap Restart to finish 🙏")
                    }
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                        val type = chooseType(info)
                        if (type == null) {
                            onResult?.invoke("An update is available on Google Play")
                            return@addOnSuccessListener
                        }
                        if (type == AppUpdateType.FLEXIBLE && !userInitiated && declinedRecently()) return@addOnSuccessListener
                        startFlow(info, type)
                    }
                    else -> onResult?.invoke("You're on the latest version 🙏")
                }
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Update check failed: ${e.message}")
                val notFromPlay = (e as? InstallException)?.errorCode.let {
                    it == InstallErrorCode.ERROR_APP_NOT_OWNED || it == InstallErrorCode.ERROR_API_NOT_AVAILABLE
                }
                onResult?.invoke(
                    if (notFromPlay) "Updates work when the app is installed from Google Play"
                    else "Couldn't check for updates right now"
                )
            }
    }

    /** Installs a downloaded flexible update (the app restarts). */
    fun completeUpdate() {
        manager?.completeUpdate()
    }

    private fun chooseType(info: AppUpdateInfo): Int? {
        val stale = (info.clientVersionStalenessDays() ?: 0) >= IMMEDIATE_AFTER_STALE_DAYS
        val urgent = info.updatePriority() >= HIGH_PRIORITY || stale
        return when {
            urgent && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> AppUpdateType.FLEXIBLE
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> AppUpdateType.IMMEDIATE
            else -> null
        }
    }

    private fun startFlow(info: AppUpdateInfo, type: Int) {
        val updates = manager ?: return
        val start = launcher ?: return
        lastRequestedType = type
        // Returning from Play's update screen must not trigger an app open ad.
        AdsManager.lastFullScreenAdAt = System.currentTimeMillis()
        runCatching {
            updates.startUpdateFlowForResult(info, start, AppUpdateOptions.newBuilder(type).build())
        }.onFailure { Log.w(TAG, "Could not start update flow: ${it.message}") }
    }

    /** Resume an interrupted immediate update, or surface a finished flexible download. */
    private fun resumeIfNeeded() {
        manager?.appUpdateInfo?.addOnSuccessListener { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) state = State.Downloaded
            if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                startFlow(info, AppUpdateType.IMMEDIATE)
            }
        }
    }

    private fun declinedRecently(): Boolean {
        val at = prefs()?.getLong(KEY_DECLINED_AT, 0L) ?: 0L
        return System.currentTimeMillis() - at < ASK_AGAIN_AFTER_DECLINE_MILLIS
    }

    private fun prefs() = appContext?.getSharedPreferences("in_app_update", Context.MODE_PRIVATE)

    private const val KEY_DECLINED_AT = "declined_at"
}
