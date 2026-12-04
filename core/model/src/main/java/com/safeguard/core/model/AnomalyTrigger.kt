package com.safeguard.core.model

/**
 * Signal emitted by the on-device ML/anomaly detection pipeline (Members 1-3)
 * to initiate Member 4's covert verification flow.
 */
data class AnomalyTrigger(
    val triggerId: String,
    val confidenceScore: Float,
    val detectedAtEpochMs: Long,
    val sourceLabel: String = "SVM_LOCAL"
)
