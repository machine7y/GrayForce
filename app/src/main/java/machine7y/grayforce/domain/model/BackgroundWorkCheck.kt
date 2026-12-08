package machine7y.grayforce.domain.model

/** A setting the app can read that decides whether the timer fires on time. */
enum class BackgroundWorkCheck {

    EXACT_ALARMS,
    BACKGROUND_ACTIVITY,
    BATTERY_OPTIMIZATION,
}
