package com.example.e_inkfitness.core.sensor

import android.content.ContextWrapper
import android.location.Location
import com.example.e_inkfitness.core.FakeLocation
import org.junit.Assert.assertEquals
import org.junit.Test

class GpsLocationProviderTest {

    private val received = mutableListOf<GpsState>()
    private val provider = GpsLocationProvider(
        ContextWrapper(null),
        object : LocationCallback {
            override fun onLocation(location: Location, gpsState: GpsState) {
                received += gpsState
            }
        }
    )

    private fun fix(accuracy: Float) =
        provider.onLocationChanged(FakeLocation(0f, 0f, 5f, accuracy))

    @Test
    fun warmUp_needsSixConsecutiveGoodFixes() {
        repeat(5) { fix(5f) }
        fix(20f)
        repeat(5) { fix(5f) }
        assertEquals(0, received.size)

        fix(5f)
        assertEquals(1, received.size)
    }

    @Test
    fun poorFixAfterWarmUp_isSkippedWithoutNewWarmUp() {
        repeat(6) { fix(5f) }
        fix(20f)
        assertEquals(1, received.size)
        assertEquals(GpsState.LOW_ACCURACY, provider.gpsState)

        fix(5f)
        assertEquals(listOf(GpsState.ACTIVE, GpsState.ACTIVE), received)
    }
}
