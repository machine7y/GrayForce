package machine7y.grayforce.domain.usecase

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

const val NOW_MILLIS = 1_700_000_000_000L

fun createFixedClock(): Clock = Clock.fixed(Instant.ofEpochMilli(NOW_MILLIS), ZoneOffset.UTC)
