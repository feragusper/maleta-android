package com.feragusper.maleta.testing

import com.feragusper.maleta.cache.Clock
import kotlin.time.Duration

class FakeClock(private var nowMillis: Long = 1_000) : Clock {

    override fun nowMillis() = nowMillis

    fun advanceBy(duration: Duration) {
        nowMillis += duration.inWholeMilliseconds
    }
}
