// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.database

import com.example.agentfoss.core.common.BuildInfo
import com.example.agentfoss.core.testing.TestDispatcherProvider
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DatabaseBindingsTest {

    @Test
    fun theOfflineSampleNeverOpensTheDatabaseFileOfTheLiveApp() = runTest {
        val database = DatabaseBindings.provideAppDatabase(
            buildInfo = BuildInfo(debug = false, offlineSample = true),
            platformBuilder = { error("The offline sample opened the database file, where the live app's cache is.") },
            dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler)),
        )
        val cached = RemoteKeyEntity("items", nextPage = 2)

        database.remoteKeyDao().upsert(cached)

        assertEquals(cached, database.remoteKeyDao().remoteKey("items"))
        database.close()
    }
}
