// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.settings.presentation

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.core.ui.KeyboardShortcutRoot
import com.example.agentfoss.feature.settings.domain.ThemeSetting
import kotlin.test.Test
import kotlin.test.assertEquals

/** The settings, driven by the keyboard alone. On the JVM they run with the desktop renderer, offscreen. */
@OptIn(ExperimentalTestApi::class)
class SettingsScreenTest {

    @Test
    fun theKeyboardAlonePicksATheme() = runComposeUiTest {
        val events = mutableListOf<SettingsEvent>()
        setContent {
            AgentFossTheme(dynamicColor = false) {
                // The app's root, which moves the focus with the arrow keys.
                KeyboardShortcutRoot(actions = emptyMap()) {
                    SettingsScreen(state = SettingsState(theme = ThemeSetting.System), onEvent = { events += it })
                }
            }
        }

        onRoot().performKeyInput {
            // The first theme, then the one below it.
            pressKey(Key.Tab)
            pressKey(Key.DirectionDown)
            pressKey(Key.Enter)
            pressKey(Key.DirectionDown)
            pressKey(Key.Spacebar)
        }

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ThemePicked(ThemeSetting.Light),
                SettingsEvent.ThemePicked(ThemeSetting.Dark),
            ),
            events,
        )
    }
}
