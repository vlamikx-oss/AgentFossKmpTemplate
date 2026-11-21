package com.example.agentfoss.app.shared

import androidx.compose.ui.input.key.Key
import com.example.agentfoss.core.ui.KeyboardShortcut
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class NamedShortcutsTest {

    @Test
    fun everyShortcutIsListedWithWhatItDoes() = runTest {
        assertEquals(
            listOf(
                NamedShortcut("Characters", KeyboardShortcut(Key.One, ctrl = true)),
                NamedShortcut("Settings", KeyboardShortcut(Key.Two, ctrl = true)),
                NamedShortcut("Back", KeyboardShortcut(Key.DirectionLeft, alt = true)),
                NamedShortcut("Refresh", KeyboardShortcut(Key.R, ctrl = true)),
            ),
            namedKeyboardShortcuts(),
        )
    }
}
