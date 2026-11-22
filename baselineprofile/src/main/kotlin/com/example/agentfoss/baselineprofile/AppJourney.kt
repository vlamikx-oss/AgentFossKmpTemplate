package com.example.agentfoss.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until

/** The release app's id. The profiles are generated against the release build, without the debug suffix. */
internal const val APP_PACKAGE = "com.example.agentfoss"

/** How long to wait for the app to show something, such as the first page of characters from the network. */
private const val TIMEOUT_MS = 15_000L

/** The first character of the sample API, live or offline. Its name is data, so it reads the same in every language. */
private const val FIRST_CHARACTER = "Rick Sanchez"

/** How many times the list is flung down, each loading more characters. */
private const val FLINGS = 3

/** The share of the screen width kept clear at the list's edges, so a fling starts inside the list: one fifth. */
private const val GESTURE_MARGIN_FRACTION = 5

/** Starts the app from the home screen and waits for the characters list. */
internal fun MacrobenchmarkScope.startAndWaitForCharacters() {
    pressHome()
    startActivityAndWait()
    waitForFirstCharacter()
}

/**
 * What a user does first: opens a character, goes back, and scrolls the list, which loads the next page. Each step
 * runs code from the KMP library modules (navigation, Paging, Room, Apollo, the design system), so the profile covers
 * more than the app's own module.
 */
internal fun MacrobenchmarkScope.browseCharacters() {
    device.findObject(By.text(FIRST_CHARACTER))?.let { character ->
        character.click()
        device.waitForIdle()
        device.pressBack()
        waitForFirstCharacter()
    }
    device.findObject(By.scrollable(true))?.let { list ->
        list.setGestureMargin(device.displayWidth / GESTURE_MARGIN_FRACTION)
        repeat(FLINGS) {
            list.fling(Direction.DOWN)
            device.waitForIdle()
        }
    }
}

private fun MacrobenchmarkScope.waitForFirstCharacter() {
    device.wait(Until.hasObject(By.text(FIRST_CHARACTER)), TIMEOUT_MS)
}
