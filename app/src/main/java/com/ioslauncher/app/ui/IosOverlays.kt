package com.ioslauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.app.model.AppInfo
import com.ioslauncher.app.model.WallpaperStyle

@Composable
fun IosSpotlightOverlay(
    apps: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps.take(12)
        else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable { onClose() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .clickable(enabled = false) {}
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search Apps",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 16.sp
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                            singleLine = true,
                            cursorBrush = SolidColor(IosColors.SystemBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text(
                    text = "Cancel",
                    color = IosColors.SystemBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onClose() }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (query.isBlank()) "Siri Suggestions" else "Results",
                color = IosColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .iosGlassCard(cornerRadius = 24.dp, fillColor = Color(0xFF1C1C1E).copy(alpha = 0.72f))
                    .padding(14.dp)
            ) {
                items(filtered) { app ->
                    IosAppIconTile(
                        app = app,
                        iconSize = 54.dp,
                        showLabel = true,
                        onClick = {
                            onClose()
                            onAppClick(app)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun IosLauncherSettingsOverlay(
    currentWallpaper: WallpaperStyle,
    lockScreenEnabled: Boolean,
    dynamicIslandEnabled: Boolean,
    showLabels: Boolean,
    hasNotificationPermission: Boolean,
    canWriteSettings: Boolean,
    onSelectWallpaper: (WallpaperStyle) -> Unit,
    onToggleLockScreen: (Boolean) -> Unit,
    onToggleDynamicIsland: (Boolean) -> Unit,
    onToggleShowLabels: (Boolean) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onGrantNotificationAccess: () -> Unit,
    onGrantWriteSettings: () -> Unit,
    onPreviewLockScreen: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000).copy(alpha = 0.94f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "iOS Settings",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Done",
                    color = IosColors.SystemBlue,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onClose() }
                )
            }

            // Setup section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosGlassCard(cornerRadius = 18.dp, fillColor = Color(0xFF1C1C1E))
            ) {
                SettingsRow(
                    icon = Icons.Rounded.Home,
                    iconBg = IosColors.SystemBlue,
                    title = "Set as Default Launcher",
                    subtitle = "Choose iOS Launcher for Honor X8d",
                    onClick = onSetDefaultLauncher
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Notifications,
                    iconBg = if (hasNotificationPermission) IosColors.SystemGreen else IosColors.SystemRed,
                    title = "Real Notifications",
                    subtitle = if (hasNotificationPermission) "Connected" else "Tap to enable access",
                    onClick = onGrantNotificationAccess
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Settings,
                    iconBg = if (canWriteSettings) IosColors.SystemGreen else IosColors.SystemOrange,
                    title = "System Brightness Control",
                    subtitle = if (canWriteSettings) "Enabled" else "Tap to allow full phone brightness",
                    onClick = onGrantWriteSettings
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Lock,
                    iconBg = IosColors.SystemIndigo,
                    title = "Preview iOS Lock Screen",
                    subtitle = "Open lock screen now",
                    onClick = {
                        onClose()
                        onPreviewLockScreen()
                    }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Rounded.Settings,
                    iconBg = Color(0xFF636366),
                    title = "Android System Settings",
                    subtitle = "Open phone settings",
                    onClick = onOpenSystemSettings
                )
            }

            // Wallpaper picker
            Text(
                text = "WALLPAPER",
                color = IosColors.TextTertiary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 6.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(WallpaperStyle.entries) { style ->
                    val selected = style == currentWallpaper
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onSelectWallpaper(style) }
                    ) {
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(148.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 0.75.dp,
                                    color = if (selected) IosColors.SystemBlue else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                        ) {
                            IosWallpaperBackground(style = style)
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = style.displayName,
                            color = if (selected) Color.White else IosColors.TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            // Preferences toggles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosGlassCard(cornerRadius = 18.dp, fillColor = Color(0xFF1C1C1E))
            ) {
                SettingsToggleRow(
                    title = "iOS Lock Screen",
                    subtitle = "Show when screen turns off",
                    checked = lockScreenEnabled,
                    onCheckedChange = onToggleLockScreen
                )
                SettingsDivider()
                SettingsToggleRow(
                    title = "Dynamic Island",
                    subtitle = "Interactive top status pill",
                    checked = dynamicIslandEnabled,
                    onCheckedChange = onToggleDynamicIsland
                )
                SettingsDivider()
                SettingsToggleRow(
                    title = "App Icon Labels",
                    subtitle = "Show names under icons",
                    checked = showLabels,
                    onCheckedChange = onToggleShowLabels
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = IosColors.TextSecondary, fontSize = 12.sp)
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = IosColors.TextTertiary
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = IosColors.TextSecondary, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = IosColors.SystemGreen
            )
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 58.dp)
            .height(0.5.dp)
            .background(Color.White.copy(alpha = 0.12f))
    )
}
