package com.ros2mobile.fusion

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.ros2mobile.fusion.databinding.ActivityMainBinding
import com.ros2mobile.fusion.fusion.Ekf2Fusion
import com.ros2mobile.fusion.fusion.Geo
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityMainBinding

    private lateinit var sensorManager: SensorManager
    private var rotationVectorSensor: Sensor? = null
    private var linearAccelSensor: Sensor? = null

    private val rotationMatrix = FloatArray(9)
    private val orientationRads = FloatArray(3)

    private var lastLinearAccelNs: Long? = null

    private val ekf = Ekf2Fusion()

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            onGpsLocation(loc)
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { _ ->
        startLocationUpdatesIfPermitted()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        linearAccelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)

        ensurePermissions()
    }

    override fun onResume() {
        super.onResume()
        rotationVectorSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        linearAccelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        startLocationUpdatesIfPermitted()
        updateStatus()
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun ensurePermissions() {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    private fun startLocationUpdatesIfPermitted() {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            return
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 500L)
            .setMinUpdateIntervalMillis(200L)
            .setWaitForAccurateLocation(false)
            .build()

        fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationRads)
                updateAttitudeUi()
            }

            Sensor.TYPE_LINEAR_ACCELERATION -> {
                val nowNs = event.timestamp
                val prevNs = lastLinearAccelNs
                lastLinearAccelNs = nowNs

                if (prevNs != null) {
                    val dt = (nowNs - prevNs) / 1e9
                    val axDevice = event.values[0].toDouble()
                    val ayDevice = event.values[1].toDouble()
                    val azDevice = event.values[2].toDouble()

                    val enu = Geo.deviceLinearAccelToEnu(axDevice, ayDevice, azDevice, rotationMatrix)
                    ekf.predict(axEast = enu.first, ayNorth = enu.second, dtSec = dt)
                    updateEkfUi()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // no-op
    }

    private fun onGpsLocation(loc: Location) {
        if (!ekf.hasOrigin()) {
            ekf.setOrigin(latDeg = loc.latitude, lonDeg = loc.longitude)
        }

        val enu = ekf.latLonToEnuMeters(loc.latitude, loc.longitude)

        val speed = if (loc.hasSpeed()) loc.speed.toDouble() else null
        val bearing = if (loc.hasBearing()) loc.bearing.toDouble() else null
        val vel = if (speed != null && bearing != null) {
            Geo.speedBearingToEnu(speedMps = speed, bearingDeg = bearing)
        } else {
            null
        }

        ekf.updateWithGps(
            xEast = enu.first,
            yNorth = enu.second,
            vxEast = vel?.first,
            vyNorth = vel?.second,
            posAccuracyM = if (loc.hasAccuracy()) loc.accuracy.toDouble() else null,
            tMs = loc.time,
        )

        runOnUiThread {
            val acc = if (loc.hasAccuracy()) "±${loc.accuracy.roundToInt()}m" else "n/a"
            val spd = if (loc.hasSpeed()) "${loc.speed}" else "n/a"
            binding.gpsText.text = buildString {
                append("GPS\n")
                append("lat=${loc.latitude}\n")
                append("lon=${loc.longitude}\n")
                append("acc=$acc\n")
                append("speed=$spd\n")
            }
        }

        updateStatus()
        updateEkfUi()
    }

    private fun updateStatus() {
        runOnUiThread {
            val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
            val perm = when {
                fine == PackageManager.PERMISSION_GRANTED -> "FINE"
                coarse == PackageManager.PERMISSION_GRANTED -> "COARSE"
                else -> "NONE"
            }

            val origin = if (ekf.hasOrigin()) "set" else "not set"
            binding.statusText.text = "Status\nlocationPermission=$perm\norigin=$origin"
        }
    }

    private fun updateAttitudeUi() {
        val yaw = orientationRads[0]
        val pitch = orientationRads[1]
        val roll = orientationRads[2]

        runOnUiThread {
            binding.attitudeText.text = buildString {
                append("Attitude (from rotation vector)\n")
                append("yaw(rad)=$yaw\n")
                append("pitch(rad)=$pitch\n")
                append("roll(rad)=$roll\n")
            }
        }
    }

    private fun updateEkfUi() {
        val s = ekf.getStateSnapshot()
        runOnUiThread {
            binding.ekfText.text = buildString {
                append("EKF2-style (local ENU)\n")
                append("xEast(m)=${"%.2f".format(s.xEast)}\n")
                append("yNorth(m)=${"%.2f".format(s.yNorth)}\n")
                append("vxEast(m/s)=${"%.2f".format(s.vxEast)}\n")
                append("vyNorth(m/s)=${"%.2f".format(s.vyNorth)}\n")
                append("bax(m/s^2)=${"%.4f".format(s.bax)}\n")
                append("bay(m/s^2)=${"%.4f".format(s.bay)}\n")
                append("lastGpsAge(ms)=${s.lastGpsAgeMs}\n")
            }

            binding.debugText.text = ""
        }
    }
}
