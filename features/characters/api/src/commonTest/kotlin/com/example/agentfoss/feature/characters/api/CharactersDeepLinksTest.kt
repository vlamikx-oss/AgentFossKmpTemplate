// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.api

import androidx.navigation3.runtime.NavKey
import com.example.agentfoss.core.navigation.DeepLinkCodec
import kotlin.test.Test
import kotlin.test.assertEquals

class CharactersDeepLinksTest {

    private val codec = DeepLinkCodec(setOf(CharactersNavKeySerializers.provideSerializers()))

    /** One of each key this Feature registers, with the path a link to it has. A key without one fails the last test. */
    private val samples: Map<NavKey, String> = mapOf(
        CharactersKey to "/characters",
        CharacterDetailKey(id = "42") to "/character/42",
    )

    @Test
    fun everyKeyEncodesToItsPublishedPath() {
        samples.forEach { (key, path) -> assertEquals(path, codec.encode(key), "$key") }
    }

    @Test
    fun everyKeyRoundTrips() {
        samples.forEach { (key, path) -> assertEquals(key, codec.decode(path), path) }
    }

    @Test
    fun everyRegisteredKeyHasASample() {
        val sampledNames = samples.values.map { it.removePrefix("/").substringBefore('/') }.toSet()

        assertEquals(codec.keyNames, sampledNames)
    }
}
