package com.example.agentfoss.app.shared

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The packaged app's smoke test exits from [AfterFirstFrame], so it must wait for frames and run once. Whether a real
 * window draws is up to `scripts/ci/desktop-smoke.sh`, on the packaged app.
 */
@OptIn(ExperimentalTestApi::class)
class AfterFirstFrameTest {

    @Test
    fun waitsForTheFirstFramesThenRunsOnce() = runComposeUiTest {
        mainClock.autoAdvance = false
        var runs = 0
        setContent { AfterFirstFrame { runs++ } }
        waitForIdle()
        assertEquals(0, runs, "ran before any frame")

        repeat(times = 5) {
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }
        assertEquals(1, runs)
    }
}
