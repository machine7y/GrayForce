package machine7y.grayforce.data.provider

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.TileService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import machine7y.grayforce.MainTileService
import machine7y.grayforce.core.provider.MainTileProvider
import javax.inject.Inject

private const val UPDATE_DELAY_MILLIS = 100L

class MainTileProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : MainTileProvider {

    override suspend fun requestUpdate() {
        delay(UPDATE_DELAY_MILLIS)
        TileService.requestListeningState(context, ComponentName(context, MainTileService::class.java))
    }
}
