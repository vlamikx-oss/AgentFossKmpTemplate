// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import com.example.agentfoss.core.designsystem.adaptive.NavigationLayout
import com.example.agentfoss.core.designsystem.adaptive.currentNavigationLayout
import com.example.agentfoss.core.designsystem.preview.AgentFossPreview
import com.example.agentfoss.core.designsystem.preview.FormFactorPreviews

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

@FormFactorPreviews
@Composable
internal fun AdaptiveNavigationScaffoldPreview() {
    AgentFossPreview {
        AdaptiveNavigationScaffold(
            navigationItems = {
                PreviewDestinations.forEachIndexed { index, label ->
                    item(
                        selected = index == 0,
                        onClick = {},
                        // The label under the icon names the destination, so the icon doesn't.
                        icon = {
                            Icon(ColorPainter(MaterialTheme.colorScheme.onSurfaceVariant), contentDescription = null)
                        },
                        label = { Text(label) },
                    )
                }
            },
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(PreviewDestinations.first(), style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}

private val PreviewDestinations = listOf("Characters", "Settings")
