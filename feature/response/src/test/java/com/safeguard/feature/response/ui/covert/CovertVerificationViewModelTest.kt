package com.safeguard.feature.response.ui.covert

import com.safeguard.core.model.AnomalyTrigger
import com.safeguard.core.model.EmergencyState
import com.safeguard.core.model.ResponseContract
import com.safeguard.feature.response.state.CountdownTimer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class CovertVerificationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialState_isCovertVerificationWith30Seconds() = runTest {
        val viewModel = CovertVerificationViewModel()
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(EmergencyState.COVERT_VERIFICATION, state.emergencyState)
        assertEquals(30, state.remainingSeconds)
        assertFalse(state.isResolved)
        assertFalse(state.isTimedOut)
    }

    @Test
    fun countdown_updatesRemainingSecondsEverySecond() = runTest {
        val viewModel = CovertVerificationViewModel()
        runCurrent()

        advanceTimeBy(1_000L)
        runCurrent()
        assertEquals(29, viewModel.uiState.value.remainingSeconds)

        advanceTimeBy(4_000L)
        runCurrent()
        assertEquals(25, viewModel.uiState.value.remainingSeconds)
    }

    @Test
    fun onSafeConfirmed_updatesStateToSafeResolvedAndStopsCountdown() = runTest {
        val timer = CountdownTimer()
        val viewModel = CovertVerificationViewModel(countdownTimer = timer)
        runCurrent()

        advanceTimeBy(3_000L)
        runCurrent()
        assertEquals(27, viewModel.uiState.value.remainingSeconds)

        viewModel.onSafeConfirmed()
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(EmergencyState.SAFE_RESOLVED, state.emergencyState)
        assertTrue(state.isResolved)
        assertFalse(timer.isRunning.value)

        // Ensure timer does not continue or time out after SAFE
        advanceTimeBy(30_000L)
        runCurrent()
        assertEquals(27, viewModel.uiState.value.remainingSeconds)
        assertFalse(viewModel.uiState.value.isTimedOut)
        assertEquals(EmergencyState.SAFE_RESOLVED, viewModel.uiState.value.emergencyState)
    }

    @Test
    fun onDuressTriggered_updatesStateToDuressDispatchingAndStopsCountdown() = runTest {
        val timer = CountdownTimer()
        val viewModel = CovertVerificationViewModel(countdownTimer = timer)
        runCurrent()

        advanceTimeBy(2_000L)
        runCurrent()

        viewModel.onDuressTriggered()
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(EmergencyState.DURESS_DISPATCHING, state.emergencyState)
        assertTrue(state.isResolved)
        assertFalse(timer.isRunning.value)

        advanceTimeBy(30_000L)
        runCurrent()
        assertEquals(28, viewModel.uiState.value.remainingSeconds)
        assertFalse(viewModel.uiState.value.isTimedOut)
    }

    @Test
    fun timeout_transitionsToDuressDispatchingAndMarksTimedOut() = runTest {
        val viewModel = CovertVerificationViewModel()
        runCurrent()

        advanceTimeBy(30_000L)
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(0, state.remainingSeconds)
        assertEquals(EmergencyState.DURESS_DISPATCHING, state.emergencyState)
        assertTrue(state.isTimedOut)
        assertTrue(state.isResolved)
    }

    @Test
    fun onceResolved_subsequentActionDoesNotOverwriteState() = runTest {
        val viewModel = CovertVerificationViewModel()
        runCurrent()

        viewModel.onSafeConfirmed()
        viewModel.onDuressTriggered()
        runCurrent()

        assertEquals(EmergencyState.SAFE_RESOLVED, viewModel.uiState.value.emergencyState)
    }

    @Test
    fun withResponseContract_startsCountdownWhenCovertVerificationBegins() = runTest {
        val fakeContract = FakeResponseContract()
        val timer = CountdownTimer()
        val viewModel = CovertVerificationViewModel(
            responseContract = fakeContract,
            countdownTimer = timer
        )
        runCurrent()

        assertEquals(EmergencyState.IDLE, viewModel.uiState.value.emergencyState)
        assertFalse(timer.isRunning.value)

        fakeContract.onAnomalyDetected(
            AnomalyTrigger(
                triggerId = "t1",
                confidenceScore = 0.95f,
                detectedAtEpochMs = 1000L
            )
        )
        runCurrent()

        assertEquals(EmergencyState.COVERT_VERIFICATION, viewModel.uiState.value.emergencyState)
        assertTrue(timer.isRunning.value)

        advanceTimeBy(5_000L)
        runCurrent()
        assertEquals(25, viewModel.uiState.value.remainingSeconds)
    }

    private class FakeResponseContract : ResponseContract {
        private val _emergencyState = MutableStateFlow(EmergencyState.IDLE)
        override val emergencyState: StateFlow<EmergencyState> = _emergencyState.asStateFlow()

        override fun onAnomalyDetected(trigger: AnomalyTrigger) {
            _emergencyState.value = EmergencyState.COVERT_VERIFICATION
        }

        override fun resetToIdle() {
            _emergencyState.value = EmergencyState.IDLE
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    private val testDispatcher = StandardTestDispatcher()

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
