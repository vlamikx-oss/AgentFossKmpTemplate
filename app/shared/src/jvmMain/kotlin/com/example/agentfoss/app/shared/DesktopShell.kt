// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.app.shared

import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.agentfoss.core.common.AppDirs
import com.example.agentfoss.core.common.BuildInfo
import dev.zacsweers.metro.createGraphFactory

private const val WINDOW_TITLE = "AgentFoss"

/** The line a smoke test prints once the window has drawn. `scripts/ci/desktop-smoke.sh` looks for it: change both. */
private const val SMOKE_TEST_PASSED = "agentfoss: smoke test: the first frame was drawn"

/**
 * Runs the desktop app: sets up logging, creates the dependency graph and opens the window. Returns when the window
 * is closed.
 *
 * [appDirs] says where the app keeps its files, and [icon] is the window's, the same as the launcher's. With
 * [smokeTest], the app prints [SMOKE_TEST_PASSED] and exits once the window has drawn its first frame:
 * `scripts/ci/desktop-smoke.sh` starts the packaged app that way (ADR-0049).
 */
fun runDesktopApp(appDirs: AppDirs, buildInfo: BuildInfo, icon: Painter?, smokeTest: Boolean) {
    configureLogging(buildInfo)
    val graph = createGraphFactory<AppGraph.Factory>().create(appDirs, buildInfo)
    application {
        Window(onCloseRequest = ::exitApplication, title = WINDOW_TITLE, icon = icon) {
            App(graph)
            if (smokeTest) {
                AfterFirstFrame {
                    println(SMOKE_TEST_PASSED)
                    exitApplication()
                }
            }
        }
    }
}
