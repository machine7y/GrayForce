package machine7y.grayforce.presentation.screen.settings

import machine7y.grayforce.presentation.base.mvvm.BaseEvent

sealed interface SettingsEvent : BaseEvent {

    data object Resumed : SettingsEvent

    data class DelaySliderValueChanged(val value: Float) : SettingsEvent

    data object DelaySliderValueChangeFinished : SettingsEvent

    data object DelayDecreaseClicked : SettingsEvent

    data object DelayIncreaseClicked : SettingsEvent

    data class GrayForceCheckedChanged(val isChecked: Boolean) : SettingsEvent

    data object SwitchGrayscaleClicked : SettingsEvent
}
