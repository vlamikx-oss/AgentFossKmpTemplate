package com.example.agentfoss.feature.settings.data

import com.example.agentfoss.core.datastore.Setting
import com.example.agentfoss.core.datastore.SettingsStore
import com.example.agentfoss.feature.settings.domain.SettingsRepository
import com.example.agentfoss.feature.settings.domain.ThemeSetting
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow

/** Keeps the settings in the app's settings file, through [store]. */
@ContributesBinding(AppScope::class)
@Inject
internal class SettingsRepositoryImpl(private val store: SettingsStore) : SettingsRepository {

    override fun theme(): Flow<ThemeSetting> = store.value(Theme)

    override suspend fun setTheme(theme: ThemeSetting): Result<Unit> = store.set(Theme, theme)
}

/**
 * The theme, under its own stored names rather than the enum's, so renaming a constant can't lose what users picked.
 * A name this version doesn't know, written by a newer one, follows the system.
 */
private val Theme = Setting(
    name = "theme",
    default = ThemeSetting.System,
    encode = { theme ->
        when (theme) {
            ThemeSetting.System -> "system"
            ThemeSetting.Light -> "light"
            ThemeSetting.Dark -> "dark"
        }
    },
    decode = { stored ->
        when (stored) {
            "system" -> ThemeSetting.System
            "light" -> ThemeSetting.Light
            "dark" -> ThemeSetting.Dark
            else -> null
        }
    },
)
