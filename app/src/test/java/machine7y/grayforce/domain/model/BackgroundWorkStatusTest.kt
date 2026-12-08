package machine7y.grayforce.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BackgroundWorkStatusTest {

    @Test
    fun `isAttentionNeeded returns false when checks pass and vendor has no own restrictions`() {
        val status = createStatus(vendor = DeviceVendor.OTHER, isCheckPassed = true)

        assertThat(status.isAttentionNeeded(isInfoViewed = false)).isFalse()
    }

    @Test
    fun `isAttentionNeeded returns true when a check fails and info is viewed`() {
        val status = createStatus(vendor = DeviceVendor.OTHER, isCheckPassed = false)

        assertThat(status.isAttentionNeeded(isInfoViewed = true)).isTrue()
    }

    @Test
    fun `isAttentionNeeded returns true when vendor has own restrictions and info is not viewed`() {
        val status = createStatus(vendor = DeviceVendor.HUAWEI, isCheckPassed = true)

        assertThat(status.isAttentionNeeded(isInfoViewed = false)).isTrue()
    }

    @Test
    fun `isAttentionNeeded returns false when vendor has own restrictions and info is viewed`() {
        val status = createStatus(vendor = DeviceVendor.HUAWEI, isCheckPassed = true)

        assertThat(status.isAttentionNeeded(isInfoViewed = true)).isFalse()
    }

    private fun createStatus(vendor: DeviceVendor, isCheckPassed: Boolean) = BackgroundWorkStatus(
        vendor = vendor,
        checkMap = mapOf(
            BackgroundWorkCheck.EXACT_ALARMS to true,
            BackgroundWorkCheck.BACKGROUND_ACTIVITY to isCheckPassed,
        ),
    )
}
