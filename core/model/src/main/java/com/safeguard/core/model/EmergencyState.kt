package com.safeguard.core.model

/**
 * Represents the lifecycle state of Member 4's Zero-Cloud emergency response flow.
 */
enum class EmergencyState {
    IDLE,
    COVERT_VERIFICATION,
    SAFE_RESOLVED,
    DURESS_DISPATCHING,
    ALERT_SENT,
    DISPATCH_FAILED
}
