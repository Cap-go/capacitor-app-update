package app.capgo.app_update

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.getcapacitor.JSObject
import com.getcapacitor.Logger
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

@CapacitorPlugin(name = "AppUpdate")
class AppUpdatePlugin : Plugin() {

    private val pluginVersion = "9.0.0"
    private val implementation = AppUpdate()
    private lateinit var appUpdateManager: AppUpdateManager
    private lateinit var updateResultLauncher: ActivityResultLauncher<IntentSenderRequest>

    private var cachedAppUpdateInfo: AppUpdateInfo? = null
    private var pendingUpdateCall: PluginCall? = null
    private var pendingUpdateType: Int? = null
    private var isFlexibleListenerRegistered = false

    private val installStateUpdatedListener = InstallStateUpdatedListener { state: InstallState ->
        handleFlexibleInstallState(state)
    }

    override fun load() {
        appUpdateManager = AppUpdateManagerFactory.create(context)
        updateResultLauncher = bridge.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            handleUpdateFlowResult(result.resultCode)
        }
    }

    override fun handleOnDestroy() {
        unregisterFlexibleListener()
        pendingUpdateCall = null
        pendingUpdateType = null
        cachedAppUpdateInfo = null
        super.handleOnDestroy()
    }

    @PluginMethod
    fun getAppUpdateInfo(call: PluginCall) {
        val packageInfo = try {
            implementation.getPackageInfo(context)
        } catch (ex: Exception) {
            call.reject("Failed to read package info: ${ex.localizedMessage}", ex)
            return
        }

        val currentVersionCode = implementation.getCurrentVersionCode(packageInfo)
        val currentVersionName = implementation.getCurrentVersionName(packageInfo)

        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { info ->
                cachedAppUpdateInfo = info
                val availability = implementation.mapUpdateAvailability(info.updateAvailability())
                val ret = JSObject().apply {
                    put("currentVersionCode", currentVersionCode)
                    put("currentVersionName", currentVersionName)
                    if (
                        info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE ||
                        info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    ) {
                        put("availableVersionCode", info.availableVersionCode().toString())
                    }
                    put("updateAvailability", availability)
                    put("updatePriority", info.updatePriority())
                    put("immediateUpdateAllowed", info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE))
                    put("flexibleUpdateAllowed", info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE))
                    info.clientVersionStalenessDays()?.let { days ->
                        put("clientVersionStalenessDays", days)
                    }
                    put("installStatus", implementation.mapInstallStatus(info.installStatus()))
                }
                call.resolve(ret)
            }
            .addOnFailureListener { ex ->
                Logger.error(TAG, "Failed to get app update info", ex)
                call.reject("Failed to get app update info: ${ex.localizedMessage}", ex)
            }
    }

    @PluginMethod
    fun openAppStore(call: PluginCall) {
        val packageName = call.getString("appId")?.trim()?.takeIf { it.isNotEmpty() } ?: context.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse(implementation.buildMarketUrl(packageName))).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(marketIntent)
            call.resolve()
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(implementation.buildPlayStoreWebUrl(packageName))).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
                call.resolve()
            } catch (ex: Exception) {
                Logger.error(TAG, "Failed to open Play Store listing", ex)
                call.reject("Failed to open Google Play Store: ${ex.localizedMessage}", ex)
            }
        } catch (ex: Exception) {
            Logger.error(TAG, "Failed to open Play Store listing", ex)
            call.reject("Failed to open Google Play Store: ${ex.localizedMessage}", ex)
        }
    }

    @PluginMethod
    fun performImmediateUpdate(call: PluginCall) {
        startUpdateFlow(call, AppUpdateType.IMMEDIATE)
    }

    @PluginMethod
    fun startFlexibleUpdate(call: PluginCall) {
        startUpdateFlow(call, AppUpdateType.FLEXIBLE)
    }

    @PluginMethod
    fun completeFlexibleUpdate(call: PluginCall) {
        appUpdateManager.completeUpdate()
            .addOnSuccessListener {
                unregisterFlexibleListener()
                call.resolve()
            }
            .addOnFailureListener { ex ->
                Logger.error(TAG, "Failed to complete flexible update", ex)
                call.reject("Failed to complete flexible update: ${ex.localizedMessage}", ex)
            }
    }

    @PluginMethod
    fun getPluginVersion(call: PluginCall) {
        val ret = JSObject().apply {
            put("version", pluginVersion)
        }
        call.resolve(ret)
    }

    private fun startUpdateFlow(call: PluginCall, @AppUpdateType updateType: Int) {
        val info = cachedAppUpdateInfo
        if (info == null) {
            resolveWithCode(call, AppUpdateResultCodeValue.INFO_MISSING)
            return
        }

        val availability = info.updateAvailability()
        if (
            availability != UpdateAvailability.UPDATE_AVAILABLE &&
            availability != UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
        ) {
            resolveWithCode(call, AppUpdateResultCodeValue.NOT_AVAILABLE)
            return
        }

        if (!info.isUpdateTypeAllowed(updateType)) {
            resolveWithCode(call, AppUpdateResultCodeValue.NOT_ALLOWED)
            return
        }

        if (pendingUpdateCall != null) {
            resolveWithCode(call, AppUpdateResultCodeValue.FAILED)
            return
        }

        if (updateType == AppUpdateType.FLEXIBLE) {
            registerFlexibleListener()
        }

        pendingUpdateCall = call
        pendingUpdateType = updateType

        try {
            val options = AppUpdateOptions.newBuilder(updateType).build()
            val started = appUpdateManager.startUpdateFlowForResult(info, updateResultLauncher, options)
            if (!started) {
                if (updateType == AppUpdateType.FLEXIBLE) {
                    unregisterFlexibleListener()
                }
                pendingUpdateCall = null
                pendingUpdateType = null
                resolveWithCode(call, AppUpdateResultCodeValue.FAILED)
            }
        } catch (ex: Exception) {
            Logger.error(TAG, "Failed to start in-app update flow", ex)
            if (updateType == AppUpdateType.FLEXIBLE) {
                unregisterFlexibleListener()
            }
            pendingUpdateCall = null
            pendingUpdateType = null
            resolveWithCode(call, AppUpdateResultCodeValue.FAILED)
        }
    }

    private fun handleUpdateFlowResult(resultCode: Int) {
        val call = pendingUpdateCall
        val updateType = pendingUpdateType
        pendingUpdateCall = null
        pendingUpdateType = null

        val mappedCode = implementation.mapActivityResultCode(resultCode)
        if (updateType == AppUpdateType.FLEXIBLE && mappedCode != AppUpdateResultCodeValue.OK) {
            unregisterFlexibleListener()
        }

        if (call != null) {
            resolveWithCode(call, mappedCode)
        }
    }

    private fun handleFlexibleInstallState(state: InstallState) {
        val installStatus = state.installStatus()
        val payload = JSObject().apply {
            put("installStatus", implementation.mapInstallStatus(installStatus))
            if (installStatus == InstallStatus.DOWNLOADING) {
                put("bytesDownloaded", state.bytesDownloaded())
                put("totalBytesToDownload", state.totalBytesToDownload())
            }
        }
        notifyListeners(EVENT_FLEXIBLE_UPDATE_STATE_CHANGE, payload)

        if (
            installStatus == InstallStatus.INSTALLED ||
            installStatus == InstallStatus.FAILED ||
            installStatus == InstallStatus.CANCELED
        ) {
            unregisterFlexibleListener()
        }
    }

    private fun registerFlexibleListener() {
        if (!isFlexibleListenerRegistered) {
            appUpdateManager.registerListener(installStateUpdatedListener)
            isFlexibleListenerRegistered = true
        }
    }

    private fun unregisterFlexibleListener() {
        if (isFlexibleListenerRegistered) {
            appUpdateManager.unregisterListener(installStateUpdatedListener)
            isFlexibleListenerRegistered = false
        }
    }

    private fun resolveWithCode(call: PluginCall, code: Int) {
        val ret = JSObject().apply {
            put("code", code)
        }
        call.resolve(ret)
    }

    companion object {
        private const val TAG = "AppUpdatePlugin"
        private const val EVENT_FLEXIBLE_UPDATE_STATE_CHANGE = "onFlexibleUpdateStateChange"
    }
}
