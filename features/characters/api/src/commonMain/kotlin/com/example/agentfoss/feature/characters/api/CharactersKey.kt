// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.api

import androidx.navigation3.runtime.NavKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/** The list of characters. Deep link: `/characters`. */
@Serializable
@SerialName("characters")
data object CharactersKey : NavKey

/**
 * One character's detail and its episodes. [id] is the character's id, as the API gives it. Deep link:
 * `/character/{id}`. The serial names are the links' paths, so renaming one breaks the links already shared.
 */
@Serializable
@SerialName("character")
data class CharacterDetailKey(val id: String) : NavKey

/** Registers this Feature's keys. A key that is missing here crashes the desktop app when it's opened. */
@ContributesTo(AppScope::class)
@BindingContainer
object CharactersNavKeySerializers {
    @Provides
    @IntoSet
    fun provideSerializers(): SerializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(CharactersKey::class, CharactersKey.serializer())
            subclass(CharacterDetailKey::class, CharacterDetailKey.serializer())
        }
    }
}
