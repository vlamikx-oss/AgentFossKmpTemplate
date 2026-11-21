@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.example.agentfoss.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Style
import androidx.compose.foundation.style.animate
import androidx.compose.foundation.style.focused
import androidx.compose.foundation.style.hovered
import androidx.compose.foundation.style.pressed
import androidx.compose.foundation.style.rememberUpdatedStyleState
import androidx.compose.foundation.style.styleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * A clickable area, such as a list row, that shows Material's state layers: a tint while hovered by a mouse, focused
 * by a keyboard or pressed, plus the ripple of a touch. Put the row's content in [content] with a transparent
 * background, so the tint shows through.
 */
@Composable
fun ClickableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val styleState = rememberUpdatedStyleState(interactionSource) { it.isEnabled = enabled }
    val style = stateLayerStyle(MaterialTheme.colorScheme.onSurface)
    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                onClick = onClick,
            )
            .styleable(styleState, style),
    ) {
        content()
    }
}

/** Material's state layer opacities, as a style over [content] colour. */
private fun stateLayerStyle(content: Color): Style = Style {
    background(Color.Transparent)
    hovered { animate { background(content.copy(alpha = HOVERED_ALPHA)) } }
    focused { animate { background(content.copy(alpha = FOCUSED_ALPHA)) } }
    pressed { animate { background(content.copy(alpha = PRESSED_ALPHA)) } }
}

private const val HOVERED_ALPHA = 0.08f
private const val FOCUSED_ALPHA = 0.10f
private const val PRESSED_ALPHA = 0.10f
