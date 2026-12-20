package com.focusfree.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class BlockActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(48, 48, 48, 48)
        }
        box.addView(TextView(this).apply { text = "Stay focused"; textSize = 28f; gravity = Gravity.CENTER })
        box.addView(TextView(this).apply {
            text = intent.getStringExtra("reason") ?: ""; textSize = 18f; gravity = Gravity.CENTER; setPadding(0, 24, 0, 48)
        })
        box.addView(Button(this).apply { text = "Go home"; setOnClickListener { goHome() } })
        setContentView(box)
    }
    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() = goHome()
}
