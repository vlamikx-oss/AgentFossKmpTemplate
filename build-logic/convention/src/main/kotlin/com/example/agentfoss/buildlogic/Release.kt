package com.example.agentfoss.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Exec
import org.gradle.kotlin.dsl.register
import java.util.Properties

private const val CI_RELEASE = "ciRelease"

/** The version literals in the root `version.properties` (ADR-0022). */
internal fun Project.versionProperties(): Properties {
    val file = isolated.rootProject.projectDirectory.file(VERSION_PROPERTIES)
    val text = providers.fileContents(file).asText.get()
    return Properties().apply { load(text.reader()) }
}

/**
 * Signs the release build type with the keystore the `SIGNING_*` variables name, when all of them are set. Without
 * them the release stays unsigned, which `checkRelease` rejects; local builds and `assembleRelease` don't need them.
 * Only environment variables are read, so no secret is ever written into `gradle.properties`.
 */
internal fun Project.configureReleaseSigning(android: ApplicationExtension) {
    val values = SIGNING_VARIABLES.map(::signingVariable)
    if (values.any { it == null }) return
    val (storeFile, storePassword, keyAlias, keyPassword) = values.map(::checkNotNull)
    val release = android.signingConfigs.create("release") {
        this.storeFile = file(storeFile)
        this.storePassword = storePassword
        this.keyAlias = keyAlias
        this.keyPassword = keyPassword
    }
    android.buildTypes.getByName("release").signingConfig = release
}

private fun Project.signingVariable(name: String): String? =
    providers.environmentVariable(name).orNull?.takeIf(String::isNotBlank)

/**
 * Registers `checkRelease` and `ciRelease`, which runs it and then builds the signed universal APK and the AAB. When
 * `ciRelease` was asked for, the release build waits for the check, so a wrong version never gets as far as R8. With
 * `-Pagentfoss.reproducible=true`, `ciRelease` also builds the APK a second time and compares the two (ADR-0034).
 */
internal fun Project.registerCiRelease(versionName: String, versionCode: String) {
    val check = tasks.register<CheckReleaseTask>("checkRelease") {
        group = "verification"
        description = "Checks the version literals, the release tag and the signing variables of a release."
        this.versionName.set(versionName)
        this.versionCode.set(versionCode)
        tags.set(releaseTags())
        missingSigningVariables.set(SIGNING_VARIABLES.filter { signingVariable(it) == null })
        signingVariable(SIGNING_STORE_FILE)?.let { storeFile.set(file(it).absolutePath) }
    }
    val ciRelease = tasks.register(CI_RELEASE) {
        group = "build"
        description = "Checks the release, then builds the signed universal APK and the AAB."
        dependsOn(check, "assembleRelease", "bundleRelease")
    }
    if (reproducibleBuild) {
        val compare = tasks.register<Exec>("checkReproducibleRelease") {
            group = "verification"
            description = "Builds the release APK again in a copy of the source tree and compares the two."
            dependsOn("assembleRelease")
            val script = isolated.rootProject.projectDirectory.file("scripts/ci/reproducible-compare.sh").asFile
            val apk = layout.buildDirectory.file("outputs/apk/release/android-release.apk").get().asFile
            commandLine(script.absolutePath, apk.absolutePath)
        }
        ciRelease.configure { dependsOn(compare) }
    }
    if (runsTask(CI_RELEASE)) {
        tasks.named { it == "preReleaseBuild" }.configureEach { dependsOn(check) }
    }
}

/**
 * The tags the release is built from, first found first: `RELEASE_TAG`, the tag a GitHub Actions run was pushed for,
 * or the `v…` tags that point at HEAD. Outside a git checkout there are none.
 */
private fun Project.releaseTags(): Provider<List<String>> {
    val explicit = providers.environmentVariable(RELEASE_TAG_VARIABLE).filter(String::isNotBlank).map { listOf(it) }
    val pushed = providers.environmentVariable("GITHUB_REF_TYPE")
        .filter { it == "tag" }
        .flatMap { providers.environmentVariable("GITHUB_REF_NAME") }
        .map { listOf(it) }
    val ofHead = providers.exec {
        commandLine("git", "tag", "--points-at", "HEAD")
        workingDir = isolated.rootProject.projectDirectory.asFile
        isIgnoreExitValue = true
    }.standardOutput.asText.map { output -> output.lines().map(String::trim).filter { it.startsWith("v") } }
    return explicit.orElse(pushed).orElse(ofHead)
}
