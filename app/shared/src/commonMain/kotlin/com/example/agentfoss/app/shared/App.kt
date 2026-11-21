package com.example.agentfoss.app.shared

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import coil3.compose.setSingletonImageLoaderFactory
import com.example.agentfoss.core.navigation.Navigator
import com.example.agentfoss.core.navigation.navSavedStateConfiguration
import com.example.agentfoss.core.navigation.rememberListDetailSceneStrategy
import com.example.agentfoss.feature.characters.api.CharactersKey
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory

/** The whole app, shared by Android and desktop. */
@Composable
fun App(graph: AppGraphBase) {
    setSingletonImageLoaderFactory(graph.imageLoaderFactory::newImageLoader)

    MaterialTheme {
        CompositionLocalProvider(LocalMetroViewModelFactory provides graph.metroViewModelFactory) {
            val configuration = remember(graph) { navSavedStateConfiguration(graph.navKeySerializers) }
            val backStack = rememberNavBackStack(configuration, CharactersKey)
            val navigator = remember(backStack) { Navigator(backStack) }
            val entryProvider = remember(graph, navigator) {
                entryProvider<NavKey> {
                    graph.entryInstallers.forEach { installer -> with(installer) { install(navigator) } }
                }
            }

            NavDisplay(
                backStack = backStack,
                onBack = navigator::back,
                // Shows a list entry and a detail entry side by side when the window is wide enough, and one at a
                // time when it isn't. The entries say which is which with their metadata.
                sceneStrategies = listOf(rememberListDetailSceneStrategy(paneSeparator = PaneSeparator)),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    // Gives each entry its own ViewModels, and clears them when the entry leaves the back stack.
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider,
            )
        }
    }
}

/** The line between the list and the detail on a wide window. */
private val PaneSeparator: @Composable () -> Unit = { VerticalDivider() }
