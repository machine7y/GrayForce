package machine7y.grayforce.domain.repository

interface GrayscaleSwitchRepository {

    suspend fun switchGrayscale()

    suspend fun launchAlarmIfNeeded()
}
