package com.turgay.executor

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(30, 50, 30, 30)
        layout.setBackgroundColor(0xFF151020.toInt())

        val title = TextView(this)
        title.text = "TURGAY EXECUTOR"
        title.textSize = 26f
        title.setTextColor(0xFFB58AFF.toInt())
        layout.addView(title)

        val button = Button(this)
        button.text = "OVERLAY PENCERESİNİ AÇ"
        layout.addView(button)

        button.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                startService(Intent(this, OverlayService::class.java))
                finish()
            }
        }

        setContentView(layout)
    }
}
