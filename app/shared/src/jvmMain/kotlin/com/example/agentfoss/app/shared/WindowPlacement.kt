// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.app.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import com.example.agentfoss.core.datastore.Setting
import com.example.agentfoss.core.datastore.SettingsStore
import kotlinx.coroutines.flow.first
import java.awt.Rectangle
import kotlin.math.roundToInt

/**
 * Keeps where the window is in the settings file, for [restoredWindowState] at the next launch: its position, its
 * size and whether it is maximized. A window the system hasn't given a position keeps only its size and whether it is
 * maximized.
 */
internal suspend fun SettingsStore.saveWindowPlacement(state: WindowState): Result<Unit> {
    val position = state.position.takeIf { it.isSpecified }
    val saved = SavedWindow(
        x = position?.x?.value?.roundToInt(),
        y = position?.y?.value?.roundToInt(),
        width = state.size.width.value.roundToInt(),
        height = state.size.height.value.roundToInt(),
        maximized = state.placement == WindowPlacement.Maximized,
    )
    return set(SavedWindowSetting, saved)
}

/**
 * The window as the app last left it, on one of [screens], the screens' bounds in the same units as the window's
 * position. A window left where none of [screens] shows its title bar any more, such as on a screen that was unplugged,
 * opens where the system puts a new window instead, at the size it had. The first launch opens a window of the default
 * size there.
 */
internal suspend fun SettingsStore.restoredWindowState(screens: List<Rectangle>): WindowState {
    val saved = value(SavedWindowSetting).first() ?: return WindowState()
    return WindowState(
        placement = if (saved.maximized) WindowPlacement.Maximized else WindowPlacement.Floating,
        position = saved.positionOnAnyOf(screens) ?: WindowPosition.PlatformDefault,
        size = DpSize(saved.width.dp, saved.height.dp),
    )
}

/**
 * Gives a floating window the size in [state] once more, after its first frame. On Linux, Java sizes a new window
 * before the window manager has said how wide its frame is, from a guess, and keeps the content's size when the real
 * frame differs, so the window opens a few pixels off the size it was given. As the size is saved again at every
 * close, the window would shrink a little at every launch. After the first frame the real frame is known.
 */
@Composable
internal fun FrameWindowScope.OpenAtTheRequestedSize(state: WindowState) {
    val requested = remember(state) { state.size }
    AfterFirstFrame {
        if (state.placement == WindowPlacement.Floating && requested.isSpecified) {
            window.setSize(requested.width.value.roundToInt(), requested.height.value.roundToInt())
        }
    }
}

/** Where the window was when the app closed: its position, if the system had given it one, and its size, in dp. */
private data class SavedWindow(val x: Int?, val y: Int?, val width: Int, val height: Int, val maximized: Boolean)

/**
 * The window's saved position, if enough of its title bar is there on one of [screens] for the user to grab it and
 * move the window.
 */
private fun SavedWindow.positionOnAnyOf(screens: List<Rectangle>): WindowPosition? {
    if (x == null || y == null) return null
    val titleBar = Rectangle(x, y, width, TITLE_BAR_HEIGHT)
    val grabbable = screens.any { screen ->
        val visible = titleBar.intersection(screen)
        visible.width >= MIN_GRABBABLE_WIDTH && visible.height >= MIN_GRABBABLE_HEIGHT
    }
    return if (grabbable) WindowPosition(x.dp, y.dp) else null
}

/** About the height of a title bar, in dp. The window's position is the top left corner of its title bar. */
private const val TITLE_BAR_HEIGHT = 32

/** How much of the title bar has to be on a screen for the window to keep its position, in dp. */
private const val MIN_GRABBABLE_WIDTH = 64
private const val MIN_GRABBABLE_HEIGHT = 16

private const val MAXIMIZED = "maximized"
private const val FLOATING = "floating"

/**
 * The window, written as `x,y,width,height,maximized` or `…,floating`, with `x` and `y` empty when the window had no
 * position. Text in any other shape, such as a newer version could write, reads as no saved window.
 */
private val SavedWindowSetting = Setting<SavedWindow?>(
    name = "window_placement",
    default = null,
    encode = { saved ->
        saved?.run { "${x ?: ""},${y ?: ""},$width,$height,${if (maximized) MAXIMIZED else FLOATING}" }.orEmpty()
    },
    decode = ::decodeSavedWindow,
)

/** The window written in [stored], or null when the text has another shape. */
private fun decodeSavedWindow(stored: String): SavedWindow? {
    val fields = stored.split(",").takeIf { it.size == SAVED_WINDOW_FIELDS } ?: return null
    val x = fields[0].toIntOrNull()
    val y = fields[1].toIntOrNull()
    val width = fields[2].toIntOrNull()?.takeIf { it > 0 }
    val height = fields[3].toIntOrNull()?.takeIf { it > 0 }
    val size = if (width != null && height != null) width to height else null
    val maximized = when (fields[4]) {
        MAXIMIZED -> true
        FLOATING -> false
        else -> null
    }
    if (size == null || maximized == null || (x == null) != (y == null)) return null
    return SavedWindow(x, y, size.first, size.second, maximized)
}

private const val SAVED_WINDOW_FIELDS = 5
