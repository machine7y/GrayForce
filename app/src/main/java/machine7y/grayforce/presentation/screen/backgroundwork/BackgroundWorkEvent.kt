package machine7y.grayforce.presentation.screen.backgroundwork

import machine7y.grayforce.presentation.base.mvvm.BaseEvent

sealed interface BackgroundWorkEvent : BaseEvent {

    data object Resumed : BackgroundWorkEvent
}
