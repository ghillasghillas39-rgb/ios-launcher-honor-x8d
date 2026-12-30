package com.ioslauncher.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ioslauncher.app.LockScreenActivity
import com.ioslauncher.app.util.LauncherPrefs

class ScreenLockReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_SCREEN_OFF && LauncherPrefs.isLockScreenEnabled(context)) {
            val lockIntent = Intent(context, LockScreenActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION
                )
            }
            try {
                context.startActivity(lockIntent)
            } catch (_: Exception) {
            }
        }
    }
}
