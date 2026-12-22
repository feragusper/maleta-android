package com.feragusper.maleta.network

import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import com.feragusper.maleta.testing.MockServerRule
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import mockwebserver3.MockResponse
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import retrofit2.create
import retrofit2.http.GET

/** Uses real HTTP responses, so the exceptions are the ones thrown in production. */
class ApiCallTest {

    @get:Rule
    val server = MockServerRule()

    @Test
    fun `unreachable server is a network error`() {
        server.stop()

        assertEquals(Outcome.Failure(DomainError.Network), request())
    }

    @Test
    fun `HTTP 400 is a server error`() {
        server.enqueue(MockResponse(code = 400, body = """{"error":true}"""))

        assertEquals(Outcome.Failure(DomainError.Server), request())
    }

    @Test
    fun `HTTP 429 is a server error`() {
        server.enqueue(MockResponse(code = 429))

        assertEquals(Outcome.Failure(DomainError.Server), request())
    }

    @Test
    fun `HTTP 500 is a server error`() {
        server.enqueue(MockResponse(code = 500))

        assertEquals(Outcome.Failure(DomainError.Server), request())
    }

    @Test
    fun `invalid JSON is an unknown error`() {
        server.enqueue(MockResponse(body = "<html>"))

        assertEquals(Outcome.Failure(DomainError.Unknown), request())
    }

    private fun request() = runBlocking {
        apiCall { createRetrofit(OkHttpClient(), server.baseUrl).create<TestApi>().get() }
    }

    @Serializable
    private data class TestResponse(val id: Long)

    private interface TestApi {
        @GET("test")
        suspend fun get(): TestResponse
    }
}
