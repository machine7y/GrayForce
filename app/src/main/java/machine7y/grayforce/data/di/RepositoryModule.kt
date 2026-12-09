package machine7y.grayforce.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import machine7y.grayforce.data.repository.BackgroundWorkRepositoryImpl
import machine7y.grayforce.data.repository.DeviceSettingsRepositoryImpl
import machine7y.grayforce.data.repository.SettingsRepositoryImpl
import machine7y.grayforce.domain.repository.BackgroundWorkRepository
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.SettingsRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindDeviceSecureSettingsRepository(
        deviceSettingsRepository: DeviceSettingsRepositoryImpl,
    ): DeviceSettingsRepository

    @Binds
    abstract fun bindBackgroundWorkRepository(
        backgroundWorkRepository: BackgroundWorkRepositoryImpl,
    ): BackgroundWorkRepository

    @Binds
    abstract fun bindSettingsRepository(settingsRepository: SettingsRepositoryImpl): SettingsRepository
}
