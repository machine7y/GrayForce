package machine7y.grayforce.presentation.screen.settings

import machine7y.grayforce.DEFAULT_DELAY
import machine7y.grayforce.DEFAULT_GRAY_FORCE_ENABLE
import machine7y.grayforce.presentation.base.mvvm.BaseState
import machine7y.grayforce.presentation.utils.DelayScale
import kotlin.math.roundToInt

data class SettingsState(
    val hasWriteSecureSettingsPermission: Boolean,
    val isGrayForceEnabled: Boolean = DEFAULT_GRAY_FORCE_ENABLE,
    val delaySliderValue: Float = DelayScale.toIndex(DEFAULT_DELAY).toFloat(),
) : BaseState {

    val delaySeconds: Int
        get() = DelayScale.toSeconds(delaySliderValue.roundToInt())
}
