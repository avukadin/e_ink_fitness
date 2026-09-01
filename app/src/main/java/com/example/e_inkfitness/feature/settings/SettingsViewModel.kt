package com.example.e_inkfitness.feature.settings

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.e_inkfitness.core.data.AppRepository
import com.example.e_inkfitness.core.model.RideHistoryEntry
import com.example.e_inkfitness.core.model.Units
import com.example.e_inkfitness.core.model.User

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)

    var uiState by mutableStateOf(loadState())
        private set

    fun refresh() {
        uiState = loadState()
    }

    private fun loadState(): SettingsUiState {
        val user = repository.loadUser()
        return SettingsUiState(
            units = user.units,
            weightKg = user.weightKG,
            rideHistory = repository.loadRideHistory(),
        )
    }

    fun onUnitsChanged(units: Units) {
        uiState = uiState.copy(units = units)
        saveUser()
    }

    fun onWeightChanged(weightKg: Float) {
        uiState = uiState.copy(weightKg = weightKg)
        saveUser()
    }

    fun onDeleteRide(entry: RideHistoryEntry) {
        repository.deleteRideHistoryEntry(entry.dateMillis)
        uiState = uiState.copy(rideHistory = repository.loadRideHistory())
    }

    private fun saveUser() {
        repository.saveUser(User(units = uiState.units, weightKG = uiState.weightKg))
    }
}
