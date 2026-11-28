// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.settings.presentation

import com.example.agentfoss.core.testing.screenshot.ScreenshotTest
import com.example.agentfoss.core.testing.screenshot.captureFormFactors
import kotlin.test.Test

/** The settings screen in every window of the form-factor matrix. */
class SettingsScreenshotTest : ScreenshotTest() {

    @Test
    fun settingsScreen() = captureFormFactors("SettingsScreen") { SettingsScreenPreview() }
}
