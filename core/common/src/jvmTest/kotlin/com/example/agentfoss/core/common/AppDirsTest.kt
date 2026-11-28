// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.common

import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class AppDirsTest {

    @Test
    fun `on Linux the XDG variables decide where the folders are`() {
        val dirs = AppDirs.resolve(
            folderName = "agentfoss",
            env = mapOf(
                "XDG_DATA_HOME" to "/xdg/data",
                "XDG_CONFIG_HOME" to "/xdg/config",
                "XDG_CACHE_HOME" to "/xdg/cache",
            )::get,
            systemProperty = mapOf("os.name" to "Linux", "user.home" to "/home/ada")::get,
        )

        assertEquals(Path.of("/xdg/data/agentfoss"), dirs.data)
        assertEquals(Path.of("/xdg/config/agentfoss"), dirs.config)
        assertEquals(Path.of("/xdg/cache/agentfoss"), dirs.cache)
    }

    @Test
    fun `on Linux without the XDG variables the folders are the XDG defaults under the home folder`() {
        val dirs = AppDirs.resolve(
            folderName = "agentfoss",
            env = emptyMap<String, String>()::get,
            systemProperty = mapOf("os.name" to "Linux", "user.home" to "/home/ada")::get,
        )

        assertEquals(Path.of("/home/ada/.local/share/agentfoss"), dirs.data)
        assertEquals(Path.of("/home/ada/.config/agentfoss"), dirs.config)
        assertEquals(Path.of("/home/ada/.cache/agentfoss"), dirs.cache)
    }

    @Test
    fun `on Linux an XDG variable that is empty or not an absolute path is ignored`() {
        val dirs = AppDirs.resolve(
            folderName = "agentfoss",
            env = mapOf(
                "XDG_DATA_HOME" to "",
                "XDG_CONFIG_HOME" to "relative/config",
                "XDG_CACHE_HOME" to "/xdg/cache",
            )::get,
            systemProperty = mapOf("os.name" to "Linux", "user.home" to "/home/ada")::get,
        )

        assertEquals(Path.of("/home/ada/.local/share/agentfoss"), dirs.data)
        assertEquals(Path.of("/home/ada/.config/agentfoss"), dirs.config)
        assertEquals(Path.of("/xdg/cache/agentfoss"), dirs.cache)
    }

    @Test
    fun `on Windows data and config are under the roaming app-data folder and the cache under the local one`() {
        val dirs = AppDirs.resolve(
            folderName = "agentfoss",
            env = mapOf(
                "APPDATA" to "C:\\Users\\ada\\AppData\\Roaming",
                "LOCALAPPDATA" to "C:\\Users\\ada\\AppData\\Local",
            )::get,
            systemProperty = mapOf("os.name" to "Windows 11", "user.home" to "C:\\Users\\ada")::get,
        )

        assertEquals(Path.of("C:\\Users\\ada\\AppData\\Roaming", "agentfoss", "data"), dirs.data)
        assertEquals(Path.of("C:\\Users\\ada\\AppData\\Roaming", "agentfoss", "config"), dirs.config)
        assertEquals(Path.of("C:\\Users\\ada\\AppData\\Local", "agentfoss", "cache"), dirs.cache)
    }

    @Test
    fun `on Windows without the app-data variables the folders are under AppData in the home folder`() {
        val dirs = AppDirs.resolve(
            folderName = "agentfoss",
            env = emptyMap<String, String>()::get,
            systemProperty = mapOf("os.name" to "Windows 11", "user.home" to "C:\\Users\\ada")::get,
        )

        assertEquals(Path.of("C:\\Users\\ada", "AppData", "Roaming", "agentfoss", "data"), dirs.data)
        assertEquals(Path.of("C:\\Users\\ada", "AppData", "Roaming", "agentfoss", "config"), dirs.config)
        assertEquals(Path.of("C:\\Users\\ada", "AppData", "Local", "agentfoss", "cache"), dirs.cache)
    }

    @Test
    fun `on Windows an empty app-data variable is ignored`() {
        val dirs = AppDirs.resolve(
            folderName = "agentfoss",
            env = mapOf("APPDATA" to "", "LOCALAPPDATA" to "")::get,
            systemProperty = mapOf("os.name" to "Windows 11", "user.home" to "C:\\Users\\ada")::get,
        )

        assertEquals(Path.of("C:\\Users\\ada", "AppData", "Roaming", "agentfoss", "data"), dirs.data)
        assertEquals(Path.of("C:\\Users\\ada", "AppData", "Local", "agentfoss", "cache"), dirs.cache)
    }

    @Test
    fun `on macOS data and config are under Application Support and the cache under Caches`() {
        val dirs = AppDirs.resolve(
            folderName = "agentfoss",
            env = emptyMap<String, String>()::get,
            systemProperty = mapOf("os.name" to "Mac OS X", "user.home" to "/Users/ada")::get,
        )

        assertEquals(Path.of("/Users/ada/Library/Application Support/agentfoss/data"), dirs.data)
        assertEquals(Path.of("/Users/ada/Library/Application Support/agentfoss/config"), dirs.config)
        assertEquals(Path.of("/Users/ada/Library/Caches/agentfoss"), dirs.cache)
    }
}
