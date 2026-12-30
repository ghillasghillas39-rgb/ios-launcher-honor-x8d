package com.ioslauncher.app

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ioslauncher.app.model.SystemStatus
import com.ioslauncher.app.service.IosNotificationListener
import com.ioslauncher.app.ui.IosLockScreen
import com.ioslauncher.app.util.LauncherPrefs
import com.ioslauncher.app.util.SystemHelper
import kotlinx.coroutines.delay

class LockScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenWindow()

        setContent {
            val wallpaper = remember { LauncherPrefs.getWallpaper(this) }
            val dynamicIsland = remember { LauncherPrefs.isDynamicIslandEnabled(this) }
            var status by remember { mutableStateOf(SystemHelper.readSystemStatus(this, SystemStatus())) }
            var hasPermission by remember { mutableStateOf(IosNotificationListener.isPermissionGranted(this)) }
            val notifications by IosNotificationListener.notifications.collectAsState()

            LaunchedEffect(Unit) {
                while (true) {
                    status = SystemHelper.readSystemStatus(this@LockScreenActivity, status)
                    hasPermission = IosNotificationListener.isPermissionGranted(this@LockScreenActivity)
                    delay(5000L)
                }
            }

            IosLockScreen(
                wallpaper = wallpaper,
                status = status,
                notifications = notifications,
                showDynamicIsland = dynamicIsland,
                isNotificationCenterMode = false,
                onUnlock = { finish() },
                onToggleFlashlight = {
                    val next = !status.isFlashlightOn
                    val ok = SystemHelper.toggleFlashlight(this, next)
                    status = status.copy(isFlashlightOn = if (ok) next else status.isFlashlightOn)
                },
                onOpenCamera = { SystemHelper.openCamera(this) },
                onDismissNotification = { IosNotificationListener.dismissNotification(it) },
                onClearAllNotifications = { IosNotificationListener.clearAll() },
                onGrantNotificationAccess = { SystemHelper.openNotificationListenerSettings(this) },
                hasNotificationPermission = hasPermission
            )
        }
    }

    private fun configureLockScreenWindow() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }
}
