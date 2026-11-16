package com.example.agentfoss.app.shared

import com.example.agentfoss.core.navigation.EntryInstaller
import dev.zacsweers.metrox.viewmodel.ViewModelGraph
import io.ktor.client.HttpClient
import kotlinx.serialization.modules.SerializersModule

/**
 * What [App] needs from the dependency graph.
 *
 * The graph itself, `AppGraph`, is declared once per platform source set. Metro only sees a platform's own
 * contributions from a graph declared in that platform's source set (ADR-0030).
 *
 * [ViewModelGraph] adds the factory that creates each screen's ViewModel.
 */
interface AppGraphBase : ViewModelGraph {
    /** One per Presentation layer. */
    val entryInstallers: Set<EntryInstaller>

    /** One per `api` Layer. */
    val navKeySerializers: Set<SerializersModule>

    /** The app's one Ktor client. Images load through it. */
    val httpClient: HttpClient
}
