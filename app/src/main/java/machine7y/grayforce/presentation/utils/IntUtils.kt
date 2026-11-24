package machine7y.grayforce.presentation.utils

import android.content.Context
import machine7y.grayforce.R

private const val SECONDS_IN_HOUR = 3600
private const val SECONDS_IN_MINUTE = 60

fun Int.toDurationString(context: Context): String {
    val hours = this / SECONDS_IN_HOUR
    val minutes = (this % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE
    val seconds = this % SECONDS_IN_MINUTE

    return buildString {
        if (hours > 0) append(context.getString(R.string.duration_hours, hours))
        if (minutes > 0) append(context.getString(R.string.duration_minutes, minutes))
        if (seconds > 0) append(context.getString(R.string.duration_seconds, seconds))
        if (isEmpty()) append(context.getString(R.string.duration_seconds, 0))
    }
}
