package com.feragusper.maleta.cache

import com.feragusper.maleta.testing.FakeClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes

class TtlCacheTest {

    private val ttl = 3.minutes
    private val clock = FakeClock()
    private val cache = TtlCache<String, Int>(clock, ttl, maxEntries = 2)

    @Test
    fun `unknown key has no value`() {
        assertNull(cache["a"])
    }

    @Test
    fun `entry is available just before the ttl`() {
        cache["a"] = 1
        clock.advanceBy(ttl - 1.milliseconds)

        assertEquals(1, cache["a"])
    }

    @Test
    fun `entry expires exactly at the ttl`() {
        cache["a"] = 1
        clock.advanceBy(ttl)

        assertNull(cache["a"])
    }

    @Test
    fun `reading an entry does not extend its life`() {
        cache["a"] = 1
        clock.advanceBy(ttl - 1.milliseconds)
        cache["a"]
        clock.advanceBy(1.milliseconds)

        assertNull(cache["a"])
    }

    @Test
    fun `storing a key again replaces its value and restarts its life`() {
        cache["a"] = 1
        clock.advanceBy(ttl - 1.milliseconds)
        cache["a"] = 2
        clock.advanceBy(ttl - 1.milliseconds)

        assertEquals(2, cache["a"])
    }

    @Test
    fun `least recently used entry is evicted when the cache is full`() {
        cache["a"] = 1
        cache["b"] = 2
        cache["a"]
        cache["c"] = 3

        assertEquals(1, cache["a"])
        assertNull(cache["b"])
        assertEquals(3, cache["c"])
    }
}
