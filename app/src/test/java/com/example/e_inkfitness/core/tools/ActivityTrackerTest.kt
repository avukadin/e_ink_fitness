package com.example.e_inkfitness.core.tools

import com.example.e_inkfitness.core.FakeLocation
import com.example.e_inkfitness.core.sensor.GpsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityTrackerTest {

    private val tracker = ActivityTracker(weightKg = 75f)
    private val metrics get() = tracker.bikeMetrics

    private fun record(seconds: Int, position: Float, speed: Float) =
        tracker.recordBikeActivity(
            FakeLocation(seconds.toFloat(), position, speed),
            GpsState.ACTIVE
        )

    /** One fix per second at 5 m/s, covering 0..[seconds]. */
    private fun rideSteadily(seconds: Int) {
        for (t in 0..seconds) record(t, t * 5f, 5f)
    }

    @Test
    fun steadyRide_averagesTheRidingSpeed() {
        rideSteadily(60)

        assertEquals(300f, metrics.distance, 0.01f)
        assertEquals(60f, metrics.rollingTime, 0.01f)
        assertEquals(5f, metrics.avgRollingSpeed, 0.001f)
    }

    @Test
    fun gap_countsTowardsTripButNotAverage() {
        rideSteadily(60)
        record(180, 500f, 5f) // 2 min without GPS, only 200 m further in a straight line

        assertEquals(500f, metrics.distance, 0.01f)
        assertEquals(180f, metrics.totalTime, 0.01f)
        assertEquals(60f, metrics.rollingTime, 0.01f)
        assertEquals(5f, metrics.avgRollingSpeed, 0.001f)

        for (t in 181..240) record(t, 500f + (t - 180) * 5f, 5f)

        assertEquals(800f, metrics.distance, 0.01f)
        assertEquals(5f, metrics.avgRollingSpeed, 0.001f)
    }

    @Test
    fun gapThreshold_isExclusive() {
        record(0, 0f, 5f)
        record(10, 50f, 5f)
        assertEquals(10f, metrics.rollingTime, 0.01f)

        record(21, 105f, 5f)
        assertEquals(10f, metrics.rollingTime, 0.01f)
        assertEquals(105f, metrics.distance, 0.01f)
    }

    @Test
    fun gapBeforeAnyRolling_leavesAverageAtZero() {
        record(0, 0f, 5f)
        record(60, 100f, 5f)

        assertEquals(100f, metrics.distance, 0.01f)
        assertEquals(0f, metrics.avgRollingSpeed, 0f)
    }

    @Test
    fun walkingPace_isNotRolling() {
        rideSteadily(60)
        val walking = UnitConversion.toMS(2.9f)
        for (t in 61..120) record(t, 300f + (t - 60) * walking, walking)

        assertEquals(60f, metrics.rollingTime, 0.01f)
        assertEquals(120f, metrics.totalTime, 0.01f)
        assertEquals(5f, metrics.avgRollingSpeed, 0.001f)
    }

    @Test
    fun justAboveCutoff_isRolling() {
        val slow = UnitConversion.toMS(3.1f)
        for (t in 0..10) record(t, t * slow, slow)

        assertTrue(metrics.rollingTime > 9.9f)
        assertEquals(slow, metrics.avgRollingSpeed, 0.001f)
    }

    @Test
    fun reset_startsTheAverageOver() {
        rideSteadily(60)
        tracker.clearLastLocation()
        tracker.reset()
        for (t in 100..110) record(t, (t - 100) * 8f, 8f)

        assertEquals(8f, metrics.avgRollingSpeed, 0.001f)
    }
}
