package com.example.agentfoss.app.shared

import com.example.agentfoss.core.navigation.EntryInstaller
import kotlinx.serialization.modules.SerializersModule

/**
 * What [App] needs from the dependency graph.
 *
 * The graph itself, `AppGraph`, is declared once per platform source set. Metro only sees a platform's own
 * contributions from a graph declared in that platform's source set (ADR-0030).
 */
interface AppGraphBase {
    /** One per Presentation layer. */
    val entryInstallers: Set<EntryInstaller>

    /** One per `api` Layer. */
    val navKeySerializers: Set<SerializersModule>
}
