package com.example.agentfoss.core.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.agentfoss.core.common.DispatcherProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

/**
 * Gives the dependency graph one [AppDatabase] and its DAOs. The builder comes from `PlatformDatabaseBindings`,
 * which only decides where the file lives.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object DatabaseBindings {

    @Provides
    @SingleIn(AppScope::class)
    fun provideAppDatabase(builder: RoomDatabase.Builder<AppDatabase>, dispatchers: DispatcherProvider): AppDatabase =
        builder.buildAppDatabase(dispatchers)

    @Provides
    fun provideCharacterDao(database: AppDatabase): CharacterDao = database.characterDao()
}

/**
 * An empty database that lives in memory and is gone once closed. For tests: it is set up like the app's own, so a
 * repository test runs against the real queries. Close it at the end of the test.
 */
fun inMemoryAppDatabase(dispatchers: DispatcherProvider): AppDatabase =
    Room.inMemoryDatabaseBuilder(AppDatabaseConstructor::initialize).buildAppDatabase(dispatchers)

/** What every platform shares: the bundled SQLite (ADR-0007), and queries on the I/O dispatcher. */
internal fun RoomDatabase.Builder<AppDatabase>.buildAppDatabase(dispatchers: DispatcherProvider): AppDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(dispatchers.io)
        .build()
