package machine7y.grayforce.presentation.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.net.toUri

@RequiresApi(Build.VERSION_CODES.S)
fun Context.openExactAlarmSettings() {
    // The package URI opens the app's own toggle instead of the list of all apps.
    startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri()))
}

fun Context.openAppDetailsSettings() {
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri()))
}

fun Context.openBatteryOptimizationSettings() {
    try {
        startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    } catch (_: ActivityNotFoundException) {
        // Some shells remove this screen; the app details still lead to the battery settings.
        openAppDetailsSettings()
    }
}

private fun Context.packageUri() = "package:$packageName".toUri()
