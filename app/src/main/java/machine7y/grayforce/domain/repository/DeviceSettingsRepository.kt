package machine7y.grayforce.domain.repository

interface DeviceSettingsRepository {

    fun hasWriteSecureSettingsPermission(): Boolean

    fun canScheduleExactAlarms(): Boolean

    fun disableGrayscale()

    fun isGrayscaleEnabled(): Boolean

    fun toggleGrayscale()
}
