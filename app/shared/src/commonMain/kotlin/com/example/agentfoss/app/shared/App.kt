package com.example.agentfoss.app.shared

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import coil3.compose.setSingletonImageLoaderFactory
import com.example.agentfoss.app.shared.generated.resources.Res
import com.example.agentfoss.app.shared.generated.resources.destination_characters
import com.example.agentfoss.app.shared.generated.resources.destination_settings
import com.example.agentfoss.app.shared.generated.resources.person
import com.example.agentfoss.app.shared.generated.resources.settings
import com.example.agentfoss.core.designsystem.component.AdaptiveNavigationScaffold
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.core.designsystem.theme.ThemeMode
import com.example.agentfoss.core.navigation.Navigator
import com.example.agentfoss.core.navigation.navSavedStateConfiguration
import com.example.agentfoss.core.navigation.rememberListDetailSceneStrategy
import com.example.agentfoss.feature.characters.api.CharactersKey
import com.example.agentfoss.feature.settings.api.SettingsKey
import com.example.agentfoss.feature.settings.domain.ThemeSetting
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The whole app, shared by Android and desktop.
 *
 * [openedLink] is the screen a deep link opened the app on, and [newLinks] are the ones that arrive while it runs.
 * Desktop has no deep links (ADR-0048).
 */
@Composable
fun App(graph: AppGraphBase, openedLink: NavKey? = null, newLinks: Flow<NavKey> = emptyFlow()) {
    setSingletonImageLoaderFactory(graph.imageLoaderFactory::newImageLoader)

    // Nothing is drawn until the theme has been read from the settings file, which is quick, so the app never shows
    // in the wrong theme first.
    val themeSetting by remember(graph) { graph.settingsRepository.theme() }.collectAsState(initial = null)
    val theme = themeSetting ?: return

    AgentFossTheme(themeMode = theme.toThemeMode()) {
        CompositionLocalProvider(LocalMetroViewModelFactory provides graph.metroViewModelFactory) {
            val configuration = remember(graph) { navSavedStateConfiguration(graph.navKeySerializers) }
            // The opened link only counts for a new back stack: a restored one already holds it.
            val backStack = rememberNavBackStack(configuration, *deepLinkBackStack(openedLink).toTypedArray())
            val navigator = remember(backStack) { Navigator(backStack) }
            LaunchedEffect(navigator, newLinks) {
                newLinks.collect { link -> navigator.replaceAll(deepLinkBackStack(link)) }
            }
            val entryProvider = remember(graph, navigator) {
                entryProvider<NavKey> {
                    graph.entryInstallers.forEach { installer -> with(installer) { install(navigator) } }
                }
            }

            // A bar on a narrow window, a rail on a wide one. Picking a destination makes it the only screen.
            AdaptiveNavigationScaffold(
                navigationItems = {
                    TopLevelDestinations.forEach { destination ->
                        item(
                            selected = backStack.firstOrNull() == destination.key,
                            onClick = { navigator.replaceRoot(destination.key) },
                            icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                            label = { Text(stringResource(destination.label)) },
                        )
                    }
                },
            ) {
                // The rail takes part of a wide window, so the panes count only the width left beside it.
                BoxWithConstraints {
                    NavDisplay(
                        backStack = backStack,
                        onBack = navigator::back,
                        // Shows a list entry and a detail entry side by side when there is room for both, and one at
                        // a time when there isn't. The entries say which is which with their metadata.
                        sceneStrategies = listOf(
                            rememberListDetailSceneStrategy(paneSeparator = PaneSeparator, availableWidth = maxWidth),
                        ),
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            // Gives each entry its own ViewModels, and clears them when the entry leaves the back
                            // stack.
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        entryProvider = entryProvider,
                    )
                }
            }
        }
    }
}

/** A screen the navigation bar or rail leads to. */
private class TopLevelDestination(val key: NavKey, val label: StringResource, val icon: DrawableResource)

/** The destinations in the navigation bar or rail, in order. The first is the screen the app opens on. */
private val TopLevelDestinations = listOf(
    TopLevelDestination(CharactersKey, Res.string.destination_characters, Res.drawable.person),
    TopLevelDestination(SettingsKey, Res.string.destination_settings, Res.drawable.settings),
)

/** The design system's name for the theme the user picked. */
private fun ThemeSetting.toThemeMode(): ThemeMode = when (this) {
    ThemeSetting.System -> ThemeMode.System
    ThemeSetting.Light -> ThemeMode.Light
    ThemeSetting.Dark -> ThemeMode.Dark
}

/** The first screen. */
private val StartKey: NavKey = TopLevelDestinations.first().key

/**
 * The back stack a deep link to [link] opens: [link] above the first screen, so back leads there and two panes show
 * both. No link, or a link to the first screen, opens the first screen alone.
 */
private fun deepLinkBackStack(link: NavKey?): List<NavKey> = listOfNotNull(StartKey, link?.takeIf { it != StartKey })

/** The line between the list and the detail on a wide window. */
private val PaneSeparator: @Composable () -> Unit = { VerticalDivider() }
