package com.feragusper.maleta.search.domain

import java.util.Locale

/** A normalized query, so equivalent inputs are equal and can share a cache entry. */
@JvmInline
value class SearchQuery private constructor(val value: String) {

    companion object {
        private const val MIN_LENGTH = 2

        /** Returns `null` when [raw] is too short to be searched. */
        fun from(raw: String): SearchQuery? =
            raw.trim()
                .lowercase(Locale.ROOT)
                .takeIf { it.length >= MIN_LENGTH }
                ?.let(::SearchQuery)
    }
}
