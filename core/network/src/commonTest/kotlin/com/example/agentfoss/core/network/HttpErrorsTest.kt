package com.example.agentfoss.core.network

import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.common.mapFailure
import com.example.agentfoss.core.common.runSuspendCatching
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds

/**
 * A REST call made the way a `data` Layer makes one: the app's Ktor setup, the request in `runSuspendCatching`, and
 * the failure through [toAppError]. Only the engine is fake. Ticket 06 moves these cases to the first REST repository.
 */
class HttpErrorsTest {

    private val config = NetworkConfig(
        graphQlUrl = "https://example.com/graphql",
        userAgent = "AgentFoss",
        timeout = 30.seconds,
        logRequests = false,
    )

    @Test
    fun anErrorStatusIsAnHttpError() = runTest {
        val client = HttpClient(MockEngine { respond("Service Unavailable", HttpStatusCode.ServiceUnavailable) }) {
            configureFrom(config)
        }

        val failure = client.fetchText().exceptionOrNull()

        assertEquals(503, assertIs<AppError.Http>(failure).code)
    }

    @Test
    fun aRequestThatGetsNoAnswerIsANetworkError() = runTest {
        val client = HttpClient(MockEngine { throw IOException("Connection refused") }) {
            configureFrom(config)
        }

        val failure = client.fetchText().exceptionOrNull()

        assertIs<AppError.Network>(failure)
    }

    @Test
    fun aSuccessfulAnswerIsItsBody() = runTest {
        val client = HttpClient(MockEngine { respond("[]", HttpStatusCode.OK) }) {
            configureFrom(config)
        }

        assertEquals("[]", client.fetchText().getOrThrow())
    }

    private suspend fun HttpClient.fetchText(): Result<String> =
        runSuspendCatching { get("https://example.com/api/episode").bodyAsText() }.mapFailure { it.toAppError() }
}
