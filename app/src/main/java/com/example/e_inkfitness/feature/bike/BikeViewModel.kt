package com.example.e_inkfitness.feature.bike

import android.app.Application
import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.e_inkfitness.core.data.AppRepository
import com.example.e_inkfitness.core.model.RideHistoryEntry
import com.example.e_inkfitness.core.model.getNewBikeMetrics
import com.example.e_inkfitness.core.sensor.AltitudeSample
import com.example.e_inkfitness.core.sensor.GpsState
import com.example.e_inkfitness.core.tools.ActivityTracker

class BikeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    private val activityTracker = ActivityTracker(repository.loadUser().weightKG)

    var uiState by mutableStateOf(
        BikeUiState(
            metrics = getNewBikeMetrics(),
            user = repository.loadUser(),
            gpsState = GpsState.STOPPED,
            activityState = ActivityState.STOPPED
        )

    )
        private set

    fun refreshUser() {
        val user = repository.loadUser()
        uiState = uiState.copy(user = user)
        activityTracker.updateWeight(user.weightKG)
    }

    fun onLocation(location: Location, gpsState: GpsState) {
        if (uiState.activityState != ActivityState.ACTIVE) {
            return
        }
        activityTracker.recordBikeActivity(location, gpsState)

        uiState = uiState.copy(
            metrics = activityTracker.bikeMetrics,
            gpsState = gpsState
        )
    }

    fun onGpsStateChange(gpsState: GpsState) {
        uiState = uiState.copy(
            gpsState = gpsState
        )
        if (uiState.gpsState == GpsState.DISABLED) {
            activityTracker.clearLastLocation()
        }
    }

    fun onAltitudeChange(altitudeSample: AltitudeSample) {
        if (uiState.activityState == ActivityState.ACTIVE) {
            activityTracker.updateAltitude(altitudeSample)
        }
    }

    fun onPauseClicked() {
        val metrics = uiState.metrics.copy(speed = 0f)
        uiState = uiState.copy(
            activityState = ActivityState.PAUSED,
            metrics = metrics
        )
        onGpsStateChange(GpsState.STOPPED)
        activityTracker.clearLastLocation()
        activityTracker.resetAltitudeBaseline()
    }

    fun onStopClicked() {
        if (uiState.activityState != ActivityState.STOPPED) {
            repository.addRideHistoryEntry(
                RideHistoryEntry(
                    dateMillis = System.currentTimeMillis(),
                    avgSpeedMs = uiState.metrics.avgRollingSpeed,
                    durationSeconds = uiState.metrics.totalTime,
                    calories = uiState.metrics.calories,
                    distanceMeters = uiState.metrics.distance,
                )
            )
        }
        uiState = uiState.copy(
            activityState = ActivityState.STOPPED,
            metrics = getNewBikeMetrics()
        )
        activityTracker.clearLastLocation()
        activityTracker.reset()
    }

    fun onResumeClicked() {
        uiState = uiState.copy(
            activityState = ActivityState.ACTIVE,
            gpsState = GpsState.WAITING
        )
    }
}
