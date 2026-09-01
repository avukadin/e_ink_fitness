package com.example.e_inkfitness.feature.settings

import com.example.e_inkfitness.core.model.RideHistoryEntry
import com.example.e_inkfitness.core.model.Units

data class SettingsUiState(
    val units: Units,
    val weightKg: Float,
    val rideHistory: List<RideHistoryEntry>,
)
