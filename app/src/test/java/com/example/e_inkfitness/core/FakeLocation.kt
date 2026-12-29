package com.example.e_inkfitness.core

import android.location.Location
import kotlin.math.abs

/** A location on a straight line, so distances are easy to reason about. */
class FakeLocation(
    private val seconds: Float,
    private val positionMeters: Float,
    private val speedMs: Float,
    private val accuracyMeters: Float = 5f,
) : Location("gps") {
    override fun getTime() = (seconds * 1000).toLong()
    override fun hasSpeed() = true
    override fun getSpeed() = speedMs
    override fun hasAccuracy() = true
    override fun getAccuracy() = accuracyMeters
    override fun distanceTo(dest: Location) =
        abs((dest as FakeLocation).positionMeters - positionMeters)
}
