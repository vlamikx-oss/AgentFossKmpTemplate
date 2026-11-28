// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.buildlogic

import java.io.File

/**
 * Gives a throwaway TestKit project the repository's version catalog, which Gradle loads from
 * `gradle/libs.versions.toml` as `libs`. The convention plugins read their tools' versions from it.
 */
internal fun copyVersionCatalogInto(projectDir: File) {
    val catalog =
        File(checkNotNull(System.getProperty("agentfoss.versionCatalog")) { "Run through Gradle's test task." })
    catalog.copyTo(File(projectDir, "gradle/libs.versions.toml"))
}
