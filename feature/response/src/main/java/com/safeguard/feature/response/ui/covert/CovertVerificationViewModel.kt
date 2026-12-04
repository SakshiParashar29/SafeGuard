package com.safeguard.feature.response.ui.covert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safeguard.core.model.EmergencyState
import com.safeguard.core.model.ResponseContract
import com.safeguard.feature.response.state.CountdownTimer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVVM ViewModel for Member 4's Covert Verification UI.
 * Manages verification state and the 30-second countdown via [StateFlow]
 * while keeping business logic separate from Compose UI.
 */
class CovertVerificationViewModel(
    private val responseContract: ResponseContract? = null,
    private val countdownTimer: CountdownTimer = CountdownTimer()
) : ViewModel() {

    constructor() : this(responseContract = null, countdownTimer = CountdownTimer())

    private val _uiState = MutableStateFlow(
        CovertVerificationUiState(
            emergencyState = if (responseContract == null) {
                EmergencyState.COVERT_VERIFICATION
            } else {
                responseContract.emergencyState.value
            },
            remainingSeconds = countdownTimer.durationSeconds
        )
    )
    val uiState: StateFlow<CovertVerificationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            countdownTimer.remainingSeconds.collect { seconds ->
                _uiState.update { current ->
                    current.copy(remainingSeconds = seconds)
                }
            }
        }

        viewModelScope.launch {
            countdownTimer.timeoutEvents.collect {
                onCountdownTimedOut()
            }
        }

        if (responseContract != null) {
            viewModelScope.launch {
                responseContract.emergencyState.collect { state ->
                    if (state == EmergencyState.COVERT_VERIFICATION) {
                        _uiState.update { current ->
                            current.copy(emergencyState = state, isTimedOut = false)
                        }
                        countdownTimer.start(viewModelScope)
                    } else {
                        countdownTimer.cancel()
                        _uiState.update { current ->
                            current.copy(emergencyState = state)
                        }
                    }
                }
            }
        } else {
            countdownTimer.start(viewModelScope)
        }
    }

    fun onSafeConfirmed() {
        countdownTimer.cancel()
        _uiState.update { current ->
            if (current.isResolved) current
            else current.copy(emergencyState = EmergencyState.SAFE_RESOLVED)
        }
    }

    fun onDuressTriggered() {
        countdownTimer.cancel()
        _uiState.update { current ->
            if (current.isResolved) current
            else current.copy(emergencyState = EmergencyState.DURESS_DISPATCHING)
        }
    }

    private fun onCountdownTimedOut() {
        _uiState.update { current ->
            if (current.isResolved) {
                current
            } else {
                // Prepared for future GPS + SMS emergency dispatch integration on timeout.
                current.copy(
                    emergencyState = EmergencyState.DURESS_DISPATCHING,
                    isTimedOut = true
                )
            }
        }
    }

    override fun onCleared() {
        countdownTimer.cancel()
        super.onCleared()
    }
}

data class CovertVerificationUiState(
    val emergencyState: EmergencyState = EmergencyState.COVERT_VERIFICATION,
    val remainingSeconds: Int = CountdownTimer.DEFAULT_COUNTDOWN_SECONDS,
    val isTimedOut: Boolean = false
) {
    val isResolved: Boolean
        get() = emergencyState == EmergencyState.SAFE_RESOLVED ||
            emergencyState == EmergencyState.DURESS_DISPATCHING ||
            emergencyState == EmergencyState.ALERT_SENT
}
