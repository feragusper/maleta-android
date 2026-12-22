package com.feragusper.maleta.search.domain

import com.feragusper.maleta.destination.domain.Destination
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchDestinationsUseCaseTest {

    private val query = checkNotNull(SearchQuery.from("londres"))
    private val repository = mockk<SearchRepository>()
    private val searchDestinations = SearchDestinationsUseCase(repository)

    @Test
    fun `most populated duplicate is kept`() = runTest {
        val district = destination(id = 1, population = 8_072)
        val city = destination(id = 2, population = 8_961_989)
        repositoryReturns(district, city)

        assertEquals(Outcome.Success(listOf(city)), searchDestinations(query))
    }

    @Test
    fun `duplicate with known population wins over unknown population`() = runTest {
        val unknown = destination(id = 1, population = null)
        val known = destination(id = 2, population = 0)
        repositoryReturns(unknown, known)

        assertEquals(Outcome.Success(listOf(known)), searchDestinations(query))
    }

    @Test
    fun `first duplicate is kept when no population is known`() = runTest {
        val first = destination(id = 1, population = null)
        val second = destination(id = 2, population = null)
        repositoryReturns(first, second)

        assertEquals(Outcome.Success(listOf(first)), searchDestinations(query))
    }

    @Test
    fun `destinations that differ in name, region or country are all kept`() = runTest {
        val destinations = arrayOf(
            destination(id = 1),
            destination(id = 2, name = "Londres Oeste"),
            destination(id = 3, region = "Gales"),
            destination(id = 4, region = null),
            destination(id = 5, country = "Argentina"),
            destination(id = 6, country = null),
        )
        repositoryReturns(*destinations)

        assertEquals(Outcome.Success(destinations.toList()), searchDestinations(query))
    }

    @Test
    fun `repository order is respected after removing duplicates`() = runTest {
        val district = destination(id = 1, population = 8_072)
        val argentina = destination(id = 2, country = "Argentina", population = 3_004)
        val city = destination(id = 3, population = 8_961_989)
        val mexico = destination(id = 4, country = "México", population = 9_000_000)
        repositoryReturns(district, argentina, city, mexico)

        assertEquals(Outcome.Success(listOf(city, argentina, mexico)), searchDestinations(query))
    }

    @Test
    fun `no results is a success`() = runTest {
        repositoryReturns()

        assertEquals(Outcome.Success(emptyList<Destination>()), searchDestinations(query))
    }

    @Test
    fun `repository error is propagated`() = runTest {
        coEvery { repository.search(query) } returns Outcome.Failure(DomainError.Network)

        assertEquals(Outcome.Failure(DomainError.Network), searchDestinations(query))
    }

    private fun repositoryReturns(vararg destinations: Destination) {
        coEvery { repository.search(query) } returns Outcome.Success(destinations.toList())
    }
}

private fun destination(
    id: Long = 1,
    name: String = "Londres",
    region: String? = "Inglaterra",
    country: String? = "Reino Unido",
    population: Long? = null,
) = Destination(
    id = id,
    name = name,
    region = region,
    country = country,
    population = population,
    latitude = 51.50853,
    longitude = -0.12574,
)
