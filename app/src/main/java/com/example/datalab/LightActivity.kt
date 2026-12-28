package com.example.datalab

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.datalab.databinding.ActivityLightBinding

class LightActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityLightBinding
    private lateinit var sensorManager: SensorManager
    private var light: Sensor? = null
    private var isDark = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLightBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        // 1. Obtain SensorManager
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        // 2. Get the sensor object
        light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (light == null) binding.tvLux.text = getString(R.string.no_light_sensor)
        applyTheme()
    }

    override fun onResume() {
        super.onResume()
        // 3. Register listener in onResume()
        light?.also {
            sensorManager.registerListener(
                this, it, SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    override fun onPause() {
        super.onPause()
        // 4. Unregister listener in onPause()
        sensorManager.unregisterListener(this)
    }

    // 5. Handle sensor events
    override fun onSensorChanged(event: SensorEvent) {
        val lux = event.values[0]
        Log.d("LightLab", "lux = $lux")
        binding.tvLux.text = getString(R.string.lux_reading, lux)
        val newDark = decideDark(lux)
        if (newDark != isDark) {
            isDark = newDark
            applyTheme()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    // Modified decideDark() with two thresholds (hysteresis) — Q3
    private fun decideDark(lux: Float): Boolean = when {
        lux < 40f -> true
        lux > 60f -> false
        else -> isDark
    }

    private fun applyTheme() {
        val background = if (isDark) Color.BLACK else Color.WHITE
        val foreground = if (isDark) Color.WHITE else Color.BLACK
        binding.root.setBackgroundColor(background)
        binding.tvLux.setTextColor(foreground)
        binding.tvTheme.setTextColor(foreground)
        binding.tvTheme.text = getString(if (isDark) R.string.dark_theme else R.string.light_theme)
    }
}