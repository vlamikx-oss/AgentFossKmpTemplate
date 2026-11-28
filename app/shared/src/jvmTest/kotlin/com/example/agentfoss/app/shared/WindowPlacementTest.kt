// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.app.shared

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import com.example.agentfoss.core.testing.InMemorySettingsFile
import kotlinx.coroutines.test.runTest
import java.awt.Rectangle
import kotlin.test.Test
import kotlin.test.assertEquals

class WindowPlacementTest {

    private val file = InMemorySettingsFile()

    private val screen = Rectangle(0, 0, 1920, 1080)

    @Test
    fun aClosedWindowReopensAtTheSizeAndPositionItWasLeftAt() = runTest {
        file.withStore { store ->
            store.saveWindowPlacement(
                WindowState(position = WindowPosition(120.dp, 80.dp), size = DpSize(900.dp, 700.dp)),
            )
        }

        val reopened = file.withStore { store -> store.restoredWindowState(listOf(screen)) }

        assertEquals(WindowPosition(120.dp, 80.dp), reopened.position)
        assertEquals(DpSize(900.dp, 700.dp), reopened.size)
    }

    @Test
    fun aWindowLeftOnAScreenThatIsGoneReopensWhereTheSystemPutsNewWindows() = runTest {
        // Left on a second screen to the right, which was unplugged since.
        file.withStore { store ->
            store.saveWindowPlacement(
                WindowState(position = WindowPosition(2100.dp, 80.dp), size = DpSize(900.dp, 700.dp)),
            )
        }

        val reopened = file.withStore { store -> store.restoredWindowState(listOf(screen)) }

        assertEquals(WindowPosition.PlatformDefault, reopened.position)
        assertEquals(DpSize(900.dp, 700.dp), reopened.size)
    }

    @Test
    fun theFirstLaunchOpensWhereTheSystemPutsNewWindowsAtTheDefaultSize() = runTest {
        val opened = file.withStore { store -> store.restoredWindowState(listOf(screen)) }

        assertEquals(WindowPosition.PlatformDefault, opened.position)
        assertEquals(DpSize(800.dp, 600.dp), opened.size)
        assertEquals(WindowPlacement.Floating, opened.placement)
    }

    @Test
    fun aMaximizedWindowReopensMaximized() = runTest {
        file.withStore { store ->
            store.saveWindowPlacement(
                WindowState(
                    placement = WindowPlacement.Maximized,
                    position = WindowPosition(0.dp, 0.dp),
                    size = DpSize(1920.dp, 1080.dp),
                ),
            )
        }

        val reopened = file.withStore { store -> store.restoredWindowState(listOf(screen)) }

        assertEquals(WindowPlacement.Maximized, reopened.placement)
    }

    @Test
    fun aWindowWhosePositionTheSystemNeverToldKeepsItsSize() = runTest {
        file.withStore { store -> store.saveWindowPlacement(WindowState(size = DpSize(900.dp, 700.dp))) }

        val reopened = file.withStore { store -> store.restoredWindowState(listOf(screen)) }

        assertEquals(WindowPosition.PlatformDefault, reopened.position)
        assertEquals(DpSize(900.dp, 700.dp), reopened.size)
    }
}
