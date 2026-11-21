package com.example.agentfoss.feature.settings.domain

import kotlinx.coroutines.flow.Flow

/** Whether the app is light or dark, as the user picked it. */
enum class ThemeSetting {
    /** The system's theme. Where the app can't read it, which is common on Linux, light (ADR-0048). */
    System,
    Light,
    Dark,
}

/** The settings the user picked, kept across restarts. */
interface SettingsRepository {

    /** The theme now, and again each time it changes. [ThemeSetting.System] until the user picks one. */
    fun theme(): Flow<ThemeSetting>

    /** Makes [theme] the theme. A failure is an `AppError`, and the theme stays what it was. */
    suspend fun setTheme(theme: ThemeSetting): Result<Unit>
}
