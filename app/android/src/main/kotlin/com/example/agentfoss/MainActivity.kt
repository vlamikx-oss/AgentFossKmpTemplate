// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss

import android.content.Intent
import android.os.Bundle
import android.view.KeyboardShortcutGroup
import android.view.Menu
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.agentfoss.app.shared.AndroidDeepLinks
import com.example.agentfoss.app.shared.App
import com.example.agentfoss.app.shared.NamedShortcut
import com.example.agentfoss.app.shared.keyboardShortcutGroup
import com.example.agentfoss.app.shared.namedKeyboardShortcuts
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var deepLinks: AndroidDeepLinks

    /** The app's keyboard shortcuts with their names, read once the activity starts. Empty until then. */
    private var shortcuts: List<NamedShortcut> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val graph = (application as AgentFossApplication).graph
        deepLinks = AndroidDeepLinks(graph, scheme = BuildConfig.DEEP_LINK_SCHEME, host = BuildConfig.DEEP_LINK_HOST)
        if (savedInstanceState == null) deepLinks.opened(intent)
        // The names are string resources, and reading one suspends, so they are read ahead of the helper asking.
        lifecycleScope.launch { shortcuts = namedKeyboardShortcuts() }
        setContent {
            App(graph, deepLinks)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinks.arrived(intent)
    }

    /** Lists the app's shortcuts in the Keyboard Shortcut Helper, which Meta+/ opens. */
    override fun onProvideKeyboardShortcuts(data: MutableList<KeyboardShortcutGroup>, menu: Menu?, deviceId: Int) {
        super.onProvideKeyboardShortcuts(data, menu, deviceId)
        if (shortcuts.isNotEmpty()) data += keyboardShortcutGroup(getString(R.string.app_name), shortcuts)
    }
}
