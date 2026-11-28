package com.example.agentfoss.buildlogic

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PackagingJdkTest {
    private val root = createTempDirectory("packaging-jdk").toFile()

    @AfterTest
    fun deleteJdks() {
        root.deleteRecursively()
    }

    @Test
    fun `takes the JDK that runs Gradle when it can package`() {
        val gradleJdk = jdk("temurin-25", version = "25.0.5", jpackage = true)
        val javaHome = jdk("other-25", version = "25.0.1", jpackage = true)

        assertEquals(gradleJdk, choosePackagingJdk(listOf(gradleJdk, javaHome), minimumVersion = 25))
    }

    @Test
    fun `skips a runtime without jpackage, such as Android Studio's JetBrains Runtime`() {
        val jbr = jdk("jbr-25", version = "25.0.4", jpackage = false)
        val javaHome = jdk("temurin-25", version = "25.0.5", jpackage = true)

        assertEquals(javaHome, choosePackagingJdk(listOf(jbr, javaHome), minimumVersion = 25))
    }

    @Test
    fun `skips a JDK older than the bytecode target`() {
        val old = jdk("temurin-21", version = "21.0.9", jpackage = true)
        val newer = jdk("temurin-27", version = "27.0.1", jpackage = true)

        assertEquals(newer, choosePackagingJdk(listOf(old, newer), minimumVersion = 25))
    }

    @Test
    fun `finds none when no candidate can package`() {
        val jbr = jdk("jbr-25", version = "25.0.4", jpackage = false)

        assertNull(choosePackagingJdk(listOf(jbr, File(root, "missing")), minimumVersion = 25))
    }

    /** A JDK folder as far as the choice looks: its `release` file and, when it has one, `bin/jpackage`. */
    private fun jdk(name: String, version: String, jpackage: Boolean): File {
        val home = File(root, name)
        File(home, "bin").mkdirs()
        File(home, "release").writeText("IMPLEMENTOR=\"Someone\"\nJAVA_VERSION=\"$version\"\n")
        if (jpackage) File(home, "bin/jpackage").writeText("")
        return home
    }
}
