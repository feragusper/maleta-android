package com.feragusper.maleta.search.data

import com.feragusper.maleta.destination.data.GEOCODING_BASE_URL
import com.feragusper.maleta.network.createRetrofit
import com.feragusper.maleta.search.domain.SearchRepository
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
internal abstract class SearchDataModule {

    @Binds
    abstract fun bindSearchRepository(impl: DefaultSearchRepository): SearchRepository

    companion object {

        @Provides
        @Singleton
        fun provideSearchApi(client: OkHttpClient): SearchApi =
            createRetrofit(client, GEOCODING_BASE_URL).create()
    }
}
