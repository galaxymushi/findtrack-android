package com.findtrack.app.util

import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Where a connected device probably is right now.
 *
 * Bluetooth gives a distance, never a direction. The phone knows its own GPS
 * point, the device's last GPS fix, and the current estimated distance. The
 * best guess is: keep the direction from the phone to the last fix, and put
 * the device at the current distance along it.
 *
 * [accuracyM] is the radius of the likely area. It grows with distance,
 * because a weak signal gives a rough distance.
 */
data class PredictedPosition(
    val lat: Double,
    val lon: Double,
    /** Half-width of the likely area, in metres. */
    val accuracyM: Double,
    /** True when no phone fix exists yet, so the last fix is used as-is. */
    val fromLastFixOnly: Boolean
)

object PositionPredictor {

    private const val EARTH_RADIUS_M = 6_371_000.0

    /**
     * @param phoneLat / [phoneLon] this phone's GPS point, or null without a fix
     * @param lastLat / [lastLon] where the device was last seen, or null
     * @param distanceM current distance estimate from the signal, or null
     */
    fun predict(
        phoneLat: Double?,
        phoneLon: Double?,
        lastLat: Double?,
        lastLon: Double?,
        distanceM: Double?
    ): PredictedPosition? {
        if (lastLat == null || lastLon == null) return null

        // No phone fix yet: the last known place is all we have.
        if (phoneLat == null || phoneLon == null || distanceM == null) {
            return PredictedPosition(lastLat, lastLon, 20.0, fromLastFixOnly = true)
        }

        val distance = distanceM.coerceIn(2.0, 1500.0)
        val bearing = bearingDeg(phoneLat, phoneLon, lastLat, lastLon)
        val (lat, lon) = destination(phoneLat, phoneLon, bearing, distance)
        val accuracy = (distance * 0.4).coerceIn(8.0, 300.0)
        return PredictedPosition(lat, lon, accuracy, fromLastFixOnly = false)
    }

    /** Compass bearing (0..360) from one point to another. */
    fun bearingDeg(fromLat: Double, fromLon: Double, toLat: Double, toLon: Double): Double {
        val dLon = Math.toRadians(toLon - fromLon)
        val lat1 = Math.toRadians(fromLat)
        val lat2 = Math.toRadians(toLat)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    /** True when the two fixes are the same spot (within [toleranceM]). */
    fun sameSpot(aLat: Double, aLon: Double, bLat: Double, bLon: Double, toleranceM: Double = 1.0): Boolean =
        distanceM(aLat, aLon, bLat, bLon) <= toleranceM

    /** Point reached from a start point, on a bearing, for a distance. */
    fun destination(
        startLat: Double,
        startLon: Double,
        bearingDeg: Double,
        distanceM: Double
    ): Pair<Double, Double> {
        val angular = distanceM / EARTH_RADIUS_M
        val bearing = Math.toRadians(bearingDeg)
        val lat1 = Math.toRadians(startLat)
        val lon1 = Math.toRadians(startLon)

        val lat2 = asin(
            sin(lat1) * cos(angular) + cos(lat1) * sin(angular) * cos(bearing)
        )
        val lon2 = lon1 + atan2(
            sin(bearing) * sin(angular) * cos(lat1),
            cos(angular) - sin(lat1) * sin(lat2)
        )
        return Math.toDegrees(lat2) to Math.toDegrees(lon2)
    }

    /** Great-circle distance in metres. */
    fun distanceM(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * EARTH_RADIUS_M * asin(sqrt(abs(a).coerceAtMost(1.0)))
    }
}
