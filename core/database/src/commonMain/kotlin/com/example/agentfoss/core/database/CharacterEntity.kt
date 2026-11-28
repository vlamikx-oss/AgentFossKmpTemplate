// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A character as the characters Feature last loaded it. Entities live here, not in a Feature's `data` Layer, because
 * [AppDatabase] has to list them.
 */
@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String?,
    /**
     * Where the character is in the whole list, across the pages loaded so far, so the cached list keeps the server's
     * order.
     */
    val position: Int,
)
