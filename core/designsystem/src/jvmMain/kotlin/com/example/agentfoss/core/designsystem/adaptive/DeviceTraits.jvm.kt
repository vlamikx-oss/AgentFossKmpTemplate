// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.designsystem.adaptive

import androidx.compose.runtime.Composable

/**
 * A desktop computer: a mouse or trackpad and a hardware keyboard. Compose Multiplatform 1.12.2 declares `mediaQuery`
 * on desktop but doesn't implement it, so these are fixed (ADR-0014).
 */
internal val DesktopDeviceTraits = DeviceTraits(PointerPrecision.Fine, KeyboardKind.Physical, Posture.Flat)

@Composable
actual fun rememberDeviceTraits(): DeviceTraits = DesktopDeviceTraits
