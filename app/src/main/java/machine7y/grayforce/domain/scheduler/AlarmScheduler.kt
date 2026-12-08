package machine7y.grayforce.domain.scheduler

interface AlarmScheduler {

    /** Schedules the alarm at [triggerTimeMillis], wall-clock time since the epoch, replacing the pending one. */
    fun scheduleAlarm(triggerTimeMillis: Long)
}
