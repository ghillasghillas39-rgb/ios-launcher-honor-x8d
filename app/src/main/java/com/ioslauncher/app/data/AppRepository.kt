package com.ioslauncher.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.ioslauncher.app.model.AppCategory
import com.ioslauncher.app.model.AppInfo
import com.ioslauncher.app.model.ShortcutType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppRepository {

    suspend fun loadInstalledApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        val apps = resolveInfos
            .filter { it.activityInfo.packageName != myPkg }
            .map { ri ->
                val pkg = ri.activityInfo.packageName
                val act = ri.activityInfo.name
                val label = ri.loadLabel(pm).toString()
                val icon = try {
                    drawableToBitmap(ri.loadIcon(pm), 168).asImageBitmap()
                } catch (_: Exception) {
                    null
                }
                val category = guessCategory(pkg, label, ri.activityInfo.applicationInfo)
                AppInfo(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    icon = icon,
                    category = category
                )
            }
            .distinctBy { it.packageName to it.activityName }
            .sortedBy { it.label.lowercase() }

        // Add built-in iOS Lock Screen & Launcher Settings quick icons
        val builtIns = listOf(
            AppInfo(
                packageName = "builtin.lock",
                activityName = "lock",
                label = "Lock Screen",
                icon = null,
                category = AppCategory.UTILITIES,
                isSystemShortcut = true,
                shortcutType = ShortcutType.LOCK_SCREEN
            ),
            AppInfo(
                packageName = "builtin.settings",
                activityName = "settings",
                label = "iOS Settings",
                icon = null,
                category = AppCategory.UTILITIES,
                isSystemShortcut = true,
                shortcutType = ShortcutType.SETTINGS
            )
        )

        builtIns + apps
    }

    fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun guessCategory(pkg: String, label: String, appInfo: ApplicationInfo): AppCategory {
        val p = pkg.lowercase()
        val l = label.lowercase()

        if (p.contains("whatsapp") || p.contains("telegram") || p.contains("messenger") ||
            p.contains("signal") || p.contains("viber") || p.contains("discord") ||
            p.contains("mms") || p.contains("dialer") || p.contains("contacts") ||
            p.contains("phone") || l.contains("phone") || l.contains("message")
        ) return AppCategory.COMMUNICATION

        if (p.contains("instagram") || p.contains("facebook") || p.contains("tiktok") ||
            p.contains("twitter") || p.contains("snapchat") || p.contains("reddit") ||
            p.contains("threads") || p.contains("pinterest") || p.contains("zhiliaoapp")
        ) return AppCategory.SOCIAL

        if (p.contains("youtube") || p.contains("netflix") || p.contains("spotify") ||
            p.contains("music") || p.contains("twitch") || p.contains("primevideo") ||
            p.contains("disney") || p.contains("soundcloud") || p.contains("video")
        ) return AppCategory.ENTERTAINMENT

        if (p.contains("camera") || p.contains("gallery") || p.contains("photos") ||
            p.contains("capcut") || p.contains("lightroom") || p.contains("snapseed") ||
            p.contains("picsart")
        ) return AppCategory.PHOTO_VIDEO

        if (p.contains("gmail") || p.contains("mail") || p.contains("docs") ||
            p.contains("sheets") || p.contains("notes") || p.contains("calendar") ||
            p.contains("drive") || p.contains("office") || p.contains("word") ||
            p.contains("pdf") || p.contains("bank") || p.contains("paypal")
        ) return AppCategory.PRODUCTIVITY

        if (p.contains("game") || p.contains("pubg") || p.contains("roblox") ||
            p.contains("supercell") || p.contains("minecraft") || p.contains("cod") ||
            p.contains("freefire") || (appInfo.category == ApplicationInfo.CATEGORY_GAME)
        ) return AppCategory.GAMES

        if (p.contains("settings") || p.contains("calculator") || p.contains("clock") ||
            p.contains("weather") || p.contains("files") || p.contains("chrome") ||
            p.contains("browser") || p.contains("maps") || p.contains("compass")
        ) return AppCategory.UTILITIES

        return AppCategory.OTHER
    }
}
