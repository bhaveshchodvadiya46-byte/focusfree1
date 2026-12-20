package com.focusfree.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class BlockerService : AccessibilityService() {
    private val IG = "com.instagram.android"
    private val YT = "com.google.android.youtube"
    private var lastShortsCheck = 0L
    private var usage: Map<String, Long> = emptyMap()
    private var usageAt = 0L

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        val pkg = e?.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui") return

        if (Prefs.blockShorts(this) && (pkg == IG || pkg == YT)) {
            val now = System.currentTimeMillis()
            if (now - lastShortsCheck > 400) {
                lastShortsCheck = now
                if (inShorts(pkg)) performGlobalAction(GLOBAL_ACTION_BACK)
            }
        }
        val reason = blockReason(pkg)
        if (reason != null) {
            startActivity(Intent(this, BlockActivity::class.java)
                .putExtra("reason", reason).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun blockReason(pkg: String): String? {
        if (System.currentTimeMillis() < Prefs.focusEnd(this) && pkg in Prefs.blocked(this))
            return "Focus mode is on."
        val lim = Prefs.limit(this, pkg)
        if (lim > 0 && Usage.hasAccess(this)) {
            val now = System.currentTimeMillis()
            if (now - usageAt > 20_000) { usage = Usage.today(this); usageAt = now }
            if ((usage[pkg] ?: 0L) / 60000 >= lim) return "Daily limit of $lim min reached."
        }
        return null
    }

    // View IDs can change when Instagram/YouTube update; edit these lists if blocking stops working.
    private fun inShorts(pkg: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val ids = if (pkg == IG)
            listOf("com.instagram.android:id/clips_viewer_view_pager",
                   "com.instagram.android:id/clips_viewer_fragment_container")
        else
            listOf("com.google.android.youtube:id/reel_recycler",
                   "com.google.android.youtube:id/reel_player_page_container")
        return ids.any { root.findAccessibilityNodeInfosByViewId(it).isNotEmpty() }
    }

    override fun onInterrupt() {}
}
