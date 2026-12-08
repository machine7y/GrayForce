package machine7y.grayforce.domain.model

/** Phone makers grouped by shell: one group shares the settings that can stop the app in the background. */
enum class DeviceVendor(val hasOwnBackgroundRestrictions: Boolean) {

    HUAWEI(hasOwnBackgroundRestrictions = true),
    XIAOMI(hasOwnBackgroundRestrictions = true),
    SAMSUNG(hasOwnBackgroundRestrictions = true),
    OPPO(hasOwnBackgroundRestrictions = true),
    VIVO(hasOwnBackgroundRestrictions = true),
    OTHER(hasOwnBackgroundRestrictions = false),
}
