// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.designsystem.component

import com.example.agentfoss.core.testing.screenshot.ScreenshotTest
import com.example.agentfoss.core.testing.screenshot.captureFormFactors
import kotlin.test.Test

/** The components whose layout depends on the window, in every window of the form-factor matrix. */
class ComponentScreenshotTest : ScreenshotTest() {

    @Test
    fun adaptiveNavigationScaffold() = captureFormFactors("AdaptiveNavigationScaffold") {
        AdaptiveNavigationScaffoldPreview()
    }

    @Test
    fun wrappingRow() = captureFormFactors("WrappingRow") { WrappingRowPreview() }
}
