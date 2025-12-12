package com.example.safetyapp

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import android.widget.TextView

class SensorTestActivity : Activity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accel: Sensor? = null
    private var gyro: Sensor? = null

    private lateinit var txtStatus: TextView

    // thresholds
    private val jerkThreshold = 15f          // sudden spike
    private val stopThreshold = 2f           // low movement
    private val dragThreshold = 3f           // small continuous force

    private var dragCounter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_test)

        txtStatus = findViewById(R.id.txtStatus)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_GAME)
        sensorManager.registerListener(this, gyro, SensorManager.SENSOR_DELAY_GAME)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = event.values[0]
            val ay = event.values[1]
            val az = event.values[2]
            val magnitude = Math.sqrt((ax*ax + ay*ay + az*az).toDouble()).toFloat()

            // sudden jerk
            if (magnitude > jerkThreshold) {
                Log.e("MOTION", "JERK DETECTED: $magnitude")
                txtStatus.text = "JERK DETECTED"
            }

            // almost no movement → sudden stop
            if (magnitude < stopThreshold) {
                Log.e("MOTION", "SUDDEN STOP: $magnitude")
                txtStatus.text = "SUDDEN STOP DETECTED"
            }

            // dragging-like continuous movement
            if (magnitude in dragThreshold..jerkThreshold) {
                dragCounter++
                if (dragCounter > 15) {
                    Log.e("MOTION", "DRAGGING MOVEMENT DETECTED")
                    txtStatus.text = "DRAGGING DETECTED"
                    dragCounter = 0
                }
            } else {
                dragCounter = 0
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }
}
