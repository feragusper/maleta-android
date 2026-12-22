package com.feragusper.maleta.search.data

import com.feragusper.maleta.network.createRetrofit
import com.feragusper.maleta.testing.MockServerRule
import com.feragusper.maleta.testing.fixture
import com.feragusper.maleta.testing.queryParameters
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.MockResponse
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import retrofit2.create
import kotlin.time.Duration.Companion.seconds

/** Checks the HTTP contract with Open-Meteo against a local server. */
class SearchApiTest {

    @get:Rule
    val server = MockServerRule()

    @Test
    fun `search sends the expected request and reads the response`() = runBlocking {
        server.enqueue(MockResponse(body = fixture("search_londres.json")))

        val response = searchApi().search("nueva york")

        val url = server.takeRequestUrl()
        assertEquals("/v1/search", url.encodedPath)
        assertEquals(
            mapOf("name" to "nueva york", "count" to "20", "language" to "es", "format" to "json"),
            url.queryParameters(),
        )
        assertEquals(20, response.results.size)
    }

    @Test
    fun `cancelling the coroutine cancels the HTTP call`() = runBlocking {
        val httpCallCancelled = CompletableDeferred<Unit>()
        val client = OkHttpClient.Builder()
            .eventListener(
                object : EventListener() {
                    override fun canceled(call: Call) {
                        httpCallCancelled.complete(Unit)
                    }
                },
            )
            .build()

        // No response is enqueued, so the call stays in flight until it is cancelled.
        val search = launch(Dispatchers.IO) { searchApi(client).search("londres") }
        server.takeRequestUrl()
        search.cancelAndJoin()

        withTimeout(5.seconds) { httpCallCancelled.await() }
    }

    private fun searchApi(client: OkHttpClient = OkHttpClient()): SearchApi =
        createRetrofit(client, server.baseUrl).create()
}
