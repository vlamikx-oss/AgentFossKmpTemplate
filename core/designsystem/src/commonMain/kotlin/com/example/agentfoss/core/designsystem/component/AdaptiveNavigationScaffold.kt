package com.example.agentfoss.core.designsystem.component

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.agentfoss.core.designsystem.adaptive.NavigationLayout
import com.example.agentfoss.core.designsystem.adaptive.currentNavigationLayout

/**
 * The app's top-level navigation around [content]: a bar along the bottom of a narrow window and a rail along the
 * start edge of a wide one ([NavigationLayout]). [navigationItems] adds one `item` per top-level destination.
 */
@Composable
fun AdaptiveNavigationScaffold(
    navigationItems: NavigationSuiteScope.() -> Unit,
    modifier: Modifier = Modifier,
    layout: NavigationLayout = currentNavigationLayout(),
    content: @Composable () -> Unit,
) {
    NavigationSuiteScaffold(
        navigationSuiteItems = navigationItems,
        modifier = modifier,
        layoutType = when (layout) {
            NavigationLayout.Bar -> NavigationSuiteType.NavigationBar
            NavigationLayout.Rail -> NavigationSuiteType.NavigationRail
        },
        content = content,
    )
}
