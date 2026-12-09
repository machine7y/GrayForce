package machine7y.grayforce.data.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import machine7y.grayforce.AlertReceiver
import machine7y.grayforce.domain.scheduler.AlarmScheduler

private const val ALERT_REQUEST_CODE = 1

class AlarmSchedulerImpl @Inject constructor(@param:ApplicationContext private val context: Context) : AlarmScheduler {

    override fun scheduleAlarm(triggerTimeMillis: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AlertReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            /* context = */
            context,
            /* requestCode = */
            ALERT_REQUEST_CODE,
            /* intent = */
            intent,
            /* flags = */
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent)
        } catch (_: SecurityException) {
            // Exact alarm permission was revoked (Android 12+): fall back to an inexact alarm that may fire later.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent)
        }
    }
}
