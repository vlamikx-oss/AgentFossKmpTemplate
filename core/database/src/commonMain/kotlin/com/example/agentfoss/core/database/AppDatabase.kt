// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.database

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter

/**
 * The app's one database. Repositories read it to work offline (ADR-0007).
 *
 * Changing an entity changes the schema: raise `version` in `@Database` and add a migration, or users lose what is stored.
 * sample:begin
 *
 * - Version 2 adds `remote_keys`, for the paged characters list (ADR-0054).
 * - Version 3 adds `character_details` and `episodes`, so a character's detail shows offline.
 * sample:end
 */
@Database(
    entities = [
        RemoteKeyEntity::class,
        // sample:begin
        CharacterEntity::class,
        CharacterDetailEntity::class,
        EpisodeEntity::class,
        // sample:end
    ],
    // sample:begin
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
    // sample:end
    // sample:else version = 1,
)
// A DAO may return a Paging `PagingSource`.
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun remoteKeyDao(): RemoteKeyDao
    // sample:begin

    abstract fun characterDao(): CharacterDao

    abstract fun characterDetailDao(): CharacterDetailDao

    abstract fun episodeDao(): EpisodeDao
    // sample:end
}

/** Room generates the `actual` for each target. It creates the database without reflection. */
@Suppress("KotlinNoActualForExpect")
internal expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/** The database file's name. Each platform decides which folder it is in. */
internal const val DATABASE_FILE_NAME = "agentfoss.db"
