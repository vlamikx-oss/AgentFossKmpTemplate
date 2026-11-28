// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.ui

import androidx.compose.ui.platform.ClipEntry

/** A clipboard entry holding [text], for `LocalClipboard`. Each platform builds it from its own clipboard type. */
expect fun plainTextClipEntry(text: String): ClipEntry
