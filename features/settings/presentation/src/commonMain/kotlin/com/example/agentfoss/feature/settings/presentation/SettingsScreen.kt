// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.settings.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.agentfoss.core.designsystem.component.ScreenScaffold
import com.example.agentfoss.core.designsystem.preview.AgentFossPreview
import com.example.agentfoss.core.designsystem.preview.FormFactorPreviews
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.feature.settings.domain.ThemeSetting
import com.example.agentfoss.feature.settings.presentation.generated.resources.Res
import com.example.agentfoss.feature.settings.presentation.generated.resources.settings_theme
import com.example.agentfoss.feature.settings.presentation.generated.resources.settings_title
import com.example.agentfoss.feature.settings.presentation.generated.resources.theme_dark
import com.example.agentfoss.feature.settings.presentation.generated.resources.theme_light
import com.example.agentfoss.feature.settings.presentation.generated.resources.theme_system
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The settings: for now, the theme, picked from light, dark and the system's. */
// `TopAppBar` is experimental in Material 3. Every opt-in is allowed where an API needs it (ADR-0014).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(state: SettingsState, onEvent: (SettingsEvent) -> Unit, modifier: Modifier = Modifier) {
    ScreenScaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(Res.string.settings_title)) }) },
    ) { contentPadding ->
        Column(modifier = Modifier.padding(contentPadding).verticalScroll(rememberScrollState())) {
            Text(
                text = stringResource(Res.string.settings_theme),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(horizontal = AgentFossTheme.spacing.medium, vertical = AgentFossTheme.spacing.small)
                    .semantics { heading() },
            )
            // One group, so a screen reader says which of the three is picked.
            Column(modifier = Modifier.selectableGroup()) {
                ThemeSetting.entries.forEach { theme ->
                    ThemeOption(
                        label = theme.label,
                        selected = theme == state.theme,
                        onClick = { onEvent(SettingsEvent.ThemePicked(theme)) },
                    )
                }
            }
        }
    }
}

/** One theme to pick: the whole row is the target, and the radio button only shows whether it is picked. */
@Composable
private fun ThemeOption(label: StringResource, selected: Boolean, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(label)) },
        leadingContent = { RadioButton(selected = selected, onClick = null) },
        modifier = Modifier.fillMaxWidth().selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    )
}

@FormFactorPreviews
@Composable
internal fun SettingsScreenPreview() {
    AgentFossPreview {
        SettingsScreen(state = SettingsState(theme = ThemeSetting.System), onEvent = {})
    }
}

private val ThemeSetting.label: StringResource
    get() = when (this) {
        ThemeSetting.System -> Res.string.theme_system
        ThemeSetting.Light -> Res.string.theme_light
        ThemeSetting.Dark -> Res.string.theme_dark
    }
