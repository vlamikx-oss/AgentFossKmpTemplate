// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

@file:OptIn(ExperimentalFlexBoxApi::class)

package com.example.agentfoss.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalFlexBoxApi
import androidx.compose.foundation.layout.FlexAlignItems
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxScope
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.agentfoss.core.designsystem.preview.AgentFossPreview
import com.example.agentfoss.core.designsystem.preview.FormFactorPreviews
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import kotlinx.collections.immutable.persistentListOf

/**
 * Lays [content] out side by side while it fits, and moves what doesn't fit to the next line. A picture and its facts
 * sit next to each other on a wide window and stack on a narrow one, with no breakpoint to pick.
 */
@Composable
fun WrappingRow(
    modifier: Modifier = Modifier,
    spacing: Dp = AgentFossTheme.spacing.medium,
    content: @Composable WrappingRowScope.() -> Unit,
) {
    FlexBox(
        modifier = modifier,
        config = {
            wrap(FlexWrap.Wrap)
            alignItems(FlexAlignItems.Start)
            gap(spacing)
        },
    ) {
        WrappingRowScopeImpl(this).content()
    }
}

/** What a child of [WrappingRow] can ask for. */
@Stable
interface WrappingRowScope {
    /** Takes the rest of the line's width, so text in it wraps only when it has to. */
    fun Modifier.fillRemainingWidth(): Modifier
}

/** A picture and its facts, the way a detail screen shows them: side by side where they fit. */
@FormFactorPreviews
@Composable
internal fun WrappingRowPreview() {
    AgentFossPreview {
        Surface(Modifier.fillMaxSize()) {
            WrappingRow(Modifier.padding(AgentFossTheme.spacing.medium)) {
                Box(Modifier.size(PreviewPictureSize).background(MaterialTheme.colorScheme.surfaceVariant))
                LabeledValues(
                    persistentListOf(
                        LabeledValue("Status", "Alive"),
                        LabeledValue("Species", "Human"),
                        LabeledValue("Origin", "Earth (Replacement Dimension)"),
                    ),
                    modifier = Modifier.fillRemainingWidth(),
                )
            }
        }
    }
}

private val PreviewPictureSize = 160.dp

private class WrappingRowScopeImpl(private val flexBox: FlexBoxScope) : WrappingRowScope {
    override fun Modifier.fillRemainingWidth(): Modifier = with(flexBox) { flex { grow(1f) } }
}
