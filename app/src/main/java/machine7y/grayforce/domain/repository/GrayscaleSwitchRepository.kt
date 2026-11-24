package machine7y.grayforce.domain.repository

interface GrayscaleSwitchRepository {

    suspend fun switchGrayscale(shouldUpdateMainTileService: Boolean = true)

    suspend fun launchAlarmIfNeeded()
}
