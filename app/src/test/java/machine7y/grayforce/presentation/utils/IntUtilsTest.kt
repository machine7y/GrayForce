package machine7y.grayforce.presentation.utils

import android.content.Context
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import machine7y.grayforce.R
import org.junit.Test

class IntUtilsTest {

    private val context = mockk<Context>()

    @Test
    fun `toDurationString joins hours minutes and seconds when all are present`() {
        stubDuration(R.string.duration_hours, 1, "1h")
        stubDuration(R.string.duration_minutes, 1, "1m")
        stubDuration(R.string.duration_seconds, 1, "1s")

        val durationString = 3661.toDurationString(context)

        assertThat(durationString).isEqualTo("1h1m1s")
    }

    @Test
    fun `toDurationString shows only hours when duration is a whole hour`() {
        stubDuration(R.string.duration_hours, 1, "1h")

        val durationString = 3600.toDurationString(context)

        assertThat(durationString).isEqualTo("1h")
    }

    @Test
    fun `toDurationString shows only minutes when duration is a whole minute under an hour`() {
        stubDuration(R.string.duration_minutes, 1, "1m")

        val durationString = 60.toDurationString(context)

        assertThat(durationString).isEqualTo("1m")
    }

    @Test
    fun `toDurationString shows only seconds when duration is under a minute`() {
        stubDuration(R.string.duration_seconds, 59, "59s")

        val durationString = 59.toDurationString(context)

        assertThat(durationString).isEqualTo("59s")
    }

    @Test
    fun `toDurationString shows zero seconds when duration is zero`() {
        stubDuration(R.string.duration_seconds, 0, "0s")

        val durationString = 0.toDurationString(context)

        assertThat(durationString).isEqualTo("0s")
    }

    private fun stubDuration(resId: Int, value: Int, result: String) {
        every { context.getString(resId, value) } returns result
    }
}
