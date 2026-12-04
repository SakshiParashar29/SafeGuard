package com.safeguard.feature.response.state

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CountdownTimerTest {

    @Test
    fun start_decrementsRemainingSecondsEverySecondAndEmitsTimeoutOnceAtZero() = runTest {
        val timer = CountdownTimer(durationSeconds = 30)
        val timeouts = mutableListOf<Unit>()
        val collectJob = backgroundScope.launch {
            timer.timeoutEvents.toList(timeouts)
        }
        runCurrent()

        timer.start(this)
        runCurrent()

        assertEquals(30, timer.remainingSeconds.value)
        assertTrue(timer.isRunning.value)
        assertFalse(timer.hasTimedOut.value)

        advanceTimeBy(1_000L)
        runCurrent()
        assertEquals(29, timer.remainingSeconds.value)

        advanceTimeBy(28_000L)
        runCurrent()
        assertEquals(1, timer.remainingSeconds.value)
        assertEquals(0, timeouts.size)

        advanceTimeBy(1_000L)
        runCurrent()
        assertEquals(0, timer.remainingSeconds.value)
        assertFalse(timer.isRunning.value)
        assertTrue(timer.hasTimedOut.value)
        assertEquals(1, timeouts.size)

        // Advancing further must not emit duplicate timeout events
        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(1, timeouts.size)

        collectJob.cancel()
    }

    @Test
    fun cancel_stopsCountdownImmediatelyAndPreventsTimeout() = runTest {
        val timer = CountdownTimer(durationSeconds = 30)
        val timeouts = mutableListOf<Unit>()
        val collectJob = backgroundScope.launch {
            timer.timeoutEvents.toList(timeouts)
        }
        runCurrent()

        timer.start(this)
        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(25, timer.remainingSeconds.value)

        timer.cancel()
        assertFalse(timer.isRunning.value)

        advanceTimeBy(30_000L)
        runCurrent()
        assertEquals(25, timer.remainingSeconds.value)
        assertFalse(timer.hasTimedOut.value)
        assertEquals(0, timeouts.size)

        collectJob.cancel()
    }
}
