package com.example.agentfoss.core.network

import co.touchlab.kermit.Logger
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.http.DefaultHttpEngine
import com.apollographql.apollo.network.http.LoggingInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.Logger as KtorLogger

// Neither function names an engine. Ktor finds OkHttp on the classpath and Apollo uses its default engine, which is
// OkHttp too, so there is no platform-specific network code (ADR-0031).

/** The Ktor client, set up from [config]. */
internal fun createHttpClient(config: NetworkConfig): HttpClient = HttpClient { configureFrom(config) }

/** Sets a Ktor client up from [config]. A test applies it to a client on a mock engine. */
internal fun HttpClientConfig<*>.configureFrom(config: NetworkConfig) {
    // An error status throws a `ResponseException`, which `toAppError` maps to `AppError.Http`. Without this it would
    // look like an answer. Coil treats either as a failed image.
    expectSuccess = true
    install(UserAgent) {
        agent = config.userAgent
    }
    install(HttpTimeout) {
        connectTimeoutMillis = config.timeout.inWholeMilliseconds
        socketTimeoutMillis = config.timeout.inWholeMilliseconds
    }
    if (config.logRequests) {
        install(Logging) {
            // The request line and the response status, without headers or bodies.
            level = LogLevel.INFO
            logger = object : KtorLogger {
                override fun log(message: String) = networkLog.d(message)
            }
        }
    }
}

/** The Apollo client, set up from the same [config]. */
internal fun createApolloClient(config: NetworkConfig): ApolloClient {
    val builder = ApolloClient.Builder()
        .serverUrl(config.graphQlUrl)
        .httpEngine(DefaultHttpEngine(timeoutMillis = config.timeout.inWholeMilliseconds))
        .addHttpHeader("User-Agent", config.userAgent)
    if (config.logRequests) {
        builder.addHttpInterceptor(
            // `BASIC` is the request line and the response status. Apollo puts an empty line between the two, which
            // isn't worth a log entry.
            LoggingInterceptor(LoggingInterceptor.Level.BASIC) { message ->
                if (message.isNotBlank()) networkLog.d(message)
            },
        )
    }
    return builder.build()
}

internal val networkLog = Logger.withTag("Network")
