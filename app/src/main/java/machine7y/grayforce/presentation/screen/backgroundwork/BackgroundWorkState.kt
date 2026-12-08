package machine7y.grayforce.presentation.screen.backgroundwork

import machine7y.grayforce.domain.model.BackgroundWorkCheck
import machine7y.grayforce.domain.model.DeviceVendor
import machine7y.grayforce.presentation.base.mvvm.BaseState

data class BackgroundWorkState(
    val vendor: DeviceVendor = DeviceVendor.OTHER,
    val checkMap: Map<BackgroundWorkCheck, Boolean> = emptyMap(),
) : BaseState
