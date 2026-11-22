package com.example.agentfoss.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.register
import org.gradle.work.DisableCachingByDefault
import java.io.File
import java.util.Properties

/**
 * Fails with `[AF-RELEASE-01…03]` when the release would ship a wrong version or couldn't be signed (ADR-0022,
 * ADR-0020). It prints every violation it finds, not only the first, so one run lists all the fixes.
 */
@DisableCachingByDefault(because = "It reads a few strings, and a keystore that can appear without any input changing.")
abstract class CheckReleaseTask : DefaultTask() {
    @get:Input
    abstract val versionName: Property<String>

    @get:Input
    abstract val versionCode: Property<String>

    /** The tags the release is built from: `RELEASE_TAG`, the pushed tag in GitHub Actions, or the tags of HEAD. */
    @get:Input
    abstract val tags: ListProperty<String>

    /** The signing variables that aren't set. Their values never reach the task, so no password is an input. */
    @get:Input
    abstract val missingSigningVariables: ListProperty<String>

    @get:Input
    @get:Optional
    abstract val storeFile: Property<String>

    init {
        // A keystore can appear, or a tag be added, without any input changing, so the check always runs.
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun check() {
        val violations = listOfNotNull(
            releaseVersionViolation(versionName.get(), versionCode.get()),
            releaseTagViolation(tags.get(), versionName.get()),
            releaseSigningViolation(
                missingSigningVariables.get(),
                storeFile.orNull,
                storeFile.orNull?.let { File(it).isFile } ?: false,
            ),
        )
        if (violations.isNotEmpty()) throw GradleException(violations.joinToString("\n"))
        logger.lifecycle("Releasing ${versionName.get()} (versionCode ${versionCode.get()}), signed.")
    }
}

/** The version literals in the root `version.properties` (ADR-0022). */
internal fun Project.versionProperties(): Properties {
    val file = isolated.rootProject.projectDirectory.file(VERSION_PROPERTIES)
    val text = providers.fileContents(file).asText.get()
    return Properties().apply { load(text.reader()) }
}

/**
 * Signs the release build type with the keystore the `SIGNING_*` variables name, when all of them are set. Without
 * them the release stays unsigned, which `checkRelease` rejects; local builds and `assembleRelease` don't need them.
 */
internal fun Project.configureReleaseSigning(android: ApplicationExtension) {
    val values = SIGNING_VARIABLES.associateWith(::signingVariable)
    if (values.values.any { it == null }) return
    val (storeFile, storePassword, keyAlias, keyPassword) = SIGNING_VARIABLES.map { checkNotNull(values[it]) }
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
 * `ciRelease` was asked for, the release build waits for the check, so a wrong version never gets as far as R8.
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
    tasks.register("ciRelease") {
        group = "build"
        description = "Checks the release, then builds the signed universal APK and the AAB."
        dependsOn(check, "assembleRelease", "bundleRelease")
    }
    if (gradle.startParameter.taskNames.any { it.substringAfterLast(':') == "ciRelease" }) {
        tasks.named { it == "preReleaseBuild" }.configureEach { dependsOn(check) }
    }
}

/**
 * The tags the release is built from, first found first: `RELEASE_TAG`, the tag a GitHub Actions run was pushed for,
 * or the `v…` tags that point at HEAD. Outside a git checkout there are none.
 */
private fun Project.releaseTags(): Provider<List<String>> {
    val explicit = providers.environmentVariable(RELEASE_TAG_VARIABLE).map { listOf(it) }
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
