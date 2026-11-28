// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.designsystem.theme

import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeModeTest {

    @Test
    fun systemFollowsADarkSystemTheme() {
        assertEquals(true, ThemeMode.System.isDark(systemDark = true))
    }

    @Test
    fun systemFollowsALightSystemTheme() {
        assertEquals(false, ThemeMode.System.isDark(systemDark = false))
    }

    @Test
    fun systemIsLightWhenTheSystemThemeIsUnknown() {
        assertEquals(false, ThemeMode.System.isDark(systemDark = null))
    }

    @Test
    fun anExplicitChoiceIgnoresTheSystemTheme() {
        assertEquals(true, ThemeMode.Dark.isDark(systemDark = false))
        assertEquals(true, ThemeMode.Dark.isDark(systemDark = null))
        assertEquals(false, ThemeMode.Light.isDark(systemDark = true))
    }
}
