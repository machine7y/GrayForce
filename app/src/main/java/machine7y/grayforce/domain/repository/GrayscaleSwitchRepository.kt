package machine7y.grayforce.domain.repository

interface GrayscaleSwitchRepository {

    suspend fun switchGrayscale()

    suspend fun launchAlarmIfNeeded()

    /** Enables grayscale if it is off and GrayForce is on. Returns `true` if grayscale was enabled. */
    suspend fun enableGrayscaleOnAlarm(): Boolean
}
