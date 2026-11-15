package com.example.agentfoss.app.shared

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.agentfoss.core.common.AppDirs
import dev.zacsweers.metro.createGraphFactory

private const val WINDOW_TITLE = "AgentFoss"

/**
 * Runs the desktop app: creates the dependency graph and opens the window. Returns when the window is closed.
 *
 * [appDirs] says where the app keeps its files.
 */
fun runDesktopApp(appDirs: AppDirs) {
    val graph = createGraphFactory<AppGraph.Factory>().create(appDirs)
    application {
        Window(onCloseRequest = ::exitApplication, title = WINDOW_TITLE) {
            App(graph)
        }
    }
}
