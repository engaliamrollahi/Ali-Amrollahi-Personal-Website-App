package com.example.core

import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "PlayUpdateController"

sealed interface PlayUpdateState {
    data object Idle : PlayUpdateState
    data object Checking : PlayUpdateState
    data class UpToDate(val versionCode: Int) : PlayUpdateState
    data class Available(val availableVersionCode: Int, val stalenessDays: Int?) : PlayUpdateState
    data class Downloading(val progressPercent: Int) : PlayUpdateState
    data object DownloadedReadyToInstall : PlayUpdateState
    data class UnavailableOrError(val reason: String) : PlayUpdateState
}

class PlayUpdateController(context: Context) {

    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context.applicationContext)

    private val _state = MutableStateFlow<PlayUpdateState>(PlayUpdateState.Idle)
    val state: StateFlow<PlayUpdateState> = _state.asStateFlow()

    private var cachedUpdateInfo: AppUpdateInfo? = null

    private val installStateListener = InstallStateUpdatedListener { installState ->
        when (installState.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val total = installState.totalBytesToDownload().coerceAtLeast(1L)
                val downloaded = installState.bytesDownloaded()
                val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                _state.value = PlayUpdateState.Downloading(pct)
            }
            InstallStatus.DOWNLOADED -> {
                _state.value = PlayUpdateState.DownloadedReadyToInstall
            }
            InstallStatus.FAILED -> {
                _state.value = PlayUpdateState.UnavailableOrError("Play update download failed (${installState.installErrorCode()})")
            }
            else -> Unit
        }
    }

    fun registerListener() {
        runCatching {
            appUpdateManager.registerListener(installStateListener)
        }.onFailure {
            Log.w(TAG, "Failed to register Play install listener", it)
        }
    }

    fun unregisterListener() {
        runCatching {
            appUpdateManager.unregisterListener(installStateListener)
        }.onFailure {
            Log.w(TAG, "Failed to unregister Play install listener", it)
        }
    }

    fun checkForUpdate(
        currentVersionCode: Int,
        launcher: ActivityResultLauncher<IntentSenderRequest>? = null,
        autoStartFlexible: Boolean = false
    ) {
        _state.value = PlayUpdateState.Checking
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                cachedUpdateInfo = info
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        _state.value = PlayUpdateState.DownloadedReadyToInstall
                    }
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                        _state.value = PlayUpdateState.Available(
                            availableVersionCode = info.availableVersionCode(),
                            stalenessDays = info.clientVersionStalenessDays()
                        )
                        if (autoStartFlexible && launcher != null) {
                            startFlexibleUpdate(launcher)
                        }
                    }
                    else -> {
                        _state.value = PlayUpdateState.UpToDate(currentVersionCode)
                    }
                }
            }
            .addOnFailureListener { error ->
                Log.w(TAG, "Google Play update check unavailable: ${error.message}")
                _state.value = PlayUpdateState.UnavailableOrError(
                    error.localizedMessage ?: "Google Play Store update service unavailable on this device"
                )
            }
    }

    fun startFlexibleUpdate(launcher: ActivityResultLauncher<IntentSenderRequest>): Boolean {
        val info = cachedUpdateInfo ?: return false
        return runCatching {
            appUpdateManager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
            )
        }.onFailure {
            Log.e(TAG, "Unable to launch Google Play flexible update flow", it)
            _state.value = PlayUpdateState.UnavailableOrError(it.localizedMessage ?: "Failed to start update")
        }.getOrDefault(false)
    }

    fun resumeIfDownloaded(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            cachedUpdateInfo = info
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                _state.value = PlayUpdateState.DownloadedReadyToInstall
            } else if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                runCatching {
                    appUpdateManager.startUpdateFlowForResult(
                        info,
                        launcher,
                        AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                    )
                }
            }
        }
    }

    fun completeDownloadedUpdate() {
        runCatching {
            appUpdateManager.completeUpdate()
        }.onFailure {
            Log.e(TAG, "Failed to complete Play update", it)
        }
    }
}
