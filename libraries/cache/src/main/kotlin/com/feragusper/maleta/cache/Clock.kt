package com.feragusper.maleta.cache

/** A monotonic time source: only differences between two readings are meaningful. */
fun interface Clock {
    fun nowMillis(): Long
}
