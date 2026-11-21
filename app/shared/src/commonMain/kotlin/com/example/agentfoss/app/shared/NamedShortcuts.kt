package com.example.agentfoss.app.shared

import androidx.compose.runtime.Immutable
import com.example.agentfoss.core.ui.AppShortcuts
import com.example.agentfoss.core.ui.KeyboardShortcut
import org.jetbrains.compose.resources.getString
import com.example.agentfoss.core.resources.generated.resources.Res as CoreRes
import com.example.agentfoss.core.resources.generated.resources.navigate_back
import com.example.agentfoss.core.resources.generated.resources.refresh

/** A keyboard shortcut and the [name] of what it does, as a list of the app's shortcuts shows it. */
@Immutable
data class NamedShortcut(val name: String, val shortcut: KeyboardShortcut)

/**
 * Every keyboard shortcut of the app with its name, in the order a list of them shows: the destinations, then the
 * shortcuts of the screens. Android's Keyboard Shortcut Helper lists them, and so can the desktop menu bar.
 */
suspend fun namedKeyboardShortcuts(): List<NamedShortcut> =
    TopLevelDestinations.mapIndexedNotNull { index, destination ->
        AppShortcuts.destination(index)?.let { NamedShortcut(getString(destination.label), it) }
    } + listOf(
        NamedShortcut(getString(CoreRes.string.navigate_back), AppShortcuts.Back),
        NamedShortcut(getString(CoreRes.string.refresh), AppShortcuts.Refresh),
    )
