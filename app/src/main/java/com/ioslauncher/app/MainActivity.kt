package com.ioslauncher.app

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ioslauncher.app.data.AppRepository
import com.ioslauncher.app.model.AppInfo
import com.ioslauncher.app.model.LauncherOverlay
import com.ioslauncher.app.model.ShortcutType
import com.ioslauncher.app.model.SystemStatus
import com.ioslauncher.app.service.IosNotificationListener
import com.ioslauncher.app.service.ScreenLockReceiver
import com.ioslauncher.app.ui.IosControlCenterOverlay
import com.ioslauncher.app.ui.IosHomeScreen
import com.ioslauncher.app.ui.IosLauncherSettingsOverlay
import com.ioslauncher.app.ui.IosLockScreen
import com.ioslauncher.app.ui.IosSpotlightOverlay
import com.ioslauncher.app.ui.IosWallpaperBackground
import com.ioslauncher.app.util.LauncherPrefs
import com.ioslauncher.app.util.SystemHelper
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val screenReceiver = ScreenLockReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, filter)

        setContent {
            IosLauncherRoot(activity = this)
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        IosNotificationListener.refresh()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(screenReceiver)
        } catch (_: Exception) {
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}

@Composable
private fun IosLauncherRoot(activity: ComponentActivity) {
    val context = LocalContext.current

    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var wallpaper by remember { mutableStateOf(LauncherPrefs.getWallpaper(context)) }
    var lockScreenEnabled by remember { mutableStateOf(LauncherPrefs.isLockScreenEnabled(context)) }
    var dynamicIslandEnabled by remember { mutableStateOf(LauncherPrefs.isDynamicIslandEnabled(context)) }
    var showLabels by remember { mutableStateOf(LauncherPrefs.isShowLabels(context)) }
    var status by remember { mutableStateOf(SystemStatus(brightness = SystemHelper.readSystemBrightness(context))) }
    var overlay by remember { mutableStateOf(LauncherOverlay.NONE) }
    var hasNotifPermission by remember { mutableStateOf(IosNotificationListener.isPermissionGranted(context)) }
    var isDefaultLauncher by remember { mutableStateOf(SystemHelper.isDefaultLauncher(context)) }
    var canWriteSettings by remember { mutableStateOf(SystemHelper.canWriteSettings(context)) }
    var mediaInfo by remember { mutableStateOf(com.ioslauncher.app.model.MediaInfo()) }

    val notifications by IosNotificationListener.notifications.collectAsState()
    val bannerNotification by IosNotificationListener.latestBanner.collectAsState()

    // Load installed apps once
    LaunchedEffect(Unit) {
        apps = AppRepository.loadInstalledApps(context)
        if (!hasNotifPermission) {
            IosNotificationListener.addDemoNotifications()
        }
    }

    // Periodically refresh system status & live media info on IO thread (zero Main-thread stutter)
    LaunchedEffect(Unit) {
        while (true) {
            val fresh = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                arrayOf(
                    SystemHelper.readSystemStatus(context, status),
                    IosNotificationListener.isPermissionGranted(context),
                    SystemHelper.isDefaultLauncher(context),
                    SystemHelper.canWriteSettings(context),
                    SystemHelper.getCurrentMediaInfo(context)
                )
            }
            @Suppress("UNCHECKED_CAST")
            status = (fresh[0] as SystemStatus).copy(brightness = status.brightness)
            hasNotifPermission = fresh[1] as Boolean
            isDefaultLauncher = fresh[2] as Boolean
            canWriteSettings = fresh[3] as Boolean
            mediaInfo = fresh[4] as com.ioslauncher.app.model.MediaInfo
            delay(3500L)
        }
    }

    // Clear Dynamic Island banner after 4.2s
    LaunchedEffect(bannerNotification) {
        if (bannerNotification != null) {
            delay(4200L)
            IosNotificationListener.clearBanner()
        }
    }

    // Back button closes overlays; never exits the launcher
    BackHandler {
        if (overlay != LauncherOverlay.NONE) {
            overlay = LauncherOverlay.NONE
        }
    }

    val handleAppClick: (AppInfo) -> Unit = { app ->
        when (app.shortcutType) {
            ShortcutType.LOCK_SCREEN -> overlay = LauncherOverlay.LOCK_SCREEN
            ShortcutType.SETTINGS -> overlay = LauncherOverlay.LAUNCHER_SETTINGS
            ShortcutType.CONTROL_CENTER -> overlay = LauncherOverlay.CONTROL_CENTER
            null -> SystemHelper.launchApp(context, app)
        }
    }

    val toggleFlashlight: () -> Unit = {
        val next = !status.isFlashlightOn
        val ok = SystemHelper.toggleFlashlight(context, next)
        status = status.copy(isFlashlightOn = if (ok) next else status.isFlashlightOn)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Shared wallpaper layer
        IosWallpaperBackground(style = wallpaper)

        // iOS Home Screen + Dock + App Library
        IosHomeScreen(
            apps = apps,
            status = status,
            notifications = notifications,
            bannerNotification = if (overlay == LauncherOverlay.NONE) bannerNotification else null,
            showDynamicIsland = dynamicIslandEnabled,
            showLabels = showLabels,
            isDefaultLauncher = isDefaultLauncher,
            onSetDefaultLauncher = { SystemHelper.openHomeLauncherPicker(context) },
            onAppClick = handleAppClick,
            onPullDownNotifications = { overlay = LauncherOverlay.NOTIFICATION_CENTER },
            onPullDownControlCenter = { overlay = LauncherOverlay.CONTROL_CENTER },
            onOpenSearch = { overlay = LauncherOverlay.SPOTLIGHT_SEARCH },
            onOpenLockScreen = { overlay = LauncherOverlay.LOCK_SCREEN },
            onOpenSettings = { overlay = LauncherOverlay.LAUNCHER_SETTINGS }
        )

        // iOS Lock Screen (slides up smoothly on unlock)
        AnimatedVisibility(
            visible = overlay == LauncherOverlay.LOCK_SCREEN,
            enter = slideInVertically { -it / 4 } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            IosLockScreen(
                wallpaper = wallpaper,
                status = status,
                notifications = notifications,
                showDynamicIsland = dynamicIslandEnabled,
                isNotificationCenterMode = false,
                onUnlock = { overlay = LauncherOverlay.NONE },
                onToggleFlashlight = toggleFlashlight,
                onOpenCamera = { SystemHelper.openCamera(context) },
                onDismissNotification = { IosNotificationListener.dismissNotification(it) },
                onClearAllNotifications = { IosNotificationListener.clearAll() },
                onGrantNotificationAccess = { SystemHelper.openNotificationListenerSettings(context) },
                hasNotificationPermission = hasNotifPermission
            )
        }

        // iOS Notification Center (pull down from top-left)
        AnimatedVisibility(
            visible = overlay == LauncherOverlay.NOTIFICATION_CENTER,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            IosLockScreen(
                wallpaper = wallpaper,
                status = status,
                notifications = notifications,
                showDynamicIsland = dynamicIslandEnabled,
                isNotificationCenterMode = true,
                onUnlock = { overlay = LauncherOverlay.NONE },
                onToggleFlashlight = toggleFlashlight,
                onOpenCamera = { SystemHelper.openCamera(context) },
                onDismissNotification = { IosNotificationListener.dismissNotification(it) },
                onClearAllNotifications = { IosNotificationListener.clearAll() },
                onGrantNotificationAccess = { SystemHelper.openNotificationListenerSettings(context) },
                hasNotificationPermission = hasNotifPermission
            )
        }

        // iOS Control Center (pull down from top-right)
        AnimatedVisibility(
            visible = overlay == LauncherOverlay.CONTROL_CENTER,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            IosControlCenterOverlay(
                status = status,
                mediaInfo = mediaInfo,
                onClose = { overlay = LauncherOverlay.NONE },
                onToggleWifi = { SystemHelper.openWifiSettings(context) },
                onToggleBluetooth = { SystemHelper.openBluetoothSettings(context) },
                onToggleAirplane = { SystemHelper.openAirplaneSettings(context) },
                onToggleFlashlight = toggleFlashlight,
                onToggleRotation = { status = status.copy(isRotationLocked = !status.isRotationLocked) },
                onToggleDnd = { status = status.copy(isDndOn = !status.isDndOn) },
                onToggleSilent = {
                    val nowSilent = SystemHelper.toggleSilentMode(context)
                    status = status.copy(isSilentMode = nowSilent)
                },
                onBrightnessChange = { frac ->
                    status = status.copy(brightness = frac)
                    SystemHelper.setSystemBrightness(context, activity, frac)
                },
                onVolumeChange = { frac ->
                    status = status.copy(volume = frac)
                    SystemHelper.setMediaVolume(context, frac)
                },
                onMediaAction = { keyCode ->
                    SystemHelper.sendMediaKey(context, keyCode)
                    mediaInfo = mediaInfo.copy(
                        isPlaying = if (keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                            !mediaInfo.isPlaying
                        } else {
                            mediaInfo.isPlaying
                        }
                    )
                },
                onOpenCamera = { SystemHelper.openCamera(context) },
                onOpenCalculator = { SystemHelper.openCalculator(context) },
                onOpenAlarms = { SystemHelper.openAlarms(context) },
                onOpenBattery = { SystemHelper.openBatterySettings(context) },
                onOpenCast = { SystemHelper.openCastSettings(context) },
                onOpenSettings = { overlay = LauncherOverlay.LAUNCHER_SETTINGS },
                onOpenLockScreen = { overlay = LauncherOverlay.LOCK_SCREEN }
            )
        }

        // iOS Spotlight Search
        AnimatedVisibility(
            visible = overlay == LauncherOverlay.SPOTLIGHT_SEARCH,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            IosSpotlightOverlay(
                apps = apps,
                onAppClick = handleAppClick,
                onClose = { overlay = LauncherOverlay.NONE }
            )
        }

        // iOS Launcher Settings
        AnimatedVisibility(
            visible = overlay == LauncherOverlay.LAUNCHER_SETTINGS,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            IosLauncherSettingsOverlay(
                currentWallpaper = wallpaper,
                lockScreenEnabled = lockScreenEnabled,
                dynamicIslandEnabled = dynamicIslandEnabled,
                showLabels = showLabels,
                hasNotificationPermission = hasNotifPermission,
                canWriteSettings = canWriteSettings,
                onSelectWallpaper = {
                    wallpaper = it
                    LauncherPrefs.setWallpaper(context, it)
                },
                onToggleLockScreen = {
                    lockScreenEnabled = it
                    LauncherPrefs.setLockScreenEnabled(context, it)
                },
                onToggleDynamicIsland = {
                    dynamicIslandEnabled = it
                    LauncherPrefs.setDynamicIslandEnabled(context, it)
                },
                onToggleShowLabels = {
                    showLabels = it
                    LauncherPrefs.setShowLabels(context, it)
                },
                onSetDefaultLauncher = { SystemHelper.openHomeLauncherPicker(context) },
                onGrantNotificationAccess = { SystemHelper.openNotificationListenerSettings(context) },
                onGrantWriteSettings = { SystemHelper.openWriteSettingsPermission(context) },
                onPreviewLockScreen = { overlay = LauncherOverlay.LOCK_SCREEN },
                onOpenSystemSettings = { SystemHelper.openAppSettings(context) },
                onClose = { overlay = LauncherOverlay.NONE }
            )
        }
    }
}
