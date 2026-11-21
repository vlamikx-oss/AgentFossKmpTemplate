package com.example.agentfoss.feature.characters.presentation

import com.example.agentfoss.core.designsystem.preview.FormFactor
import com.example.agentfoss.core.designsystem.preview.FormFactorMatrix
import com.example.agentfoss.core.testing.screenshot.ScreenshotTest
import com.example.agentfoss.core.testing.screenshot.captureFormFactors
import kotlin.test.Test

/**
 * The characters screens in every window of the form-factor matrix, and their failures on a phone: light, dark and
 * at font scale 2.0, where a long message has the least room.
 */
class CharactersScreenshotTest : ScreenshotTest() {

    @Test
    fun charactersScreen() = captureFormFactors("CharactersScreen") { CharactersScreenPreview() }

    @Test
    fun charactersScreenFailed() = captureFormFactors("CharactersScreenFailed", PhoneVariants) {
        CharactersScreenFailedPreview()
    }

    @Test
    fun characterDetailScreen() = captureFormFactors("CharacterDetailScreen") { CharacterDetailScreenPreview() }

    @Test
    fun characterDetailEpisodesFailed() = captureFormFactors("CharacterDetailEpisodesFailed", PhoneVariants) {
        CharacterDetailEpisodesFailedPreview()
    }
}

private val PhoneVariants = FormFactorMatrix.filter { it.formFactor == FormFactor.Phone }
