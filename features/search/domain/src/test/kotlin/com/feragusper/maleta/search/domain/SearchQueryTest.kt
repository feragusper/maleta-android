package com.feragusper.maleta.search.domain

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class SearchQueryTest {

    private val defaultLocale = Locale.getDefault()

    @After
    fun restoreLocale() = Locale.setDefault(defaultLocale)

    @Test
    fun `surrounding spaces and case are ignored`() {
        assertEquals(SearchQuery.from("madrid"), SearchQuery.from("  Madrid "))
        assertEquals("madrid", SearchQuery.from("  Madrid ")?.value)
    }

    @Test
    fun `spaces between words are kept`() {
        assertEquals("nueva york", SearchQuery.from("Nueva York")?.value)
    }

    @Test
    fun `normalization does not depend on the device language`() {
        // In Turkish, "I" is lowercased to a dotless "ı".
        Locale.setDefault(Locale.forLanguageTag("tr"))

        assertEquals("ibiza", SearchQuery.from("IBIZA")?.value)
    }

    @Test
    fun `two characters are enough to search`() {
        assertEquals("lo", SearchQuery.from("lo")?.value)
    }

    @Test
    fun `fewer than two characters are rejected`() {
        assertNull(SearchQuery.from(""))
        assertNull(SearchQuery.from("l"))
    }

    @Test
    fun `spaces do not count towards the minimum length`() {
        assertNull(SearchQuery.from("   "))
        assertNull(SearchQuery.from(" l "))
    }
}
