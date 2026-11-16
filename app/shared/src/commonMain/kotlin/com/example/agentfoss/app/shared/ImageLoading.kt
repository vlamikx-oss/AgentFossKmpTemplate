package com.example.agentfoss.app.shared

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.network.ktor3.KtorNetworkFetcherFactory
import io.ktor.client.HttpClient

/**
 * The image loader behind every `AsyncImage`. It downloads through [httpClient], so images get the same network
 * settings as every other request (ADR-0026).
 */
internal fun imageLoader(context: PlatformContext, httpClient: HttpClient): ImageLoader =
    ImageLoader.Builder(context)
        .components { add(KtorNetworkFetcherFactory(httpClient = { httpClient })) }
        .build()
