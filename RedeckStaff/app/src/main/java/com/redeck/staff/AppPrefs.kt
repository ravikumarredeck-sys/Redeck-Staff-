package com.redeck.staff

import android.content.Context

/** Stores the office server address, the sign-in token and the last notification received. */
object AppPrefs {
    private const val FILE = "redeck"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun server(ctx: Context): String? = prefs(ctx).getString("server", null)?.takeIf { it.isNotBlank() }

    fun setServer(ctx: Context, raw: String) {
        prefs(ctx).edit().putString("server", normalize(raw)).apply()
    }

    fun token(ctx: Context): String = prefs(ctx).getString("token", "") ?: ""

    fun setToken(ctx: Context, token: String) {
        prefs(ctx).edit().putString("token", token).apply()
    }

    fun after(ctx: Context): Int = prefs(ctx).getInt("after", -1)

    fun setAfter(ctx: Context, value: Int) {
        prefs(ctx).edit().putInt("after", value).apply()
    }

    /** "192.168.0.47" becomes "http://192.168.0.47:47615"; a full address is kept as typed. */
    fun normalize(raw: String): String {
        var s = raw.trim().trimEnd('/')
        if (s.isEmpty()) return s
        if (!s.startsWith("http://") && !s.startsWith("https://")) s = "http://$s"
        val afterScheme = s.substringAfter("://")
        if (s.startsWith("http://") && !afterScheme.contains(":")) s = "$s:47615"
        return s
    }
}
