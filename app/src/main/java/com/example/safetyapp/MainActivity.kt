package com.example.safetyapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val startButton: Button = findViewById(R.id.startSafetyButton)
        val stopButton: Button = findViewById(R.id.stopSafetyButton)

        startButton.setOnClickListener {
            val intent = Intent(this, SafetyService::class.java)
            startForegroundService(intent)
        }

        stopButton.setOnClickListener {
            val intent = Intent(this, SafetyService::class.java)
            stopService(intent)
        }
    }
}


