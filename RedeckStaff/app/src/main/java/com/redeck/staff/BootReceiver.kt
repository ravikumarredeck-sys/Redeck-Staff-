package com.redeck.staff

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Starts the notification service again after the phone restarts. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) NotifyService.start(context)
    }
}
