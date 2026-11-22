package machine7y.grayforce.presentation.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DelayScaleTest {

    @Test
    fun `scale has 150 positions`() {
        assertEquals(149, DelayScale.lastIndex)
        assertEquals(148, DelayScale.sliderSteps)
        assertEquals(0f..149f, DelayScale.sliderValueRange)
    }

    @Test
    fun `segment boundaries map to expected seconds`() {
        val expectedSecondsByIndex = mapOf(
            0 to 1,
            29 to 30,
            30 to 35,
            47 to 120,
            48 to 130,
            65 to 300,
            66 to 330,
            75 to 600,
            76 to 660,
            125 to 3600,
            126 to 3900,
            149 to 10800,
        )

        expectedSecondsByIndex.forEach { (index, seconds) ->
            assertEquals("index $index", seconds, DelayScale.toSeconds(index))
        }
    }

    @Test
    fun `seconds are strictly increasing`() {
        val secondsList = (0..DelayScale.lastIndex).map(DelayScale::toSeconds)

        secondsList.zipWithNext().forEach { (previous, next) ->
            assertTrue("$previous is followed by $next", next > previous)
        }
    }

    @Test
    fun `toIndex is inverse of toSeconds for every position`() {
        (0..DelayScale.lastIndex).forEach { index ->
            assertEquals(index, DelayScale.toIndex(DelayScale.toSeconds(index)))
        }
    }

    @Test
    fun `off-grid seconds snap to nearest position`() {
        assertEquals(66, DelayScale.toIndex(340)) // 5:40 -> 5:30
        assertEquals(69, DelayScale.toIndex(415)) // 6:55 -> 7:00
        assertEquals(126, DelayScale.toIndex(3800)) // 1:03:20 -> 1:05:00
        assertEquals(125, DelayScale.toIndex(3700)) // 1:01:40 -> 1:00:00
        assertEquals(69, DelayScale.toIndex(435)) // 7:15, a tie between 7:00 and 7:30, goes down
    }

    @Test
    fun `out of range values are clamped`() {
        assertEquals(0, DelayScale.toIndex(0))
        assertEquals(DelayScale.lastIndex, DelayScale.toIndex(5 * 60 * 60))
        assertEquals(1, DelayScale.toSeconds(-1))
        assertEquals(10800, DelayScale.toSeconds(DelayScale.lastIndex + 1))
    }
}
