package com.feragusper.maleta.testing

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.HttpUrl
import org.junit.rules.ExternalResource
import java.util.concurrent.TimeUnit

/** A local HTTP server that is running during each test. */
class MockServerRule : ExternalResource() {

    private val server = MockWebServer()

    /** Kept, so a test can still use it after [stop]. */
    lateinit var baseUrl: String
        private set

    override fun before() {
        server.start()
        baseUrl = server.url("/").toString()
    }

    override fun after() = stop()

    fun stop() = server.close()

    fun enqueue(response: MockResponse) = server.enqueue(response)

    /** Waits for the next request and returns its URL. */
    fun takeRequestUrl(): HttpUrl =
        checkNotNull(server.takeRequest(5, TimeUnit.SECONDS)) { "No request was sent" }.url
}

fun HttpUrl.queryParameters(): Map<String, String?> =
    queryParameterNames.associateWith { queryParameter(it) }
