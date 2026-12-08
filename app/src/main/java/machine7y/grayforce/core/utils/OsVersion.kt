package machine7y.grayforce.core.utils

import android.os.Build.VERSION_CODES
import androidx.annotation.ChecksSdkIntAtLeast

object OsVersion {

    private const val SDK_INT_UNSET = -1

    private var sdkInt = SDK_INT_UNSET

    fun init(sdkInt: Int) {
        this.sdkInt = sdkInt
    }

    @ChecksSdkIntAtLeast(api = VERSION_CODES.P)
    fun atLeastP(): Boolean = requireSdkInt() >= VERSION_CODES.P

    @ChecksSdkIntAtLeast(api = VERSION_CODES.S)
    fun atLeastS(): Boolean = requireSdkInt() >= VERSION_CODES.S

    private fun requireSdkInt(): Int {
        check(sdkInt != SDK_INT_UNSET) { "OsVersion.init() wasn't called" }
        return sdkInt
    }
}
