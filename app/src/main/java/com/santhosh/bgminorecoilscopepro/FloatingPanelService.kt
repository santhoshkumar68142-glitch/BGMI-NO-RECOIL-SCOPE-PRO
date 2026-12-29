package com.santhosh.bgminorecoilscopepro

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class FloatingPanelService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: LinearLayout? = null
    private var content: LinearLayout? = null
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var valueLabel: TextView
    private lateinit var slider: SeekBar
    private lateinit var gunPicker: Spinner
    private lateinit var scopePicker: Spinner
    private val guns = listOf("M416", "AKM", "AUG", "Beryl M762", "UMP45", "DP-28", "SCAR-L", "ACE32")
    private val scopes = listOf("Red Dot / Holo", "2x", "3x", "4x", "6x", "8x")

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {
        if (panel != null) return
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 14)
            setBackgroundColor(Color.rgb(20, 27, 37))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = TextView(this).apply {
            text = "SCOPE PROFILE"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        val minimize = Button(this).apply {
            text = "—"
            setOnClickListener {
                content?.visibility = if (content?.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
        }
        val close = Button(this).apply {
            text = "×"
            setOnClickListener { stopSelf() }
        }
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(minimize, LinearLayout.LayoutParams(48, 44))
        header.addView(close, LinearLayout.LayoutParams(48, 44))
        header.setOnTouchListener { _, event -> dragPanel(event) }

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(2, 10, 2, 0)
        }
        content = body
        body.addView(label("GUN"))
        gunPicker = spinner(guns)
        body.addView(gunPicker)
        body.addView(label("SCOPE"))
        scopePicker = spinner(scopes)
        body.addView(scopePicker)
        body.addView(label("MANUAL SENSITIVITY REFERENCE"))
        valueLabel = label("Value: 150")
        body.addView(valueLabel)
        slider = SeekBar(this).apply {
            max = 400
            progress = 150
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    valueLabel.text = "Value: ${progress.coerceAtLeast(1)}"
                    if (fromUser) saveValue()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        body.addView(slider)
        val save = Button(this).apply {
            text = "SAVE PROFILE"
            setOnClickListener {
                saveValue()
                Toast.makeText(this@FloatingPanelService, "Profile saved on this device", Toast.LENGTH_SHORT).show()
            }
        }
        body.addView(save)
        body.addView(label("Manual reference only • No gameplay automation"))
        outer.addView(header)
        outer.addView(body)
        panel = outer

        params = WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.82f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 18
            y = 150
        }
        windowManager.addView(outer, params)
        val changed = { _: Any? -> loadValue() }
        gunPicker.onItemSelectedListener = SimpleItemSelectedListener { loadValue() }
        scopePicker.onItemSelectedListener = SimpleItemSelectedListener { loadValue() }
        loadValue()
    }

    private fun label(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 12f
        setTextColor(Color.rgb(190, 202, 218))
        setPadding(2, 7, 2, 5)
    }

    private fun spinner(items: List<String>): Spinner = Spinner(this).apply {
        adapter = ArrayAdapter(this@FloatingPanelService, android.R.layout.simple_spinner_dropdown_item, items)
    }

    private fun key(): String = "value_${gunPicker.selectedItem}_${scopePicker.selectedItem}"

    private fun loadValue() {
        if (!::slider.isInitialized || !::gunPicker.isInitialized || !::scopePicker.isInitialized) return
        val stored = getSharedPreferences("scope_profiles", MODE_PRIVATE).getInt(key(), 150)
        slider.progress = stored.coerceIn(1, 400)
        valueLabel.text = "Value: ${slider.progress}"
    }

    private fun saveValue() {
        if (::slider.isInitialized && ::gunPicker.isInitialized && ::scopePicker.isInitialized) {
            getSharedPreferences("scope_profiles", MODE_PRIVATE).edit().putInt(key(), slider.progress).apply()
        }
    }

    private fun dragPanel(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                dragStartX = event.rawX
                dragStartY = event.rawY
                startX = params.x
                startY = params.y
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                params.x = startX - (event.rawX - dragStartX).toInt()
                params.y = startY + (event.rawY - dragStartY).toInt()
                panel?.let { windowManager.updateViewLayout(it, params) }
                return true
            }
        }
        return true
    }

    private var dragStartX = 0f
    private var dragStartY = 0f
    private var startX = 0
    private var startY = 0

    override fun onDestroy() {
        panel?.let {
            try { windowManager.removeView(it) } catch (_: Exception) {}
        }
        panel = null
        super.onDestroy()
    }
}
