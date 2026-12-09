package machine7y.grayforce.data.repository

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.database.ContentObserver
import android.provider.Settings
import androidx.core.content.PermissionChecker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import machine7y.grayforce.core.utils.OsVersion
import machine7y.grayforce.domain.repository.DeviceSettingsRepository

@Singleton
class DeviceSettingsRepositoryImpl @Inject constructor(@param:ApplicationContext private val context: Context) :
    DeviceSettingsRepository {

    private val contentResolver
        get() = context.contentResolver

    override fun hasWriteSecureSettingsPermission(): Boolean = PermissionChecker.checkSelfPermission(
        /* context = */
        context,
        /* permission = */
        Manifest.permission.WRITE_SECURE_SETTINGS,
    ) == PermissionChecker.PERMISSION_GRANTED

    override fun canScheduleExactAlarms(): Boolean =
        !OsVersion.atLeastS() || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    override fun enableGrayscale() {
        val resolver = contentResolver

        Settings.Secure.putInt(resolver, DALTONIZER, MONOCHROMACY)
        Settings.Secure.putInt(resolver, DALTONIZER_ENABLED, SETTING_ON)
    }

    override fun disableGrayscale() {
        Settings.Secure.putInt(contentResolver, DALTONIZER_ENABLED, SETTING_OFF)
    }

    override fun isGrayscaleEnabled(): Boolean {
        val isEnabled = Settings.Secure.getInt(contentResolver, DALTONIZER_ENABLED, SETTING_OFF) != SETTING_OFF
        val mode = Settings.Secure.getInt(contentResolver, DALTONIZER, DALTONIZER_MODE_UNSET)

        return isEnabled && mode == MONOCHROMACY
    }

    override fun grayscaleEnabledFlow(): Flow<Boolean> = callbackFlow {
        // No handler: onChange arrives on a binder thread, trySend is thread-safe.
        val observer = object : ContentObserver(null) {

            override fun onChange(selfChange: Boolean) {
                trySend(isGrayscaleEnabled())
            }
        }
        GRAYSCALE_SETTING_NAME_LIST.forEach { name ->
            contentResolver.registerContentObserver(
                /* uri = */
                Settings.Secure.getUriFor(name),
                /* notifyForDescendants = */
                false,
                /* observer = */
                observer,
            )
        }
        // Read after registering, so a change between the read and the registration isn't lost.
        trySend(isGrayscaleEnabled())

        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }
        .conflate()
        // enableGrayscale() writes two settings, so one switch triggers onChange twice.
        .distinctUntilChanged()

    override fun toggleGrayscale() {
        if (isGrayscaleEnabled()) {
            disableGrayscale()
        } else {
            enableGrayscale()
        }
    }

    companion object {

        private const val DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
        private const val DALTONIZER = "accessibility_display_daltonizer"

        private const val SETTING_ON = 1
        private const val SETTING_OFF = 0

        private const val MONOCHROMACY = 0
        private const val DALTONIZER_MODE_UNSET = -1

        private val GRAYSCALE_SETTING_NAME_LIST = listOf(DALTONIZER_ENABLED, DALTONIZER)
    }
}
