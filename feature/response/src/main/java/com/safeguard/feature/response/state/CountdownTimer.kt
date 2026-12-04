package com.safeguard.feature.response.state

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Coroutine-based 30-second countdown controller for covert verification.
 * Emits a single timeout event when reaching zero unless cancelled first.
 */
class CountdownTimer(
    val durationSeconds: Int = DEFAULT_COUNTDOWN_SECONDS,
    private val tickIntervalMs: Long = DEFAULT_TICK_INTERVAL_MS
) {
    private val _remainingSeconds = MutableStateFlow(durationSeconds.coerceAtLeast(0))
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _hasTimedOut = MutableStateFlow(false)
    val hasTimedOut: StateFlow<Boolean> = _hasTimedOut.asStateFlow()

    private val _timeoutEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val timeoutEvents: SharedFlow<Unit> = _timeoutEvents.asSharedFlow()

    private val timeoutEmitted = AtomicBoolean(false)
    private var timerJob: Job? = null

    fun start(scope: CoroutineScope) {
        timerJob?.cancel()
        val initialSeconds = durationSeconds.coerceAtLeast(0)
        _remainingSeconds.value = initialSeconds
        _hasTimedOut.value = false
        timeoutEmitted.set(false)

        if (initialSeconds == 0) {
            _isRunning.value = false
            emitTimeoutOnce()
            return
        }

        _isRunning.value = true
        timerJob = scope.launch {
            for (second in (initialSeconds - 1) downTo 0) {
                delay(tickIntervalMs)
                _remainingSeconds.value = second
            }
            _isRunning.value = false
            emitTimeoutOnce()
        }
    }

    fun cancel() {
        timerJob?.cancel()
        timerJob = null
        _isRunning.value = false
    }

    private fun emitTimeoutOnce() {
        if (timeoutEmitted.compareAndSet(false, true)) {
            _hasTimedOut.value = true
            _timeoutEvents.tryEmit(Unit)
        }
    }

    companion object {
        const val DEFAULT_COUNTDOWN_SECONDS = 30
        const val DEFAULT_TICK_INTERVAL_MS = 1_000L
    }
}
