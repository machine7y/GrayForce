package machine7y.grayforce.domain.repository

import kotlinx.coroutines.flow.Flow

interface DeviceSettingsRepository {

    fun hasWriteSecureSettingsPermission(): Boolean

    fun canScheduleExactAlarms(): Boolean

    fun enableGrayscale()

    fun disableGrayscale()

    fun isGrayscaleEnabled(): Boolean

    fun grayscaleEnabledFlow(): Flow<Boolean>

    fun toggleGrayscale()
}
