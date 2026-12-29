package com.example.e_inkfitness.core.tools

import android.location.Location
import com.example.e_inkfitness.core.model.BikeMetrics
import com.example.e_inkfitness.core.model.getNewBikeMetrics
import com.example.e_inkfitness.core.sensor.AltitudeSample
import com.example.e_inkfitness.core.sensor.GpsState

class ActivityTracker(weightKg: Float) {

    var bikeMetrics = BikeMetrics(
        speed = 0f,
        distance = 0f,
        totalTime = 0f,
        rollingTime = 0f,
        avgRollingSpeed = 0f,
        calories = 0f,
        elevationGain = 0f,
    )
        private set

    private var lastLocation: Location? = null

    // Distance covered during rollingTime. Unlike the trip distance it excludes GPS gaps, so
    // the two stay consistent when computing the average speed.
    private var rollingDistance = 0f
    private val calorieTracker: CalorieTracker = CalorieTracker(weightKg)
    private val altitudeTracker: AltitudeTracker = AltitudeTracker()
    private var lastAltitudeSample: AltitudeSample? = null

    fun recordBikeActivity(location: Location, gptState: GpsState) {

        val altitudeSample = altitudeTracker.getAltitude()
        val prevLocation = lastLocation
        var elapsedTime = 0f
        if (prevLocation != null) {
            elapsedTime = (location.time - prevLocation.time) / 1000f
        }

        val lastAltitude = lastAltitudeSample
        var altitudeDelta = 0f
        if (altitudeSample != null && lastAltitude != null) {
            altitudeDelta = altitudeSample.altitudeMeters - lastAltitude.altitudeMeters
        }

        if (altitudeSample != null) {
            lastAltitudeSample = altitudeSample
        }

        // Only update the time
        if (prevLocation == null || gptState == GpsState.LOW_ACCURACY || !location.hasSpeed() || location.speed <= MIN_MOVING_SPEED) {
            bikeMetrics = bikeMetrics.copy(
                speed = 0f,
                totalTime = elapsedTime + bikeMetrics.totalTime
            )
        } else {

            val segmentDistance = prevLocation.distanceTo(location)
            val isGap = elapsedTime > GAP_THRESHOLD

            // A gap may hide stops and turns, so it counts towards the trip distance but not
            // towards the average speed
            var rollingTime = bikeMetrics.rollingTime
            if (!isGap) {
                rollingTime += elapsedTime
                rollingDistance += segmentDistance
            }

            val effectiveSpeedMs = if (isGap) {
                segmentDistance / elapsedTime
            } else {
                location.speed
            }
            val calories =
                calorieTracker.cyclingCalories(elapsedTime, effectiveSpeedMs, altitudeDelta)
            bikeMetrics = BikeMetrics(
                speed = location.speed,
                distance = segmentDistance + bikeMetrics.distance,
                totalTime = elapsedTime + bikeMetrics.totalTime,
                rollingTime = rollingTime,
                avgRollingSpeed = if (rollingTime > 0f) rollingDistance / rollingTime else 0f,
                calories = calories,
                elevationGain = bikeMetrics.elevationGain,
            )
        }
        lastLocation = location
    }

    fun updateAltitude(altitudeSample: AltitudeSample) {
        altitudeTracker.updateAltitude(altitudeSample)
        bikeMetrics = bikeMetrics.copy(elevationGain = altitudeTracker.getTotalAltitudeGain())
    }

    fun clearLastLocation() {
        lastLocation = null
    }

    fun resetAltitudeBaseline() {
        altitudeTracker.resetBaseline()
        lastAltitudeSample = null
    }

    fun reset() {
        bikeMetrics = getNewBikeMetrics()
        rollingDistance = 0f
        calorieTracker.reset()
        altitudeTracker.reset()
        lastAltitudeSample = null
    }

    fun updateWeight(weightKg: Float) {
        calorieTracker.updateWeight(weightKg)
    }

    companion object {
        private val MIN_MOVING_SPEED = UnitConversion.toMS(3f)
        private const val GAP_THRESHOLD = 10f // seconds
    }
}