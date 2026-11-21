package com.example.agentfoss.core.designsystem.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Where the app's top-level navigation goes. */
enum class NavigationLayout {
    /** A bar along the bottom, for a narrow window. */
    Bar,

    /** A rail along the start edge, for a window at least [MinRailWidth] wide. */
    Rail,
}

/**
 * The narrowest window that gets a rail: Material's medium width, which an unfolded foldable, a tablet and most
 * desktop windows have. It matches where the list-detail scene starts showing two panes.
 */
val MinRailWidth: Dp = 600.dp

/** The [NavigationLayout] for a window [windowWidth] wide. */
fun navigationLayoutFor(windowWidth: Dp): NavigationLayout =
    if (windowWidth >= MinRailWidth) NavigationLayout.Rail else NavigationLayout.Bar

/** The [NavigationLayout] for the current window. It changes as the window is resized, folded or rotated. */
@Composable
fun currentNavigationLayout(): NavigationLayout {
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return navigationLayoutFor(windowWidth)
}
