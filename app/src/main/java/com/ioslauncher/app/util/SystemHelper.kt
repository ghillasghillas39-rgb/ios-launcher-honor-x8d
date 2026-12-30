package com.ioslauncher.app.util

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import com.ioslauncher.app.model.AppInfo
import com.ioslauncher.app.model.SystemStatus
import com.ioslauncher.app.model.WallpaperStyle

object LauncherPrefs {
    private const val PREF_NAME = "ios_launcher_prefs"
    private const val KEY_WALLPAPER = "wallpaper_style"
    private const val KEY_LOCK_SCREEN = "lock_screen_enabled"
    private const val KEY_SHOW_DYNAMIC_ISLAND = "show_dynamic_island"
    private const val KEY_SHOW_LABELS = "show_labels"

    fun getWallpaper(context: Context): WallpaperStyle {
        val name = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WALLPAPER, WallpaperStyle.IOS18_ULTRAMARINE.name)
        return try {
            WallpaperStyle.valueOf(name ?: WallpaperStyle.IOS18_ULTRAMARINE.name)
        } catch (_: Exception) {
            WallpaperStyle.IOS18_ULTRAMARINE
        }
    }

    fun setWallpaper(context: Context, style: WallpaperStyle) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_WALLPAPER, style.name).apply()
    }

    fun isLockScreenEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_LOCK_SCREEN, true)
    }

    fun setLockScreenEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_LOCK_SCREEN, enabled).apply()
    }

    fun isDynamicIslandEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SHOW_DYNAMIC_ISLAND, true)
    }

    fun setDynamicIslandEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_SHOW_DYNAMIC_ISLAND, enabled).apply()
    }

    fun isShowLabels(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SHOW_LABELS, true)
    }

    fun setShowLabels(context: Context, show: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_SHOW_LABELS, show).apply()
    }
}

object SystemHelper {

    fun readSystemStatus(context: Context, current: SystemStatus): SystemStatus {
        val bm = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = bm?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 85
        val scale = bm?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 85
        val status = bm?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
        val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val hasCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val btEnabled = try {
            @Suppress("DEPRECATION")
            BluetoothAdapter.getDefaultAdapter()?.isEnabled == true
        } catch (_: SecurityException) {
            current.isBluetoothEnabled
        }

        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val maxVol = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        val curVol = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
        val volumeFrac = curVol.toFloat() / maxVol.toFloat()

        val airplane = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        } catch (_: Exception) {
            false
        }

        val isSilent = try {
            audio?.ringerMode != AudioManager.RINGER_MODE_NORMAL
        } catch (_: Exception) {
            false
        }

        return current.copy(
            batteryLevel = batteryPct,
            isCharging = isCharging,
            isWifiEnabled = hasWifi,
            isCellularConnected = hasCellular || !airplane,
            isBluetoothEnabled = btEnabled,
            isAirplaneMode = airplane,
            isSilentMode = isSilent,
            volume = volumeFrac
        )
    }

    fun getCurrentMediaInfo(context: Context): com.ioslauncher.app.model.MediaInfo {
        return try {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? android.media.session.MediaSessionManager
                ?: return com.ioslauncher.app.model.MediaInfo()
            val component = ComponentName(context, com.ioslauncher.app.service.IosNotificationListener::class.java)
            val controllers = msm.getActiveSessions(component)
            val active = controllers.firstOrNull {
                it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
            } ?: controllers.firstOrNull()

            if (active != null) {
                val meta = active.metadata
                val title = meta?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE)
                    ?: meta?.getString(android.media.MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                    ?: "Active Media"
                val artist = meta?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST)
                    ?: meta?.getString(android.media.MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                    ?: ""
                val playing = active.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
                com.ioslauncher.app.model.MediaInfo(
                    title = title,
                    artist = artist,
                    isPlaying = playing,
                    hasActiveSession = true
                )
            } else {
                com.ioslauncher.app.model.MediaInfo()
            }
        } catch (_: Exception) {
            com.ioslauncher.app.model.MediaInfo()
        }
    }

    fun isDefaultLauncher(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val ri = context.packageManager.resolveActivity(intent, 0)
            ri?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    fun canWriteSettings(context: Context): Boolean {
        return Settings.System.canWrite(context)
    }

    fun openWriteSettingsPermission(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun readSystemBrightness(context: Context): Float {
        return try {
            val b = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 180)
            (b / 255f).coerceIn(0.05f, 1f)
        } catch (_: Exception) {
            0.72f
        }
    }

    fun setSystemBrightness(context: Context, activity: Activity?, fraction: Float) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        if (Settings.System.canWrite(context)) {
            try {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    (clamped * 255f).toInt().coerceIn(10, 255)
                )
            } catch (_: Exception) {
            }
        }
        val window = activity?.window ?: return
        val lp = window.attributes
        lp.screenBrightness = if (Settings.System.canWrite(context)) {
            android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        } else {
            clamped
        }
        window.attributes = lp
    }

    fun toggleFlashlight(context: Context, turnOn: Boolean): Boolean {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cm.cameraIdList.firstOrNull() ?: return false
            cm.setTorchMode(cameraId, turnOn)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun setWindowBrightness(activity: Activity?, fraction: Float) {
        val window = activity?.window ?: return
        val lp = window.attributes
        lp.screenBrightness = fraction.coerceIn(0.05f, 1.0f)
        window.attributes = lp
    }

    private var lastAppliedVolumeStep: Int = -1

    fun setMediaVolume(context: Context, fraction: Float) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt()
        if (target != lastAppliedVolumeStep) {
            lastAppliedVolumeStep = target
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun launchApp(context: Context, app: AppInfo) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (fallback != null) {
                context.startActivity(fallback)
            } else {
                Toast.makeText(context, "Unable to open ${app.label}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openCamera(context: Context) {
        try {
            val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Camera app not found", Toast.LENGTH_SHORT).show()
        }
    }

    fun openDialer(context: Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openNotificationListenerSettings(context: Context) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
        }
    }

    fun openHomeLauncherPicker(context: Context) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_HOME_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun openWifiSettings(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openBluetoothSettings(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openAirplaneSettings(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun toggleSilentMode(context: Context): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return try {
            val isCurrentlySilent = audio.ringerMode != AudioManager.RINGER_MODE_NORMAL
            audio.ringerMode = if (isCurrentlySilent) {
                AudioManager.RINGER_MODE_NORMAL
            } else {
                AudioManager.RINGER_MODE_VIBRATE
            }
            !isCurrentlySilent
        } catch (_: Exception) {
            false
        }
    }

    fun sendMediaKey(context: Context, keyCode: Int) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val down = android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, keyCode)
        val up = android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, keyCode)
        audio.dispatchMediaKeyEvent(down)
        audio.dispatchMediaKeyEvent(up)
    }

    fun openCalculator(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_CALCULATOR)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Calculator not found", Toast.LENGTH_SHORT).show()
        }
    }

    fun openAlarms(context: Context) {
        try {
            val intent = Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Clock app not found", Toast.LENGTH_SHORT).show()
        }
    }

    fun openBatterySettings(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            openAppSettings(context)
        }
    }

    fun openCastSettings(context: Context) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_CAST_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            openAppSettings(context)
        }
    }

    fun openAppSettings(context: Context) {
        try {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }
}
