package com.turgay.executor

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.*
import android.widget.*

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var panel: LinearLayout

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createOverlay()
    }

    private fun createOverlay() {
        panel = LinearLayout(this)
        panel.orientation = LinearLayout.VERTICAL
        panel.setPadding(16, 12, 16, 12)
        panel.setBackgroundColor(Color.rgb(24, 19, 38))

        val title = TextView(this)
        title.text = "TURGAY EXECUTOR   [≡]"
        title.textSize = 19f
        title.setTextColor(Color.rgb(190, 140, 255))
        panel.addView(title)

        val editor = EditText(this)
        editor.hint = "-- Luau kodunu buraya yaz"
        editor.setTextColor(Color.WHITE)
        editor.setHintTextColor(Color.GRAY)
        editor.setBackgroundColor(Color.rgb(38, 32, 55))
        editor.gravity = Gravity.TOP
        editor.minLines = 7
        editor.setTextSize(13f)
        panel.addView(editor)

        val status = TextView(this)
        status.text = "Ready"
        status.setTextColor(Color.GREEN)
        panel.addView(status)

        val execute = Button(this)
        execute.text = "EXECUTE"
        panel.addView(execute)

        execute.setOnClickListener {
            status.text = "Bağımsız test modu: Roblox'a gönderilmedi."
        }

        val clear = Button(this)
        clear.text = "CLEAR"
        panel.addView(clear)
        clear.setOnClickListener {
            editor.text.clear()
            status.text = "Editor temizlendi"
        }

        val close = Button(this)
        close.text = "CLOSE"
        panel.addView(close)
        close.setOnClickListener {
            stopSelf()
        }

        val params = WindowManager.LayoutParams(
            650,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = 30
        params.y = 150

        title.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX
                    startY = event.rawY
                    initialX = params.x
                    initialY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - startX).toInt()
                    params.y = initialY + (event.rawY - startY).toInt()
                    wm.updateViewLayout(panel, params)
                    true
                }
                else -> true
            }
        }

        wm.addView(panel, params)
    }

    private var startX = 0f
    private var startY = 0f
    private var initialX = 0
    private var initialY = 0

    override fun onDestroy() {
        if (::panel.isInitialized && panel.isAttachedToWindow) {
            wm.removeView(panel)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
