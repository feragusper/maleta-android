package com.feragusper.maleta.search.data

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.network.ApiJson
import com.feragusper.maleta.testing.fixture
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchResponseDtoTest {

    @Test
    fun `every field is mapped`() {
        assertEquals(
            Destination(
                id = 2643743,
                name = "Londres",
                region = "Inglaterra",
                country = "Reino Unido",
                population = 8_961_989,
                latitude = 51.50853,
                longitude = -0.12574,
            ),
            destinationsIn("search_londres.json").first(),
        )
    }

    @Test
    fun `fields omitted by the API are null`() {
        val antarctica = destinationsIn("search_missing_fields.json").first()

        assertEquals("Antártida", antarctica.name)
        assertEquals(null, antarctica.region)
        assertEquals(null, antarctica.country)
    }

    @Test
    fun `response without results is an empty list`() {
        assertEquals(emptyList<Destination>(), destinationsIn("search_no_results.json"))
    }

    private fun destinationsIn(fixture: String) =
        ApiJson.decodeFromString<SearchResponseDto>(fixture(fixture)).toDomain()
}
