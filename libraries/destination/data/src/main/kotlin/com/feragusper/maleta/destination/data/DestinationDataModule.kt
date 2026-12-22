package com.feragusper.maleta.destination.data

import com.feragusper.maleta.cache.Clock
import com.feragusper.maleta.cache.TtlCache
import com.feragusper.maleta.destination.domain.Destination
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** The API with the details of the destinations. */
const val GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/"

@Module
@InstallIn(SingletonComponent::class)
internal object DestinationDataModule {

    /** The search stores its results here by id, so the detail does not request them again. */
    @Provides
    @Singleton
    fun provideDestinationCache(clock: Clock): TtlCache<Long, Destination> = TtlCache(clock)
}
