package com.safeguard.feature.response

import com.safeguard.core.model.EmergencyState
import com.safeguard.feature.response.state.EmergencyStateManager
import org.junit.Assert.assertEquals
import org.junit.Test

class ResponseSkeletonTest {

    @Test
    fun initialEmergencyStateIsIdle() {
        val manager = EmergencyStateManager()
        assertEquals(EmergencyState.IDLE, manager.emergencyState.value)
    }
}
