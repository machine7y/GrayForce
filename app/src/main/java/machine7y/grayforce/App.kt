package machine7y.grayforce

import android.app.Application
import android.os.Build
import dagger.hilt.android.HiltAndroidApp
import machine7y.grayforce.core.utils.OsVersion

@HiltAndroidApp
class App : Application() {

    init {
        OsVersion.init(Build.VERSION.SDK_INT)
    }
}
