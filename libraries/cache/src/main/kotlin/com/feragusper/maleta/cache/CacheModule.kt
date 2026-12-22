package com.feragusper.maleta.cache

import android.os.SystemClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object CacheModule {

    /** Not affected by changes to the device time, and keeps counting while it sleeps. */
    @Provides
    fun provideClock(): Clock = Clock { SystemClock.elapsedRealtime() }
}
