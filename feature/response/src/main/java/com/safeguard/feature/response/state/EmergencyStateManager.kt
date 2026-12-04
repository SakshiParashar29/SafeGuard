package com.safeguard.feature.response.state

import com.safeguard.core.model.AnomalyTrigger
import com.safeguard.core.model.EmergencyState
import com.safeguard.core.model.ResponseContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Skeleton state manager for Member 4's Zero-Cloud emergency response lifecycle.
 * Emergency transition logic will be implemented in a subsequent milestone.
 */
class EmergencyStateManager : ResponseContract {

    private val _emergencyState = MutableStateFlow(EmergencyState.IDLE)
    override val emergencyState: StateFlow<EmergencyState> = _emergencyState.asStateFlow()

    override fun onAnomalyDetected(trigger: AnomalyTrigger) {
        // TODO: Transition to COVERT_VERIFICATION and start 30-second countdown.
    }

    override fun resetToIdle() {
        _emergencyState.value = EmergencyState.IDLE
    }
}
