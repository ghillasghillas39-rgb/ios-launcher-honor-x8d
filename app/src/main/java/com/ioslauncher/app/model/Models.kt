package com.ioslauncher.app.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppCategory = AppCategory.OTHER,
    val isSystemShortcut: Boolean = false,
    val shortcutType: ShortcutType? = null
)

enum class ShortcutType {
    LOCK_SCREEN,
    SETTINGS,
    CONTROL_CENTER
}

enum class AppCategory(val title: String) {
    SUGGESTIONS("Suggestions"),
    SOCIAL("Social"),
    COMMUNICATION("Communication"),
    ENTERTAINMENT("Entertainment"),
    PRODUCTIVITY("Productivity & Finance"),
    PHOTO_VIDEO("Photo & Video"),
    UTILITIES("Utilities"),
    GAMES("Games"),
    OTHER("Other")
}

data class IosNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long,
    val icon: ImageBitmap? = null,
    val isOngoing: Boolean = false
)

data class MediaInfo(
    val title: String = "Not Playing",
    val artist: String = "",
    val isPlaying: Boolean = false,
    val hasActiveSession: Boolean = false
)

data class SystemStatus(
    val batteryLevel: Int = 85,
    val isCharging: Boolean = false,
    val isWifiEnabled: Boolean = true,
    val wifiStrength: Int = 3, // 0..3
    val isBluetoothEnabled: Boolean = true,
    val isCellularConnected: Boolean = true,
    val signalStrength: Int = 4, // 0..4
    val isFlashlightOn: Boolean = false,
    val isAirplaneMode: Boolean = false,
    val isDndOn: Boolean = false,
    val isRotationLocked: Boolean = true,
    val isSilentMode: Boolean = false,
    val brightness: Float = 0.72f,
    val volume: Float = 0.55f
)

enum class WallpaperStyle(val displayName: String) {
    IOS18_ULTRAMARINE("iOS 18 Blue"),
    DESERT_TITANIUM("Desert Titanium"),
    AURORA_NIGHT("Aurora Night"),
    MIDNIGHT_OCEAN("Midnight Ocean"),
    SUNSET_GLOW("Sunset Glow")
}

enum class LauncherOverlay {
    NONE,
    LOCK_SCREEN,
    NOTIFICATION_CENTER,
    CONTROL_CENTER,
    SPOTLIGHT_SEARCH,
    LAUNCHER_SETTINGS
}
