// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.database

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.example.agentfoss.core.common.AppDirs
import com.example.agentfoss.core.testing.TestDispatcherProvider
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createTempDirectory
import kotlin.io.path.deleteRecursively
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The sample's schema versions: what an older version of the app cached survives the update (ADR-0007). */
class DatabaseMigrationsTest {

    private val home: Path = createTempDirectory("agentfoss-home")

    private val appDirs = AppDirs.resolve(
        folderName = "agentfoss",
        env = mapOf("XDG_DATA_HOME" to home.resolve("share").toString())::get,
        systemProperty = mapOf("os.name" to "Linux", "user.home" to home.toString())::get,
    )

    private val rick = CharacterEntity("1", "Rick Sanchez", imageUrl = null, position = 0)

    @AfterTest
    @OptIn(ExperimentalPathApi::class)
    fun deleteHome() {
        home.deleteRecursively()
    }

    @Test
    fun `the characters and the next page cached by version 2 are still there after the update to version 3`() =
        runTest {
            migrations().createDatabase(version = 2).run {
                execSQL("INSERT INTO characters (id, name, imageUrl, position) VALUES ('1', 'Rick Sanchez', NULL, 0)")
                execSQL("INSERT INTO remote_keys (label, nextPage) VALUES ('characters', 2)")
                close()
            }

            val updated = openDatabase()

            assertEquals(listOf(rick), updated.characterDao().characters())
            assertEquals(2, updated.remoteKeyDao().remoteKey("characters")?.nextPage)
            assertNull(updated.characterDetailDao().detail("1"), "Version 2 cached no character's detail.")
            updated.close()
        }

    @Test
    fun `the characters cached by version 1 are still there after the update to version 2`() = runTest {
        migrations().createDatabase(version = 1).run {
            execSQL("INSERT INTO characters (id, name, imageUrl, position) VALUES ('1', 'Rick Sanchez', NULL, 0)")
            close()
        }

        val updated = openDatabase()

        assertEquals(listOf(rick), updated.characterDao().characters())
        assertNull(updated.remoteKeyDao().remoteKey("characters"), "Version 1 knew nothing about the next page.")
        updated.close()
    }

    /** Builds the database file at an older schema version, from the exported schemas, where the app opens it. */
    private fun migrations() = MigrationTestHelper(
        schemaDirectoryPath = Path("schemas"),
        databasePath = appDirs.data.resolve(DATABASE_FILE_NAME).also { it.parent.createDirectories() },
        driver = BundledSQLiteDriver(),
        databaseClass = AppDatabase::class,
        databaseFactory = AppDatabaseConstructor::initialize,
    )

    /** Opens the database the way the desktop app does. */
    private fun TestScope.openDatabase(): AppDatabase = PlatformDatabaseBindings.platformDatabaseBuilder(appDirs)
        .buildAppDatabase(TestDispatcherProvider(StandardTestDispatcher(testScheduler)))
}
