package machine7y.grayforce.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import machine7y.grayforce.data.repository.DeviceSettingsRepositoryImpl
import machine7y.grayforce.data.repository.GrayscaleSwitchRepositoryImpl
import machine7y.grayforce.data.repository.SettingsRepositoryImpl
import machine7y.grayforce.domain.repository.DeviceSettingsRepository
import machine7y.grayforce.domain.repository.GrayscaleSwitchRepository
import machine7y.grayforce.domain.repository.SettingsRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindDeviceSecureSettingsRepository(
        deviceSettingsRepository: DeviceSettingsRepositoryImpl,
    ):DeviceSettingsRepository

    @Binds
    abstract fun bindSettingsRepository(settingsRepository: SettingsRepositoryImpl): SettingsRepository

    @Binds
    abstract fun bindGrayscaleSwitchRepository(
        grayscaleSwitchRepository: GrayscaleSwitchRepositoryImpl,
    ): GrayscaleSwitchRepository
}
