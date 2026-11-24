package machine7y.grayforce.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import machine7y.grayforce.data.scheduler.AlarmSchedulerImpl
import machine7y.grayforce.domain.scheduler.AlarmScheduler

@Module
@InstallIn(SingletonComponent::class)
interface SchedulerModule {

    @Binds
    fun bindAlarmScheduler(impl: AlarmSchedulerImpl): AlarmScheduler
}
