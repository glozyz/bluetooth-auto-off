package com.example.bttimer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity() {

    private var timer: CountDownTimer? = null
    private var isRunning = false
    private lateinit var tvTimer: TextView
    private lateinit var tvStatus: TextView
    private lateinit var slider: Slider
    private lateinit var btnAction: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTimer = findViewById(R.id.tvTimer)
        tvStatus = findViewById(R.id.tvStatus)
        slider = findViewById(R.id.sliderMinutes)
        btnAction = findViewById(R.id.btnAction)

        requestPermissionsIfNeeded()

        slider.addOnChangeListener { _, value, _ ->
            if (!isRunning) {
                tvTimer.text = String.format("%02d:00", value.toInt())
            }
        }

        btnAction.setOnClickListener {
            if (isRunning) stopTimer() else startTimer(slider.value.toLong())
        }
    }

    private fun startTimer(minutes: Long) {
        isRunning = true
        slider.isEnabled = false
        btnAction.text = "СТОП"
        btnAction.setBackgroundColor(0xFFE55353.toInt())
        tvStatus.text = "Таймер идёт..."

        timer = object : CountDownTimer(minutes * 60 * 1000L, 1000L) {
            override fun onTick(ms: Long) {
                val m = (ms / 1000) / 60
                val s = (ms / 1000) % 60
                tvTimer.text = String.format("%02d:%02d", m, s)
            }

            override fun onFinish() {
                disableBluetooth()
                stopTimer()
                tvStatus.text = "Готово! Bluetooth выключен."
            }
        }.start()
    }

    private fun stopTimer() {
        timer?.cancel()
        isRunning = false
        slider.isEnabled = true
        btnAction.text = "СТАРТ"
        btnAction.setBackgroundColor(0xFF6C8EFF.toInt())
        tvTimer.text = String.format("%02d:00", slider.value.toInt())
        tvStatus.text = "Выбери время и жми Старт"
    }

    @SuppressLint("MissingPermission")
    private fun disableBluetooth() {
        val manager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val adapter: BluetoothAdapter? = manager.adapter
        if (adapter == null || !adapter.isEnabled) return

        val turnedOff = try {
            @Suppress("DEPRECATION")
            adapter.disable()
        } catch (e: Exception) {
            false
        }

        if (!turnedOff) {
            Toast.makeText(this, "Android требует подтверждения — выключи тумблер", Toast.LENGTH_LONG).show()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
            } else {
                startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            }
        }
    }

    private fun requestPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 1)
            }
        }
    }
}
