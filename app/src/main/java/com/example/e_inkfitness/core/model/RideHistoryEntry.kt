package com.example.e_inkfitness.core.model

// All values in metric
data class RideHistoryEntry(
    val dateMillis: Long,
    val avgSpeedMs: Float,
    val durationSeconds: Float,
    val calories: Float,
    val distanceMeters: Float,
)
