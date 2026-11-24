<package>

import android.app.Application
import android.os.Build
import dagger.hilt.android.HiltAndroidApp
import <app_package>.core.utils.OsVersion

@HiltAndroidApp
class App : Application() {

    init {
        OsVersion.init(Build.VERSION.SDK_INT)
    }
}
