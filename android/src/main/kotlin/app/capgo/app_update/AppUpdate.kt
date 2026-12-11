package app.capgo.app_update

import android.app.Activity
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

object AppUpdateAvailabilityCode {
    const val UNKNOWN = 0
    const val UPDATE_NOT_AVAILABLE = 1
    const val UPDATE_AVAILABLE = 2
    const val UPDATE_IN_PROGRESS = 3
}

object AppUpdateResultCodeValue {
    const val OK = 0
    const val CANCELED = 1
    const val FAILED = 2
    const val NOT_AVAILABLE = 3
    const val NOT_ALLOWED = 4
    const val INFO_MISSING = 5
}

object FlexibleUpdateInstallStatusCode {
    const val UNKNOWN = 0
    const val PENDING = 1
    const val DOWNLOADING = 2
    const val INSTALLING = 3
    const val INSTALLED = 4
    const val FAILED = 5
    const val CANCELED = 6
    const val DOWNLOADED = 11
}

class AppUpdate {

    fun mapUpdateAvailability(@UpdateAvailability availability: Int): Int {
        return when (availability) {
            UpdateAvailability.UPDATE_NOT_AVAILABLE -> AppUpdateAvailabilityCode.UPDATE_NOT_AVAILABLE
            UpdateAvailability.UPDATE_AVAILABLE -> AppUpdateAvailabilityCode.UPDATE_AVAILABLE
            UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> AppUpdateAvailabilityCode.UPDATE_IN_PROGRESS
            else -> AppUpdateAvailabilityCode.UNKNOWN
        }
    }

    fun mapInstallStatus(@InstallStatus status: Int): Int {
        return when (status) {
            InstallStatus.PENDING -> FlexibleUpdateInstallStatusCode.PENDING
            InstallStatus.DOWNLOADING -> FlexibleUpdateInstallStatusCode.DOWNLOADING
            InstallStatus.INSTALLING -> FlexibleUpdateInstallStatusCode.INSTALLING
            InstallStatus.INSTALLED -> FlexibleUpdateInstallStatusCode.INSTALLED
            InstallStatus.FAILED -> FlexibleUpdateInstallStatusCode.FAILED
            InstallStatus.CANCELED -> FlexibleUpdateInstallStatusCode.CANCELED
            InstallStatus.DOWNLOADED -> FlexibleUpdateInstallStatusCode.DOWNLOADED
            else -> FlexibleUpdateInstallStatusCode.UNKNOWN
        }
    }

    fun mapActivityResultCode(resultCode: Int): Int {
        return when (resultCode) {
            Activity.RESULT_OK -> AppUpdateResultCodeValue.OK
            Activity.RESULT_CANCELED -> AppUpdateResultCodeValue.CANCELED
            ActivityResult.RESULT_IN_APP_UPDATE_FAILED -> AppUpdateResultCodeValue.FAILED
            else -> AppUpdateResultCodeValue.FAILED
        }
    }

    fun getPackageInfo(context: Context): PackageInfo {
        val packageManager = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(context.packageName, 0)
        }
    }

    fun getCurrentVersionCode(packageInfo: PackageInfo): String {
        return PackageInfoCompat.getLongVersionCode(packageInfo).toString()
    }

    fun getCurrentVersionName(packageInfo: PackageInfo): String {
        return packageInfo.versionName ?: ""
    }

    fun buildMarketUrl(packageName: String): String {
        return "market://details?id=$packageName"
    }

    fun buildPlayStoreWebUrl(packageName: String): String {
        return "https://play.google.com/store/apps/details?id=$packageName"
    }
}
