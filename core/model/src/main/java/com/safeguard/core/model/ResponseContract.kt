package com.safeguard.core.model

import kotlinx.coroutines.flow.StateFlow

/**
 * Integration boundary between Members 1-3 (sensor/ML anomaly detection)
 * and Member 4 (response, covert verification, and QA).
 */
interface ResponseContract {
    val emergencyState: StateFlow<EmergencyState>

    fun onAnomalyDetected(trigger: AnomalyTrigger)
    fun resetToIdle()
}
