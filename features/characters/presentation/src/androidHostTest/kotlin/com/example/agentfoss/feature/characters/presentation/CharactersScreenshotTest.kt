// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import com.example.agentfoss.core.testing.screenshot.ScreenshotTest
import com.example.agentfoss.core.testing.screenshot.captureFormFactors
import kotlin.test.Test

/** The characters screens, loaded and failed, in every window of the form-factor matrix. */
class CharactersScreenshotTest : ScreenshotTest() {

    @Test
    fun charactersScreen() = captureFormFactors("CharactersScreen") { CharactersScreenPreview() }

    @Test
    fun charactersScreenFailed() = captureFormFactors("CharactersScreenFailed") { CharactersScreenFailedPreview() }

    @Test
    fun characterDetailScreen() = captureFormFactors("CharacterDetailScreen") { CharacterDetailScreenPreview() }

    @Test
    fun characterDetailEpisodesFailed() = captureFormFactors("CharacterDetailEpisodesFailed") {
        CharacterDetailEpisodesFailedPreview()
    }
}
