package app.capgo.app_update

import android.app.Activity
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import org.junit.Assert.assertEquals
import org.junit.Test

class AppUpdateUnitTest {

    private val appUpdate = AppUpdate()

    @Test
    fun mapsUpdateAvailabilityCodes() {
        assertEquals(
            AppUpdateAvailabilityCode.UNKNOWN,
            appUpdate.mapUpdateAvailability(UpdateAvailability.UNKNOWN)
        )
        assertEquals(
            AppUpdateAvailabilityCode.UPDATE_NOT_AVAILABLE,
            appUpdate.mapUpdateAvailability(UpdateAvailability.UPDATE_NOT_AVAILABLE)
        )
        assertEquals(
            AppUpdateAvailabilityCode.UPDATE_AVAILABLE,
            appUpdate.mapUpdateAvailability(UpdateAvailability.UPDATE_AVAILABLE)
        )
        assertEquals(
            AppUpdateAvailabilityCode.UPDATE_IN_PROGRESS,
            appUpdate.mapUpdateAvailability(UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS)
        )
    }

    @Test
    fun mapsInstallStatusCodes() {
        assertEquals(FlexibleUpdateInstallStatusCode.PENDING, appUpdate.mapInstallStatus(InstallStatus.PENDING))
        assertEquals(FlexibleUpdateInstallStatusCode.DOWNLOADING, appUpdate.mapInstallStatus(InstallStatus.DOWNLOADING))
        assertEquals(FlexibleUpdateInstallStatusCode.DOWNLOADED, appUpdate.mapInstallStatus(InstallStatus.DOWNLOADED))
        assertEquals(FlexibleUpdateInstallStatusCode.INSTALLING, appUpdate.mapInstallStatus(InstallStatus.INSTALLING))
        assertEquals(FlexibleUpdateInstallStatusCode.INSTALLED, appUpdate.mapInstallStatus(InstallStatus.INSTALLED))
        assertEquals(FlexibleUpdateInstallStatusCode.FAILED, appUpdate.mapInstallStatus(InstallStatus.FAILED))
        assertEquals(FlexibleUpdateInstallStatusCode.CANCELED, appUpdate.mapInstallStatus(InstallStatus.CANCELED))
    }

    @Test
    fun mapsActivityResults() {
        assertEquals(AppUpdateResultCodeValue.OK, appUpdate.mapActivityResultCode(Activity.RESULT_OK))
        assertEquals(AppUpdateResultCodeValue.CANCELED, appUpdate.mapActivityResultCode(Activity.RESULT_CANCELED))
        assertEquals(
            AppUpdateResultCodeValue.FAILED,
            appUpdate.mapActivityResultCode(ActivityResult.RESULT_IN_APP_UPDATE_FAILED)
        )
    }

    @Test
    fun buildsStoreUrls() {
        assertEquals(
            "market://details?id=app.capgo.demo",
            appUpdate.buildMarketUrl("app.capgo.demo")
        )
        assertEquals(
            "https://play.google.com/store/apps/details?id=app.capgo.demo",
            appUpdate.buildPlayStoreWebUrl("app.capgo.demo")
        )
    }
}
