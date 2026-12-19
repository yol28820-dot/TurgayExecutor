package com.turgay.executor

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.widget.*

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var panel: LinearLayout

    private var startX = 0f
    private var startY = 0f
    private var initialX = 0
    private var initialY = 0

    private fun bg(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createOverlay()
    }

    private fun createOverlay() {

        val screen = resources.displayMetrics
        val width = (screen.widthPixels * 0.88f).toInt()
            .coerceAtMost(dp(560))
        val height = (screen.heightPixels * 0.72f).toInt()
            .coerceAtLeast(dp(300))

        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = bg(Color.rgb(19, 16, 31), dp(16).toFloat())
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(4), dp(10))
        }

        val title = TextView(this).apply {
            text = "TURGAY EXECUTOR"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(190, 145, 255))
        }

        header.addView(title, LinearLayout.LayoutParams(0, dp(42), 1f))

        val close = TextView(this).apply {
            text = "✕"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = bg(Color.rgb(100, 38, 55), dp(10).toFloat())
        }

        header.addView(close, LinearLayout.LayoutParams(dp(42), dp(42)))
        panel.addView(header)

        close.setOnClickListener {
            stopSelf()
        }

        // STATUS
        val status = TextView(this).apply {
            text = "● READY  |  Independent test mode"
            textSize = 11f
            setTextColor(Color.rgb(120, 220, 160))
            setPadding(dp(8), dp(5), dp(8), dp(10))
        }

        panel.addView(status)

        // EDITOR
        val editor = EditText(this).apply {
            hint = "-- Luau kodunu buraya yaz..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.rgb(110, 105, 125))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(29, 25, 43))
            minLines = 5
            isVerticalScrollBarEnabled = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }

        panel.addView(
            editor,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply {
                bottomMargin = dp(12)
            }
        )

        // BUTTONS
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val execute = Button(this).apply {
            text = "EXECUTE"
            setTextColor(Color.WHITE)
            background = bg(Color.rgb(115, 65, 190), dp(10).toFloat())
        }

        val clear = Button(this).apply {
            text = "CLEAR"
            setTextColor(Color.WHITE)
            background = bg(Color.rgb(65, 58, 82), dp(10).toFloat())
        }

        buttons.addView(
            execute,
            LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                marginEnd = dp(6)
            }
        )

        buttons.addView(
            clear,
            LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                marginStart = dp(6)
            }
        )

        panel.addView(buttons)

        execute.setOnClickListener {
            status.text = "● TEST MODE: Roblox'a gönderilmedi."
        }

        clear.setOnClickListener {
            editor.text.clear()
            status.text = "● EDITOR CLEARED"
        }

        val params = WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = dp(20)
        params.y = dp(100)

        header.setOnTouchListener { _, event ->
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

                else -> false
            }
        }

        wm.addView(panel, params)
    }

    override fun onDestroy() {
        if (::panel.isInitialized && panel.isAttachedToWindow) {
            wm.removeView(panel)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
