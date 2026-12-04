package com.safeguard.feature.response.sms

import android.content.Context
import com.safeguard.core.model.GuardianContact

/**
 * Placeholder wrapper around Android's [android.telephony.SmsManager] for
 * Zero-Cloud emergency SMS dispatch.
 */
class EmergencySmsDispatcher(
    private val context: Context
) {
    suspend fun dispatchEmergencyAlert(
        guardians: List<GuardianContact>,
        latitude: Double?,
        longitude: Double?
    ): Boolean {
        // TODO: Implement offline SMS dispatch via SmsManager.
        return false
    }
}
