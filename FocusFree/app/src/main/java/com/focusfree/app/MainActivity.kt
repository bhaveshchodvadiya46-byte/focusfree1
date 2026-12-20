package com.focusfree.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var root: LinearLayout

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 48, 32, 32) }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() { super.onResume(); render() }

    private fun btn(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() } }

    private fun accessibilityOn(): Boolean {
        val s = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        return s.contains(packageName)
    }

    private fun render() {
        root.removeAllViews()
        root.addView(TextView(this).apply { text = "FocusFree"; textSize = 28f })
        if (!Usage.hasAccess(this))
            root.addView(btn("1. Allow Usage Access (for screen time)") {
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) })
        if (!accessibilityOn())
            root.addView(btn("2. Turn on FocusFree in Accessibility (for blocking)") {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })

        root.addView(Switch(this).apply {
            text = "Block Reels & Shorts"; setPadding(0, 24, 0, 24)
            isChecked = Prefs.blockShorts(this@MainActivity)
            setOnCheckedChangeListener { _, v -> Prefs.setBlockShorts(this@MainActivity, v) }
        })

        val left = Prefs.focusEnd(this) - System.currentTimeMillis()
        root.addView(TextView(this).apply {
            textSize = 18f
            text = if (left > 0) "Focus mode: ${left / 60000 + 1} min left" else "Focus mode: off"
        })
        val row = LinearLayout(this)
        for (m in listOf(25, 45, 60)) row.addView(btn("$m min") {
            Prefs.setFocusEnd(this, System.currentTimeMillis() + m * 60_000L); render() })
        row.addView(btn("Stop") { Prefs.setFocusEnd(this, 0L); render() })
        root.addView(row)

        root.addView(TextView(this).apply {
            text = "Apps (tap to set focus-block or daily limit)"; setPadding(0, 32, 0, 8)
        })
        val pm = packageManager
        val usage = if (Usage.hasAccess(this)) Usage.today(this) else emptyMap()
        val blocked = Prefs.blocked(this)
        val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName }.distinct().filter { it != packageName }
            .sortedByDescending { usage[it] ?: 0L }
        for (p in apps) {
            val name = pm.getApplicationLabel(pm.getApplicationInfo(p, 0)).toString()
            val lim = Prefs.limit(this, p)
            root.addView(TextView(this).apply {
                text = "$name\n${(usage[p] ?: 0L) / 60000}m today" +
                    (if (p in blocked) " · focus-blocked" else "") + (if (lim > 0) " · limit ${lim}m" else "")
                setPadding(0, 20, 0, 20)
                setOnClickListener { options(p, name) }
            })
        }
    }

    private fun options(p: String, name: String) {
        val mins = intArrayOf(0, 15, 30, 60, 120)
        AlertDialog.Builder(this).setTitle(name)
            .setItems(arrayOf("Toggle block during focus", "No daily limit", "15 min / day",
                "30 min / day", "1 hour / day", "2 hours / day")) { _, i ->
                if (i == 0) {
                    val s = Prefs.blocked(this)
                    if (!s.add(p)) s.remove(p)
                    Prefs.setBlocked(this, s)
                } else Prefs.setLimit(this, p, mins[i - 1])
                render()
            }.show()
    }
}
