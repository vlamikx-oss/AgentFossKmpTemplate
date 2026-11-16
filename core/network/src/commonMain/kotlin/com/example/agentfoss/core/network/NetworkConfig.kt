package com.example.agentfoss.core.network

import kotlin.time.Duration

/**
 * The settings the Ktor client and the Apollo client share, so that both talk to the network the same way
 * (ADR-0031).
 */
data class NetworkConfig(
    /** The GraphQL endpoint. Its schema is `src/commonMain/graphql/schema.graphqls` in this module. */
    val graphQlUrl: String,
    /** Sent as the `User-Agent` header of every request. */
    val userAgent: String,
    /** How long connecting may take, and how long a connection may stay silent, before the request fails. */
    val timeout: Duration,
    /** Whether to log each request line and response status. Headers and bodies are never logged. */
    val logRequests: Boolean,
)
