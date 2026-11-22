package machine7y.grayforce.presentation.utils

import kotlin.math.abs

/**
 * Non-linear delay slider scale: slider position (index) <-> delay in seconds.
 * The step grows with the delay, so short delays can be set precisely and long ones are still reachable.
 */
object DelayScale {

    private val segmentList = listOf(
        Segment(endSeconds = 30, stepSeconds = 1),
        Segment(endSeconds = 2 * 60, stepSeconds = 5),
        Segment(endSeconds = 5 * 60, stepSeconds = 10),
        Segment(endSeconds = 10 * 60, stepSeconds = 30),
        Segment(endSeconds = 60 * 60, stepSeconds = 60),
        Segment(endSeconds = 3 * 60 * 60, stepSeconds = 5 * 60),
    )

    private val secondsList: List<Int> = buildList {
        var segmentStartSeconds = 0
        segmentList.forEach { segment ->
            addAll(segmentStartSeconds + segment.stepSeconds..segment.endSeconds step segment.stepSeconds)
            segmentStartSeconds = segment.endSeconds
        }
    }

    val lastIndex: Int = secondsList.lastIndex

    val sliderValueRange: ClosedFloatingPointRange<Float> = 0f..lastIndex.toFloat()

    // Compose Slider counts only the positions between the two ends.
    val sliderSteps: Int = secondsList.size - 2

    fun toSeconds(index: Int): Int = secondsList[index.coerceIn(0, lastIndex)]

    /** Nearest position for [seconds]; values outside the scale are clamped to its ends. */
    fun toIndex(seconds: Int): Int = secondsList.indices.minBy { index -> abs(secondsList[index] - seconds) }

    private class Segment(
        val endSeconds: Int,
        val stepSeconds: Int,
    )
}
