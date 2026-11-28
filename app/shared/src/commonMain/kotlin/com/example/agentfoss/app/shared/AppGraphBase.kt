// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.app.shared

import coil3.SingletonImageLoader
import com.example.agentfoss.core.navigation.EntryInstaller
import com.example.agentfoss.feature.settings.domain.SettingsRepository
import dev.zacsweers.metrox.viewmodel.ViewModelGraph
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

    /** Creates the image loader behind every `AsyncImage`. */
    val imageLoaderFactory: SingletonImageLoader.Factory

    /** The settings the user picked, such as the theme the whole app is drawn in. */
    val settingsRepository: SettingsRepository
}
