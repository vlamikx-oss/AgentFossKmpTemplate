// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.settings.domain

/** Whether the app is light or dark, as the user picked it. */
enum class ThemeSetting {
    /** The system's theme. Where the app can't read it, which is common on Linux, light (ADR-0048). */
    System,
    Light,
    Dark,
}
