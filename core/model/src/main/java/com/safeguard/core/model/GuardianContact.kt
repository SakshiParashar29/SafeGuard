package com.safeguard.core.model

/**
 * Local emergency guardian contact stored on-device via Jetpack DataStore.
 */
data class GuardianContact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val relationship: String = "",
    val isPrimary: Boolean = false
)
