package com.focusfree.app

import android.content.Context

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("ff", Context.MODE_PRIVATE)
    fun blocked(c: Context): MutableSet<String> = HashSet(sp(c).getStringSet("blocked", emptySet())!!)
    fun setBlocked(c: Context, s: Set<String>) = sp(c).edit().putStringSet("blocked", s).apply()
    fun limit(c: Context, pkg: String) = sp(c).getInt("lim_$pkg", 0)
    fun setLimit(c: Context, pkg: String, min: Int) = sp(c).edit().putInt("lim_$pkg", min).apply()
    fun focusEnd(c: Context) = sp(c).getLong("focusEnd", 0L)
    fun setFocusEnd(c: Context, t: Long) = sp(c).edit().putLong("focusEnd", t).apply()
    fun blockShorts(c: Context) = sp(c).getBoolean("shorts", true)
    fun setBlockShorts(c: Context, v: Boolean) = sp(c).edit().putBoolean("shorts", v).apply()
}
