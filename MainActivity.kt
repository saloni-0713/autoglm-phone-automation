package com.example.phoneagent

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import java.util.*
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var deviceId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = getSharedPreferences("phone_agent_prefs", MODE_PRIVATE)
        deviceId = prefs.getString("device_id", null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString("device_id", it).apply()
        }

        val tv = findViewById<TextView>(R.id.tvDeviceId)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        tv.text = "Device ID: $deviceId"

        btnRegister.setOnClickListener {
            AgentWorker.registerDevice(this, deviceId)
        }

        // schedule periodic polling worker
        val workRequest = PeriodicWorkRequestBuilder<AgentWorker>(15, TimeUnit.MINUTES)
            .setInputData(workDataOf("device_id" to deviceId))
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("agent_poll", ExistingPeriodicWorkPolicy.KEEP, workRequest)
    }
}
