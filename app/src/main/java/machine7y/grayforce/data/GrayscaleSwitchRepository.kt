package machine7y.grayforce.data

interface GrayscaleSwitchRepository {

    suspend fun switchGrayscale(shouldUpdateMainTileService: Boolean = true)

    suspend fun launchAlarmIfNeeded()
}
