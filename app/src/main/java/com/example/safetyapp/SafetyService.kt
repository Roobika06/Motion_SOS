package com.example.safetyapp

import android.app.*
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.util.Log

class SafetyService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accel: Sensor? = null

    // thresholds
    private val jerkThreshold = 15f
    private val stopThreshold = 2f
    private val dragThreshold = 3f

    private var dragCounter = 0

    override fun onCreate() {
        super.onCreate()
        startForegroundServiceNotification()
        setupSensors()
    }

    private fun setupSensors() {
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_GAME)
    }

    private fun startForegroundServiceNotification() {
        val channelId = "safety_service_channel"
        val channelName = "Safety Background Service"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, channelName, NotificationManager.IMPORTANCE_MIN
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Safety Mode Active")
            .setContentText("Monitoring movement…")
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()

        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onSensorChanged(event: android.hardware.SensorEvent?) {
        if (event == null) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = event.values[0]
            val ay = event.values[1]
            val az = event.values[2]
            val magnitude = Math.sqrt((ax*ax + ay*ay + az*az).toDouble()).toFloat()

            when {
                magnitude > jerkThreshold -> {
                    Log.e("MOTION", "JERK DETECTED")
                }

                magnitude < stopThreshold -> {
                    Log.e("MOTION", "SUDDEN STOP DETECTED")
                }

                magnitude in dragThreshold..jerkThreshold -> {
                    dragCounter++
                    if (dragCounter > 15) {
                        Log.e("MOTION", "DRAGGING DETECTED")
                        dragCounter = 0
                    }
                }

                else -> {
                    dragCounter = 0
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}



