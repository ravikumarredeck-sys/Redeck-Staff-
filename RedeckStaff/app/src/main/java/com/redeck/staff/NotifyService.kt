package com.redeck.staff

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Keeps a connection open to the office computer ("long poll") and shows a notification
 * when a new enquiry, job or issue arrives. It uses the sign-in token the staff page saved.
 * When the phone is offline it simply waits and tries again.
 */
class NotifyService : Service() {

    @Volatile
    private var running = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this, STATUS_ID, statusNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
        if (!running) {
            running = true
            Thread { loop() }.apply { isDaemon = true; start() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        running = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun loop() {
        var failures = 0
        while (running) {
            val server = AppPrefs.server(this)
            val token = AppPrefs.token(this)
            if (server == null || token.isBlank()) {
                sleep(15_000)
                continue
            }
            try {
                val after = AppPrefs.after(this)
                val firstRun = after < 0
                val body = get(
                    "$server/api/notify?after=${if (firstRun) 0 else after}&wait=${if (firstRun) 0 else 25}",
                    token
                )
                if (body == null) {
                    // signed out on the office side: wait for a new sign-in
                    sleep(30_000)
                    continue
                }
                val json = JSONObject(body)
                val last = json.optInt("last", if (firstRun) 0 else after)
                if (!firstRun) {
                    val items = json.optJSONArray("items")
                    if (items != null) {
                        for (i in 0 until items.length()) show(items.getJSONObject(i))
                    }
                }
                AppPrefs.setAfter(this, if (firstRun) last else maxOf(last, after))
                failures = 0
            } catch (e: Exception) {
                // no connection to the office: back off and try again later
                failures++
                sleep(minOf(60_000L, 3_000L * failures))
            }
        }
    }

    /** Returns null when the office does not accept the sign-in. */
    private fun get(url: String, token: String): String? {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 10_000
        c.readTimeout = 45_000
        c.setRequestProperty("X-Session", token)
        return try {
            if (c.responseCode == 401 || c.responseCode == 403) null
            else c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    private fun show(item: JSONObject) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val kind = item.optString("kind", "Redeck")
        val text = item.optString("title", "")
        val n = NotificationCompat.Builder(this, CH_ALERTS)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(kind)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        NotificationManagerCompat.from(this).notify(ALERT_BASE + item.optInt("id", 0), n)
    }

    private fun statusNotification() =
        NotificationCompat.Builder(this, CH_STATUS)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle("Redeck Staff")
            .setContentText("Listening for new enquiries, jobs and issues")
            .setOngoing(true)
            .setSilent(true)
            .build()

    private fun sleep(ms: Long) {
        try {
            Thread.sleep(ms)
        } catch (e: InterruptedException) {
            running = false
        }
    }

    companion object {
        const val CH_ALERTS = "redeck_alerts"
        const val CH_STATUS = "redeck_status"
        private const val STATUS_ID = 1
        private const val ALERT_BASE = 2000

        fun start(ctx: Context) {
            if (AppPrefs.server(ctx) == null) return
            ContextCompat.startForegroundService(ctx, Intent(ctx, NotifyService::class.java))
        }
    }
}
