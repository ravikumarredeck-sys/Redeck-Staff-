package com.redeck.staff

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Application
import android.os.Build

class RedeckApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(NotifyService.CH_ALERTS, "Enquiries, jobs and issues", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "New client enquiries, jobs and issues from the office" }
            )
            nm.createNotificationChannel(
                NotificationChannel(NotifyService.CH_STATUS, "Connection", NotificationManager.IMPORTANCE_MIN)
                    .apply { description = "Shows that Redeck is listening for updates" }
            )
        }
    }
}
