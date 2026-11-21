package machine7y.grayforce.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import machine7y.grayforce.data.DeviceSettingsRepository
import machine7y.grayforce.data.DeviceSettingsRepositoryImpl
import machine7y.grayforce.data.GrayscaleSwitchRepository
import machine7y.grayforce.data.GrayscaleSwitchRepositoryImpl
import machine7y.grayforce.data.SettingsRepository
import machine7y.grayforce.data.SettingsRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindDeviceSecureSettingsRepository(
        deviceSettingsRepository: DeviceSettingsRepositoryImpl
    ): DeviceSettingsRepository

    @Binds
    abstract fun bindSettingsRepository(settingsRepository: SettingsRepositoryImpl): SettingsRepository

    @Binds
    abstract fun bindGrayscaleSwitchRepository(
        grayscaleSwitchRepository: GrayscaleSwitchRepositoryImpl,
    ): GrayscaleSwitchRepository
}
