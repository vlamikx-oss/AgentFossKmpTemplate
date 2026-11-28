// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.settings.data

import com.example.agentfoss.core.datastore.Setting
import com.example.agentfoss.core.testing.InMemorySettingsFile
import com.example.agentfoss.feature.settings.domain.ThemeSetting
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsRepositoryImplTest {

    private val file = InMemorySettingsFile()

    @Test
    fun theThemeFollowsTheSystemUntilTheUserPicksOne() = runTest {
        val theme = file.withStore { store -> SettingsRepositoryImpl(store).theme().first() }

        assertEquals(ThemeSetting.System, theme)
    }

    @Test
    fun thePickedThemeIsTheThemeRightAway() = runTest {
        file.withStore { store ->
            val repository = SettingsRepositoryImpl(store)

            repository.setTheme(ThemeSetting.Dark).getOrThrow()

            assertEquals(ThemeSetting.Dark, repository.theme().first())
        }
    }

    @Test
    fun eachThemeIsStillPickedAfterARestart() = runTest {
        for (picked in listOf(ThemeSetting.Dark, ThemeSetting.Light, ThemeSetting.System)) {
            file.withStore { store -> SettingsRepositoryImpl(store).setTheme(picked).getOrThrow() }

            val afterRestart = file.withStore { store -> SettingsRepositoryImpl(store).theme().first() }

            assertEquals(picked, afterRestart)
        }
    }

    @Test
    fun aThemeThisVersionDoesNotKnowFollowsTheSystem() = runTest {
        // What a newer version of the app could have written, under the key the file has always used.
        val written = Setting(name = "theme", default = "", encode = { it }, decode = { it })
        file.withStore { store -> store.set(written, "sepia").getOrThrow() }

        val theme = file.withStore { store -> SettingsRepositoryImpl(store).theme().first() }

        assertEquals(ThemeSetting.System, theme)
    }
}
