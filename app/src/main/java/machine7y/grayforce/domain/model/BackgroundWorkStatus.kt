package machine7y.grayforce.domain.model

/** [checkMap] holds only the checks that apply to this phone, in display order, with whether each one passed. */
data class BackgroundWorkStatus(
    val vendor: DeviceVendor,
    val checkMap: Map<BackgroundWorkCheck, Boolean>,
) {

    /**
     * The vendor's own settings, such as app launch or autostart, can't be read. So on such phones the info counts
     * as needing attention until the user has seen it once.
     */
    fun isAttentionNeeded(isInfoViewed: Boolean): Boolean =
        checkMap.containsValue(false) || vendor.hasOwnBackgroundRestrictions && !isInfoViewed
}
