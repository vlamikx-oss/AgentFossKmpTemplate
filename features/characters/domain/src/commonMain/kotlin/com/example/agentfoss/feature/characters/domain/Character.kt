// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.domain

/** A character of the show. */
data class Character(
    val id: String,
    val name: String,
    /** Where the character's picture is, or `null` when there is none. */
    val imageUrl: String?,
)
