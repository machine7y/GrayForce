package machine7y.grayforce.presentation.screen.settings

import machine7y.grayforce.domain.DEFAULT_DELAY
import machine7y.grayforce.domain.DEFAULT_GRAY_FORCE_ENABLED
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.presentation.base.mvvm.BaseState
import machine7y.grayforce.presentation.utils.DelayScale
import kotlin.math.roundToInt

data class SettingsState(
    val hasWriteSecureSettingsPermission: Boolean,
    val canScheduleExactAlarms: Boolean,
    val deviceVendor: DeviceVendor,
    val isGrayForceEnabled: Boolean = DEFAULT_GRAY_FORCE_ENABLED,
    val delaySliderValue: Float = DelayScale.toIndex(DEFAULT_DELAY).toFloat(),
    val isBackgroundWorkAttentionNeeded: Boolean = false,
) : BaseState {

    val delaySeconds: Int
        get() = DelayScale.toSeconds(delaySliderValue.roundToInt())
}
