package com.redeck.staff

import android.content.Context
import android.webkit.JavascriptInterface

/**
 * Lets the staff page hand its sign-in to the phone, so the notification service
 * can keep listening for enquiries, jobs and issues after the page is closed.
 */
class RedeckBridge(private val ctx: Context) {
    @JavascriptInterface
    fun saveSession(server: String, token: String) {
        if (server.isNotBlank()) AppPrefs.setServer(ctx, server)
        AppPrefs.setToken(ctx, token)
        NotifyService.start(ctx)
    }

    @JavascriptInterface
    fun clearSession() {
        AppPrefs.setToken(ctx, "")
    }
}
