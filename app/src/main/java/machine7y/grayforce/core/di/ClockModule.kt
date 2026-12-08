package machine7y.grayforce.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
object ClockModule {

    // Wall-clock time, the same time base as the RTC alarms that AlarmManager schedules.
    @Provides
    fun provideClock(): Clock = Clock.systemUTC()
}
