package machine7y.grayforce.domain.repository

import machine7y.grayforce.domain.model.DeviceVendor

interface BackgroundWorkRepository {

    fun deviceVendor(): DeviceVendor

    /** `false` when the user restricted the app's background activity in the system battery settings. */
    fun isBackgroundActivityAllowed(): Boolean

    fun isIgnoringBatteryOptimizations(): Boolean
}
