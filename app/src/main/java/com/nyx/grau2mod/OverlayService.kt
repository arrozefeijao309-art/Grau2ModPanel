package com.nyx.grau2mod

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class OverlayService : Service() {
    private var wm: WindowManager? = null
    private var panel: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val inflater = LayoutInflater.from(this)
        panel = inflater.inflate(R.layout.overlay_panel, null)

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 180
        }

        bindActions(panel!!)
        wm?.addView(panel, params)
    }

    private fun bindActions(v: View) {
        v.findViewById<Button>(R.id.btnAddMoney).setOnClickListener {
            NativeBridge.setDirtyMoney(9_999_999)
        }
        v.findViewById<Button>(R.id.btnCompleteMissions).setOnClickListener {
            NativeBridge.completeAllMissions()
        }
        v.findViewById<Switch>(R.id.swStretch).setOnCheckedChangeListener { _, checked ->
            NativeBridge.setStretchScreen(checked)
        }
        v.findViewById<Button>(R.id.btnMandraka).setOnClickListener { NativeBridge.setCharacter(1) }
        v.findViewById<Button>(R.id.btnFlamenguista).setOnClickListener { NativeBridge.setCharacter(2) }
        v.findViewById<Button>(R.id.btnMotocaLoko).setOnClickListener { NativeBridge.setCharacter(3) }

        val fov = v.findViewById<SeekBar>(R.id.seekStretch)
        val fovLabel = v.findViewById<TextView>(R.id.txtStretchValue)
        fov.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = 0.75f + (progress / 100f) * 0.75f
                fovLabel.text = "Stretch: %.2f".format(value)
                NativeBridge.setAspectScale(value)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        v.findViewById<Button>(R.id.btnClose).setOnClickListener { stopSelf() }
    }

    override fun onDestroy() {
        try {
            if (panel != null) wm?.removeView(panel)
        } catch (_: Throwable) {
        }
        panel = null
        super.onDestroy()
    }
}
