package com.example.agentfoss.core.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.agentfoss.core.resources.generated.resources.Res
import com.example.agentfoss.core.resources.generated.resources.arrow_back
import com.example.agentfoss.core.resources.generated.resources.navigate_back
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The arrow at the start of a top bar that leaves the screen. Desktop has no system back gesture or button, so a
 * screen the user can leave needs it there.
 */
@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(painterResource(Res.drawable.arrow_back), contentDescription = stringResource(Res.string.navigate_back))
    }
}
