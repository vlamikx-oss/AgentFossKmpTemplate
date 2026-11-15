package com.example.agentfoss.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/** Moves between screens by changing the back stack. */
class Navigator(private val backStack: NavBackStack<NavKey>) {

    /** Opens [key] on top of the current screen. */
    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    /** Closes the current screen. The first screen stays: leaving it is the platform's job. */
    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /** Makes [key] the only screen. */
    fun replaceRoot(key: NavKey) {
        // The back stack must never be seen empty, so the first entry is replaced rather than removed.
        backStack[0] = key
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
