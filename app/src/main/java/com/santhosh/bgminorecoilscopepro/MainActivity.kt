package com.santhosh.bgminorecoilscopepro

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val requestOverlay = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(Color.rgb(14, 19, 27))
        }
        val title = TextView(this).apply {
            text = "BGMI NO RECOIL SCOPE PRO"
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val description = TextView(this).apply {
            text = "Floating sensitivity companion\n\nChoose your gun and scope, adjust your saved gyro/ADS reference values, and keep the panel visible while you play."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 28)
        }
        val start = Button(this).apply {
            text = "ENABLE FLOATING PANEL"
            setOnClickListener { enablePanel() }
        }
        val note = TextView(this).apply {
            text = "This app stores manual sensitivity profiles only. It does not control gameplay, inject touch inputs, or automatically remove recoil."
            textSize = 12f
            setTextColor(Color.rgb(160, 170, 184))
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }
        page.addView(title, LinearLayout.LayoutParams(-1, -2))
        page.addView(description, LinearLayout.LayoutParams(-1, -2))
        page.addView(start, LinearLayout.LayoutParams(-1, -2))
        page.addView(note, LinearLayout.LayoutParams(-1, -2))
        setContentView(page)
    }

    private fun enablePanel() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingPanelService::class.java))
        } else {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, requestOverlay)
        }
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestOverlay && Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingPanelService::class.java))
        }
    }
}
