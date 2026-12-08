package machine7y.grayforce.data.mapper

import com.google.common.truth.Truth.assertThat
import machine7y.grayforce.domain.model.DeviceVendor
import org.junit.Test

class DeviceVendorMapperTest {

    @Test
    fun `map returns HUAWEI when manufacturer is Honor`() {
        assertThat(DeviceVendorMapper.map("HONOR")).isEqualTo(DeviceVendor.HUAWEI)
    }

    @Test
    fun `map returns XIAOMI when manufacturer is Redmi`() {
        assertThat(DeviceVendorMapper.map("Redmi")).isEqualTo(DeviceVendor.XIAOMI)
    }

    @Test
    fun `map returns SAMSUNG when manufacturer is samsung`() {
        assertThat(DeviceVendorMapper.map("samsung")).isEqualTo(DeviceVendor.SAMSUNG)
    }

    @Test
    fun `map returns OPPO when manufacturer is OnePlus`() {
        assertThat(DeviceVendorMapper.map("OnePlus")).isEqualTo(DeviceVendor.OPPO)
    }

    @Test
    fun `map returns VIVO when manufacturer is iQOO`() {
        assertThat(DeviceVendorMapper.map("iQOO")).isEqualTo(DeviceVendor.VIVO)
    }

    @Test
    fun `map returns OTHER when manufacturer is Google`() {
        assertThat(DeviceVendorMapper.map("Google")).isEqualTo(DeviceVendor.OTHER)
    }
}
