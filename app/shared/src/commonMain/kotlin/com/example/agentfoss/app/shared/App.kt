package com.example.agentfoss.app.shared

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.agentfoss.core.navigation.Navigator
import com.example.agentfoss.core.navigation.navSavedStateConfiguration
import com.example.agentfoss.feature.characters.api.CharactersKey

/** The whole app, shared by Android and desktop. */
@Composable
fun App(graph: AppGraphBase) {
    MaterialTheme {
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
            entryProvider = entryProvider,
        )
    }
}
