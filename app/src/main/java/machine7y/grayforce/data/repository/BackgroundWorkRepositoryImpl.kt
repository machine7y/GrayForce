package machine7y.grayforce.data.repository

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import machine7y.grayforce.core.utils.OsVersion
import machine7y.grayforce.data.mapper.DeviceVendorMapper
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.domain.repository.BackgroundWorkRepository
import javax.inject.Inject

class BackgroundWorkRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BackgroundWorkRepository {

    override fun deviceVendor(): DeviceVendor = DeviceVendorMapper.map(Build.MANUFACTURER)

    // The user can restrict background activity only since Android 9.
    override fun isBackgroundActivityAllowed(): Boolean =
        !OsVersion.atLeastP() || !context.getSystemService(ActivityManager::class.java).isBackgroundRestricted

    override fun isIgnoringBatteryOptimizations(): Boolean =
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
}
