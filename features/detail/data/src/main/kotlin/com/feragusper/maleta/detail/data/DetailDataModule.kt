package com.feragusper.maleta.detail.data

import com.feragusper.maleta.destination.data.GEOCODING_BASE_URL
import com.feragusper.maleta.detail.domain.DestinationRepository
import com.feragusper.maleta.detail.domain.ForecastRepository
import com.feragusper.maleta.network.createRetrofit
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DetailDataModule {

    @Binds
    abstract fun bindDestinationRepository(impl: DefaultDestinationRepository): DestinationRepository

    @Binds
    abstract fun bindForecastRepository(impl: DefaultForecastRepository): ForecastRepository

    companion object {

        @Provides
        @Singleton
        fun provideDestinationApi(client: OkHttpClient): DestinationApi =
            createRetrofit(client, GEOCODING_BASE_URL).create()

        @Provides
        @Singleton
        fun provideForecastApi(client: OkHttpClient): ForecastApi =
            createRetrofit(client, FORECAST_BASE_URL).create()
    }
}
