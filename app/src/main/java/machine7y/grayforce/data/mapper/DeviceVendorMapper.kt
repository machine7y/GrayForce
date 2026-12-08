package machine7y.grayforce.data.mapper

import machine7y.grayforce.domain.model.DeviceVendor
import java.util.Locale

object DeviceVendorMapper {

    /** [manufacturer] is `Build.MANUFACTURER`; makers report it in different letter cases. */
    fun map(manufacturer: String): DeviceVendor = when (manufacturer.lowercase(Locale.ROOT)) {
        "huawei", "honor" -> DeviceVendor.HUAWEI
        "xiaomi", "redmi", "poco" -> DeviceVendor.XIAOMI
        "samsung" -> DeviceVendor.SAMSUNG
        "oppo", "realme", "oneplus" -> DeviceVendor.OPPO
        "vivo", "iqoo" -> DeviceVendor.VIVO
        else -> DeviceVendor.OTHER
    }
}
