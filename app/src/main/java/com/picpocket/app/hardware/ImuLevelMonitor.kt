package com.picpocket.app.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

data class ImuReading(
    val pitchDeg: Float,       // 0 = upright portrait wall/eye-level, 90 = flatlay facing table
    val rollDeg: Float,        // 0 = horizon level
    val shakeMagnitude: Float  // low = steady hand
)

/**
 * Streams smoothed camera orientation and micro-shake stability from Android IMU sensors.
 * Designed with graceful fallback when gyroscope/rotation vector is absent on budget devices.
 */
class ImuLevelMonitor(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    fun observe(): Flow<ImuReading> = callbackFlow {
        if (accelSensor == null) {
            trySend(ImuReading(pitchDeg = 0f, rollDeg = 0f, shakeMagnitude = 0f))
            awaitClose { }
            return@callbackFlow
        }

        var smoothedPitch = 0f
        var smoothedRoll = 0f
        var smoothedShake = 0f
        var lastEmitNs = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        val ax = event.values[0]
                        val ay = event.values[1]
                        val az = event.values[2]
                        val norm = sqrt(ax * ax + ay * ay + az * az).coerceAtLeast(0.001f)
                        val nx = ax / norm
                        val ny = ay / norm
                        val nz = az / norm

                        // Upright phone facing horizon: ay ~= 1, az ~= 0 -> pitch 0 deg.
                        // Flatlay facing straight down at table: az ~= 1, ay ~= 0 -> pitch 90 deg.
                        val rawPitch = Math.toDegrees(atan2(abs(nz).toDouble(), abs(ny).toDouble())).toFloat()
                        val rawRoll = Math.toDegrees(atan2(nx.toDouble(), ny.toDouble())).toFloat()
                            .coerceIn(-45f, 45f)

                        val alpha = 0.16f
                        smoothedPitch += alpha * (rawPitch - smoothedPitch)
                        smoothedRoll += alpha * (rawRoll - smoothedRoll)

                        if (gyroSensor == null) {
                            val linearDelta = abs(norm - SensorManager.GRAVITY_EARTH)
                            smoothedShake = 0.8f * smoothedShake + 0.2f * (linearDelta * 3.5f)
                        }
                    }
                    Sensor.TYPE_GYROSCOPE -> {
                        val wx = event.values[0]
                        val wy = event.values[1]
                        val wz = event.values[2]
                        val degPerSec = Math.toDegrees(
                            sqrt((wx * wx + wy * wy + wz * wz).toDouble())
                        ).toFloat()
                        smoothedShake = 0.78f * smoothedShake + 0.22f * degPerSec
                    }
                }

                val now = System.nanoTime()
                if (now - lastEmitNs >= 65_000_000L) {
                    lastEmitNs = now
                    trySend(
                        ImuReading(
                            pitchDeg = smoothedPitch,
                            rollDeg = smoothedRoll,
                            shakeMagnitude = smoothedShake
                        )
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        if (gyroSensor != null) {
            sensorManager.registerListener(listener, gyroSensor, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
