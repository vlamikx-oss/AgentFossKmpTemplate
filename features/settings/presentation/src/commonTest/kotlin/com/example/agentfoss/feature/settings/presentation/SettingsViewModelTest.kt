// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.settings.presentation

import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.testing.runViewModelTest
import com.example.agentfoss.core.testing.test
import com.example.agentfoss.feature.settings.domain.SettingsRepository
import com.example.agentfoss.feature.settings.domain.ThemeSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsViewModelTest {

    @Test
    fun showsTheThemeTheUserPickedBefore() = runViewModelTest {
        val viewModel = SettingsViewModel(FakeSettingsRepository(ThemeSetting.Dark))

        viewModel.test {
            assertEquals(SettingsState(theme = null), awaitState())
            assertEquals(SettingsState(theme = ThemeSetting.Dark), awaitState())
        }
    }

    @Test
    fun pickingAThemeMakesItTheTheme() = runViewModelTest {
        val repository = FakeSettingsRepository(ThemeSetting.System)
        val viewModel = SettingsViewModel(repository)

        viewModel.test {
            awaitState()
            awaitState()

            viewModel.onEvent(SettingsEvent.ThemePicked(ThemeSetting.Light))

            assertEquals(SettingsState(theme = ThemeSetting.Light), awaitState())
        }
        assertEquals(ThemeSetting.Light, repository.theme.value)
    }

    @Test
    fun keepsShowingTheThemeThatIsKeptWhenPickingOneFails() = runViewModelTest {
        val repository = FakeSettingsRepository(ThemeSetting.System, failure = AppError.Unknown())
        val viewModel = SettingsViewModel(repository)

        viewModel.test {
            awaitState()
            awaitState()

            viewModel.onEvent(SettingsEvent.ThemePicked(ThemeSetting.Dark))
        }
        assertEquals(SettingsState(theme = ThemeSetting.System), viewModel.state.value)
    }
}

/** Keeps the theme in memory. With [failure], picking a theme fails and changes nothing. */
private class FakeSettingsRepository(initial: ThemeSetting, private val failure: Throwable? = null) :
    SettingsRepository {

    val theme = MutableStateFlow(initial)

    override fun theme(): Flow<ThemeSetting> = theme

    override suspend fun setTheme(theme: ThemeSetting): Result<Unit> {
        if (failure != null) return Result.failure(failure)
        this.theme.value = theme
        return Result.success(Unit)
    }
}
