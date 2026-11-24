package machine7y.grayforce.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import machine7y.grayforce.core.provider.MainTileProvider
import machine7y.grayforce.data.provider.MainTileProviderImpl

@Module
@InstallIn(SingletonComponent::class)
interface ProviderModule {

    @Binds
    fun bindMainTileProvider(impl: MainTileProviderImpl): MainTileProvider
}
