package machine7y.grayforce.data.repository

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.provider.Settings
import androidx.core.content.PermissionChecker
import dagger.hilt.android.qualifiers.ApplicationContext
import machine7y.grayforce.core.utils.OsVersion
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceSettingsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : DeviceSettingsRepository {

    private val contentResolver
        get() = context.contentResolver

    override fun hasWriteSecureSettingsPermission(): Boolean = PermissionChecker.checkSelfPermission(
        /* context = */ context,
        /* permission = */ Manifest.permission.WRITE_SECURE_SETTINGS,
    ) == PermissionChecker.PERMISSION_GRANTED

    override fun canScheduleExactAlarms(): Boolean =
        !OsVersion.atLeastS() || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    override fun disableGrayscale() {
        Settings.Secure.putInt(contentResolver, DALTONIZER_ENABLED, SETTING_OFF)
    }

    override fun isGrayscaleEnabled(): Boolean {
        val isEnabled = Settings.Secure.getInt(contentResolver, DALTONIZER_ENABLED, SETTING_OFF) != SETTING_OFF
        val mode = Settings.Secure.getInt(contentResolver, DALTONIZER, DALTONIZER_MODE_UNSET)

        return isEnabled && mode == MONOCHROMACY
    }

    override fun toggleGrayscale() {
        if (isGrayscaleEnabled()) {
            disableGrayscale()
        } else {
            enableGrayscale()
        }
    }

    private fun enableGrayscale() {
        val resolver = contentResolver

        Settings.Secure.putInt(resolver, DALTONIZER, MONOCHROMACY)
        Settings.Secure.putInt(resolver, DALTONIZER_ENABLED, SETTING_ON)
    }

    companion object {

        private const val DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
        private const val DALTONIZER = "accessibility_display_daltonizer"

        private const val SETTING_ON = 1
        private const val SETTING_OFF = 0

        private const val MONOCHROMACY = 0
        private const val DALTONIZER_MODE_UNSET = -1
    }
}
