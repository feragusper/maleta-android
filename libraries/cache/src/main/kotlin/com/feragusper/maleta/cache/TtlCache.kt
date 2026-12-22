package com.feragusper.maleta.cache

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/** Thread-safe memory cache. Entries expire after [ttl], and the least recently used goes first. */
class TtlCache<K : Any, V : Any>(
    private val clock: Clock,
    private val ttl: Duration = DEFAULT_TTL,
    private val maxEntries: Int = DEFAULT_MAX_ENTRIES,
) {
    private class Entry<V>(val value: V, val storedAt: Long)

    private val entries = object : LinkedHashMap<K, Entry<V>>(INITIAL_CAPACITY, LOAD_FACTOR, true) {
        override fun removeEldestEntry(eldest: Map.Entry<K, Entry<V>>) = size > maxEntries
    }

    operator fun get(key: K): V? = synchronized(entries) {
        val entry = entries[key] ?: return null
        if (clock.nowMillis() - entry.storedAt >= ttl.inWholeMilliseconds) {
            entries.remove(key)
            return null
        }
        entry.value
    }

    operator fun set(key: K, value: V) {
        synchronized(entries) {
            entries[key] = Entry(value, clock.nowMillis())
        }
    }

    private companion object {
        val DEFAULT_TTL = 3.minutes
        const val DEFAULT_MAX_ENTRIES = 50

        // LinkedHashMap defaults, which must be given explicitly to enable access order.
        const val INITIAL_CAPACITY = 16
        const val LOAD_FACTOR = 0.75f
    }
}
