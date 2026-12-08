package machine7y.grayforce

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import machine7y.grayforce.domain.usecase.RestoreGrayscaleAlarmUseCase
import javax.inject.Inject

/** The system drops all alarms of the app on reboot and on an app update. */
@AndroidEntryPoint
class RestoreAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var restoreGrayscaleAlarmUseCase: RestoreGrayscaleAlarmUseCase

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RESTORE_ACTION_SET) return

        val pendingResult = goAsync()

        coroutineScope.launch {
            try {
                restoreGrayscaleAlarmUseCase()
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {

        private val RESTORE_ACTION_SET = setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED)
    }
}
