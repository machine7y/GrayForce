package machine7y.grayforce.data

interface DeviceSettingsRepository {

    fun hasWriteSecureSettingsPermission(): Boolean

    fun disableGrayscale()

    fun isGrayscaleEnabled(): Boolean

    fun toggleGrayscale()
}
