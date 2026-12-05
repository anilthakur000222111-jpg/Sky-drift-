package com.example.game

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

/**
 * Hardware accelerometer controller for smooth, optional tilt-to-steer gameplay.
 * Applies a low-pass filter and subtle center deadzone to prevent jitter while preserving
 * instant drag-steering and double-tap sky flight controls.
 */
class TiltSensorController(
    context: Context,
    private val onTiltNormalized: (Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var filteredX = 0f
    private var registered = false

    val isSensorAvailable: Boolean get() = accelerometer != null

    fun start() {
        if (registered || accelerometer == null) return
        sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        registered = true
    }

    fun stop() {
        if (!registered) return
        sensorManager?.unregisterListener(this)
        registered = false
        filteredX = 0f
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        // In portrait orientation, tilting phone right yields negative X; invert so right tilt = +X
        val rawX = -event.values[0]
        filteredX += (rawX - filteredX) * 0.25f

        val deadzone = 0.45f
        val effective = if (abs(filteredX) < deadzone) {
            0f
        } else {
            val signed = if (filteredX > 0f) filteredX - deadzone else filteredX + deadzone
            (signed / 4.2f).coerceIn(-1f, 1f)
        }
        onTiltNormalized(effective)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
