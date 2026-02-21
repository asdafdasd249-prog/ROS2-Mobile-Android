package com.ros2mobile.fusion.fusion

import kotlin.math.cos
import kotlin.math.sin

object Geo {

    private const val EARTH_RADIUS_M = 6378137.0

    fun latLonToLocalEnuMeters(
        latDeg: Double,
        lonDeg: Double,
        originLatDeg: Double,
        originLonDeg: Double,
    ): Pair<Double, Double> {
        val lat0Rad = Math.toRadians(originLatDeg)
        val dLat = Math.toRadians(latDeg - originLatDeg)
        val dLon = Math.toRadians(lonDeg - originLonDeg)

        val xEast = dLon * cos(lat0Rad) * EARTH_RADIUS_M
        val yNorth = dLat * EARTH_RADIUS_M
        return Pair(xEast, yNorth)
    }

    fun speedBearingToEnu(speedMps: Double, bearingDeg: Double): Pair<Double, Double> {
        val br = Math.toRadians(bearingDeg)
        val vxEast = speedMps * sin(br)
        val vyNorth = speedMps * cos(br)
        return Pair(vxEast, vyNorth)
    }

    fun deviceLinearAccelToEnu(
        axDevice: Double,
        ayDevice: Double,
        azDevice: Double,
        rotationMatrix: FloatArray,
    ): Pair<Double, Double> {
        if (rotationMatrix.size < 9) return Pair(0.0, 0.0)

        val east = rotationMatrix[0] * axDevice + rotationMatrix[1] * ayDevice + rotationMatrix[2] * azDevice
        val north = rotationMatrix[3] * axDevice + rotationMatrix[4] * ayDevice + rotationMatrix[5] * azDevice
        return Pair(east.toDouble(), north.toDouble())
    }
}
