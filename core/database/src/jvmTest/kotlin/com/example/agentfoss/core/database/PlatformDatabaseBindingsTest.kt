package com.example.agentfoss.core.database

import com.example.agentfoss.core.common.AppDirs
import com.example.agentfoss.core.testing.TestDispatcherProvider
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.io.path.deleteRecursively
import kotlin.io.path.exists
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformDatabaseBindingsTest {

    private val home: Path = createTempDirectory("agentfoss-home")

    // On Linux `AppDirs.resolve` gives `$XDG_DATA_HOME/agentfoss` for the data folder. None of the folders exist yet.
    private val appDirs = AppDirs.resolve(
        folderName = "agentfoss",
        env = mapOf("XDG_DATA_HOME" to home.resolve("share").toString())::get,
        systemProperty = mapOf("os.name" to "Linux", "user.home" to home.toString())::get,
    )

    @AfterTest
    @OptIn(kotlin.io.path.ExperimentalPathApi::class)
    fun deleteHome() {
        home.deleteRecursively()
    }

    @Test
    fun `on desktop the database file is in the per-user data folder, which it creates`() = runTest {
        val database = PlatformDatabaseBindings.platformDatabaseBuilder(appDirs)
            .buildAppDatabase(TestDispatcherProvider(StandardTestDispatcher(testScheduler)))

        database.characterDao().replaceAll(listOf(CharacterEntity("1", "Rick Sanchez", imageUrl = null, position = 0)))
        database.close()

        val file = home.resolve("share/agentfoss/agentfoss.db")
        assertTrue(file.exists(), "No database file at $file.")
    }

    @Test
    fun `on desktop the cached characters are still there when the app opens the database again`() = runTest {
        val dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler))
        val cached = listOf(CharacterEntity("1", "Rick Sanchez", imageUrl = null, position = 0))
        PlatformDatabaseBindings.platformDatabaseBuilder(appDirs).buildAppDatabase(dispatchers).run {
            characterDao().replaceAll(cached)
            close()
        }

        val reopened = PlatformDatabaseBindings.platformDatabaseBuilder(appDirs).buildAppDatabase(dispatchers)

        assertEquals(cached, reopened.characterDao().characters())
        reopened.close()
    }
}
