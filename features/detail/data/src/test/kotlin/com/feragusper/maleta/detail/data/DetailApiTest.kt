package com.feragusper.maleta.detail.data

import com.feragusper.maleta.network.apiCall
import com.feragusper.maleta.network.createRetrofit
import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.testing.MockServerRule
import com.feragusper.maleta.testing.fixture
import com.feragusper.maleta.testing.queryParameters
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import retrofit2.create

/** Checks the HTTP contract with Open-Meteo against a local server. */
class DetailApiTest {

    @get:Rule
    val server = MockServerRule()

    @Test
    fun `destination by id sends the expected request and reads the response`() = runBlocking {
        server.enqueue(MockResponse(body = fixture("get_londres.json")))

        val response = api<DestinationApi>().getById(2643743)

        val url = server.takeRequestUrl()
        assertEquals("/v1/get", url.encodedPath)
        assertEquals(
            mapOf("id" to "2643743", "language" to "es", "format" to "json"),
            url.queryParameters(),
        )
        assertEquals("Londres", response.name)
    }

    @Test
    fun `forecast sends the expected request and reads the response`() = runBlocking {
        server.enqueue(MockResponse(body = fixture("forecast_londres.json")))

        val response = api<ForecastApi>().getForecast(latitude = 51.50853, longitude = -0.12574)

        val url = server.takeRequestUrl()
        assertEquals("/v1/forecast", url.encodedPath)
        assertEquals(
            mapOf(
                "latitude" to "51.50853",
                "longitude" to "-0.12574",
                "daily" to "temperature_2m_max,temperature_2m_min," +
                    "precipitation_probability_max,uv_index_max",
                "timezone" to "auto",
                "forecast_days" to "7",
            ),
            url.queryParameters(),
        )
        assertEquals(7, response.daily.time.size)
    }

    @Test
    fun `invalid date is an unknown error`() {
        server.enqueue(MockResponse(body = """{"daily":{"time":["tomorrow"]}}"""))

        val outcome = runBlocking { apiCall { api<ForecastApi>().getForecast(0.0, 0.0) } }

        assertEquals(Outcome.Failure(DomainError.Unknown), outcome)
    }

    private inline fun <reified T : Any> api(): T =
        createRetrofit(OkHttpClient(), server.baseUrl).create()
}
