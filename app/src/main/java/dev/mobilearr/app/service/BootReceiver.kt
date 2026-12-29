package dev.mobilearr.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.mobilearr.app.core.AppPreferences

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val prefs = AppPreferences(context)
            if (prefs.autoStartOnBoot) {
                ServerSupervisorService.sendCommand(
                    context = context,
                    action = ServerSupervisorService.ACTION_START_ALL,
                )
            }
        }
    }
}
