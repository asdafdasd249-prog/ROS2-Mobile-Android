package com.ros2mobile.fusion.fusion

import kotlin.math.max

class Ekf2Fusion {

    data class StateSnapshot(
        val xEast: Double,
        val yNorth: Double,
        val vxEast: Double,
        val vyNorth: Double,
        val bax: Double,
        val bay: Double,
        val lastGpsAgeMs: Long?,
    )

    private var originLatDeg: Double? = null
    private var originLonDeg: Double? = null

    private val x = DoubleArray(6) { 0.0 }

    private val P = Array(6) { DoubleArray(6) { 0.0 } }

    private var lastGpsTimeMs: Long? = null

    init {
        for (i in 0 until 6) {
            P[i][i] = when (i) {
                0, 1 -> 25.0
                2, 3 -> 4.0
                else -> 0.5
            }
        }
    }

    fun hasOrigin(): Boolean = originLatDeg != null && originLonDeg != null

    fun setOrigin(latDeg: Double, lonDeg: Double) {
        originLatDeg = latDeg
        originLonDeg = lonDeg
        x.fill(0.0)
        lastGpsTimeMs = null
    }

    fun latLonToEnuMeters(latDeg: Double, lonDeg: Double): Pair<Double, Double> {
        val lat0 = originLatDeg ?: latDeg
        val lon0 = originLonDeg ?: lonDeg
        return Geo.latLonToLocalEnuMeters(latDeg, lonDeg, lat0, lon0)
    }

    fun predict(axEast: Double, ayNorth: Double, dtSec: Double) {
        if (dtSec <= 0.0 || dtSec > 1.0) return

        val px = x[0]
        val py = x[1]
        val vx = x[2]
        val vy = x[3]
        val bax = x[4]
        val bay = x[5]

        val ax = axEast - bax
        val ay = ayNorth - bay

        x[0] = px + vx * dtSec + 0.5 * ax * dtSec * dtSec
        x[1] = py + vy * dtSec + 0.5 * ay * dtSec * dtSec
        x[2] = vx + ax * dtSec
        x[3] = vy + ay * dtSec

        val F = Array(6) { DoubleArray(6) { 0.0 } }
        for (i in 0 until 6) F[i][i] = 1.0
        F[0][2] = dtSec
        F[1][3] = dtSec
        F[0][4] = -0.5 * dtSec * dtSec
        F[1][5] = -0.5 * dtSec * dtSec
        F[2][4] = -dtSec
        F[3][5] = -dtSec

        val qPos = 0.5
        val qVel = 0.5
        val qBias = 0.001
        val Q = Array(6) { DoubleArray(6) { 0.0 } }
        Q[0][0] = qPos * dtSec
        Q[1][1] = qPos * dtSec
        Q[2][2] = qVel * dtSec
        Q[3][3] = qVel * dtSec
        Q[4][4] = qBias * dtSec
        Q[5][5] = qBias * dtSec

        val FP = mul66(F, P)
        val FPFt = mul66(FP, transpose66(F))
        for (i in 0 until 6) {
            for (j in 0 until 6) {
                P[i][j] = FPFt[i][j] + Q[i][j]
            }
        }
    }

    fun updateWithGps(
        xEast: Double,
        yNorth: Double,
        vxEast: Double?,
        vyNorth: Double?,
        posAccuracyM: Double?,
        tMs: Long,
    ) {
        lastGpsTimeMs = tMs

        val zList = mutableListOf<Double>()
        val HList = mutableListOf<DoubleArray>()
        val rList = mutableListOf<Double>()

        val posVar = (posAccuracyM ?: 5.0).let { max(it, 1.5) * max(it, 1.5) }
        zList.add(xEast)
        HList.add(doubleArrayOf(1.0, 0.0, 0.0, 0.0, 0.0, 0.0))
        rList.add(posVar)

        zList.add(yNorth)
        HList.add(doubleArrayOf(0.0, 1.0, 0.0, 0.0, 0.0, 0.0))
        rList.add(posVar)

        if (vxEast != null && vyNorth != null) {
            val velVar = 1.5 * 1.5
            zList.add(vxEast)
            HList.add(doubleArrayOf(0.0, 0.0, 1.0, 0.0, 0.0, 0.0))
            rList.add(velVar)

            zList.add(vyNorth)
            HList.add(doubleArrayOf(0.0, 0.0, 0.0, 1.0, 0.0, 0.0))
            rList.add(velVar)
        }

        val m = zList.size
        val H = Array(m) { i -> HList[i] }
        val z = DoubleArray(m) { i -> zList[i] }
        val R = Array(m) { i -> DoubleArray(m) { j -> if (i == j) rList[i] else 0.0 } }

        val y = DoubleArray(m) { i -> z[i] - dot(H[i], x) }

        val HP = mulm6m(H, P)
        val Ht = transposem6(H, 6)
        val S = addmm(mulmm(HP, Ht), R)

        val Sinv = invSymmetric(S)
        val PHt = mul6m(P, Ht)
        val K = mulmm(PHt, Sinv)

        for (i in 0 until 6) {
            var dx = 0.0
            for (j in 0 until m) {
                dx += K[i][j] * y[j]
            }
            x[i] += dx
        }

        val KH = mulmm(K, H)
        val I = Array(6) { i -> DoubleArray(6) { j -> if (i == j) 1.0 else 0.0 } }
        val IminusKH = Array(6) { i -> DoubleArray(6) { j -> I[i][j] - KH[i][j] } }
        val newP = mul66(IminusKH, P)
        for (i in 0 until 6) {
            for (j in 0 until 6) {
                P[i][j] = 0.5 * (newP[i][j] + newP[j][i])
            }
        }
    }

    fun getStateSnapshot(): StateSnapshot {
        val age = lastGpsTimeMs?.let { last -> System.currentTimeMillis() - last }
        return StateSnapshot(
            xEast = x[0],
            yNorth = x[1],
            vxEast = x[2],
            vyNorth = x[3],
            bax = x[4],
            bay = x[5],
            lastGpsAgeMs = age,
        )
    }

    private fun dot(h: DoubleArray, x: DoubleArray): Double {
        var s = 0.0
        for (i in h.indices) s += h[i] * x[i]
        return s
    }

    private fun transpose66(a: Array<DoubleArray>): Array<DoubleArray> {
        val t = Array(6) { DoubleArray(6) }
        for (i in 0 until 6) for (j in 0 until 6) t[j][i] = a[i][j]
        return t
    }

    private fun mul66(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val out = Array(6) { DoubleArray(6) }
        for (i in 0 until 6) {
            for (j in 0 until 6) {
                var s = 0.0
                for (k in 0 until 6) s += a[i][k] * b[k][j]
                out[i][j] = s
            }
        }
        return out
    }

    private fun mul6m(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val m = b[0].size
        val out = Array(6) { DoubleArray(m) }
        for (i in 0 until 6) {
            for (j in 0 until m) {
                var s = 0.0
                for (k in 0 until 6) s += a[i][k] * b[k][j]
                out[i][j] = s
            }
        }
        return out
    }

    private fun mulm6m(h: Array<DoubleArray>, p: Array<DoubleArray>): Array<DoubleArray> {
        val m = h.size
        val out = Array(m) { DoubleArray(6) }
        for (i in 0 until m) {
            for (j in 0 until 6) {
                var s = 0.0
                for (k in 0 until 6) s += h[i][k] * p[k][j]
                out[i][j] = s
            }
        }
        return out
    }

    private fun transposem6(h: Array<DoubleArray>, n: Int): Array<DoubleArray> {
        val m = h.size
        val out = Array(n) { DoubleArray(m) }
        for (i in 0 until m) {
            for (j in 0 until n) {
                out[j][i] = h[i][j]
            }
        }
        return out
    }

    private fun mulmm(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val r = a.size
        val c = b[0].size
        val n = b.size
        val out = Array(r) { DoubleArray(c) }
        for (i in 0 until r) {
            for (j in 0 until c) {
                var s = 0.0
                for (k in 0 until n) s += a[i][k] * b[k][j]
                out[i][j] = s
            }
        }
        return out
    }

    private fun addmm(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val r = a.size
        val c = a[0].size
        val out = Array(r) { DoubleArray(c) }
        for (i in 0 until r) for (j in 0 until c) out[i][j] = a[i][j] + b[i][j]
        return out
    }

    private fun invSymmetric(s: Array<DoubleArray>): Array<DoubleArray> {
        val n = s.size
        val a = Array(n) { i -> s[i].copyOf() }
        val inv = Array(n) { DoubleArray(n) { 0.0 } }
        for (i in 0 until n) inv[i][i] = 1.0

        for (k in 0 until n) {
            val pivot = a[k][k]
            val safePivot = if (kotlin.math.abs(pivot) < 1e-12) 1e-12 else pivot

            for (j in 0 until n) {
                a[k][j] /= safePivot
                inv[k][j] /= safePivot
            }

            for (i in 0 until n) {
                if (i == k) continue
                val f = a[i][k]
                for (j in 0 until n) {
                    a[i][j] -= f * a[k][j]
                    inv[i][j] -= f * inv[k][j]
                }
            }
        }

        return inv
    }
}
