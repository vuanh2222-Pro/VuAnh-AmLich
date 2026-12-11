package com.xiaomi.lunarweather

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val locationPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        LunarWeatherWidget.scheduleBackgroundSync(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("widget_prefs", MODE_PRIVATE)
        val tvLabel = findViewById<TextView>(R.id.tv_opacity_label)
        val seekOpacity = findViewById<SeekBar>(R.id.seek_opacity)
        val btnPin = findViewById<Button>(R.id.btn_pin_widget)
        val btnRefresh = findViewById<Button>(R.id.btn_refresh_now)

        val savedOpacity = prefs.getInt("glass_opacity", 35)
        seekOpacity.progress = savedOpacity
        tvLabel.text = "Độ mờ nền kính (Soft Glass): $savedOpacity%"

        seekOpacity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                tvLabel.text = "Độ mờ nền kính (Soft Glass): $progress%"
                prefs.edit().putInt("glass_opacity", progress).apply()
                refreshAllWidgets()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        btnPin.setOnClickListener {
            val mgr = AppWidgetManager.getInstance(this)
            val provider = ComponentName(this, LunarWeatherWidget::class.java)
            if (mgr.isRequestPinAppWidgetSupported) {
                mgr.requestPinAppWidget(provider, null, null)
            } else {
                Toast.makeText(this, "Vui lòng chụm 2 ngón tay trên màn hình chính để thêm Widget", Toast.LENGTH_LONG).show()
            }
        }

        btnRefresh.setOnClickListener {
            LunarWeatherWidget.scheduleBackgroundSync(this)
            Toast.makeText(this, "Đang đồng bộ thời tiết & lịch âm...", Toast.LENGTH_SHORT).show()
        }

        locationPermLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
        )
    }

    private fun refreshAllWidgets() {
        val mgr = AppWidgetManager.getInstance(this)
        val ids = mgr.getAppWidgetIds(ComponentName(this, LunarWeatherWidget::class.java))
        for (id in ids) {
            LunarWeatherWidget.updateWidgetUI(this, mgr, id)
        }
    }
}
