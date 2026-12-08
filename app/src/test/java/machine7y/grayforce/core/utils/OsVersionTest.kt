package machine7y.grayforce.core.utils

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OsVersionTest {

    @Test
    fun `atLeastP returns false when sdk is below P`() {
        OsVersion.init(sdkInt = 27)

        assertThat(OsVersion.atLeastP()).isFalse()
    }

    @Test
    fun `atLeastP returns true when sdk is P`() {
        OsVersion.init(sdkInt = 28)

        assertThat(OsVersion.atLeastP()).isTrue()
    }

    @Test
    fun `atLeastS returns false when sdk is below S`() {
        OsVersion.init(sdkInt = 30)

        assertThat(OsVersion.atLeastS()).isFalse()
    }

    @Test
    fun `atLeastS returns true when sdk is S`() {
        OsVersion.init(sdkInt = 31)

        assertThat(OsVersion.atLeastS()).isTrue()
    }
}
