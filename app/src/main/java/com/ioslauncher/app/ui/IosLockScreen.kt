package com.ioslauncher.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.app.model.IosNotification
import com.ioslauncher.app.model.SystemStatus
import com.ioslauncher.app.model.WallpaperStyle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun IosLockScreen(
    wallpaper: WallpaperStyle,
    status: SystemStatus,
    notifications: List<IosNotification>,
    showDynamicIsland: Boolean,
    isNotificationCenterMode: Boolean = false,
    onUnlock: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onGrantNotificationAccess: () -> Unit,
    hasNotificationPermission: Boolean,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(formatLockTime()) }
    var currentDate by remember { mutableStateOf(formatLockDate()) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatLockTime()
            currentDate = formatLockDate()
            delay(5000L)
        }
    }

    val swipeAlpha = (1f - (-dragOffsetY / 500f)).coerceIn(0.25f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        val next = (dragOffsetY + dragAmount).coerceAtMost(0f)
                        dragOffsetY = next
                    },
                    onDragEnd = {
                        if (dragOffsetY < -180f) {
                            onUnlock()
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = {
                        dragOffsetY = 0f
                    }
                )
            }
    ) {
        // Wallpaper background (slightly dimmed when pulling down Notification Center)
        IosWallpaperBackground(
            style = wallpaper,
            dimAmount = if (isNotificationCenterMode) 0.42f else 0.12f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, dragOffsetY.roundToInt()) }
                .alpha(swipeAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Status Bar
            IosStatusBar(
                status = status,
                showDynamicIsland = showDynamicIsland,
                isLockScreen = true,
                onRightSideClick = {}
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Lock Icon (authentic iOS placement)
            if (!isNotificationCenterMode) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Date
            Text(
                text = currentDate,
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.28f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                )
            )

            // Massive iOS Lock Screen Clock
            Text(
                text = currentTime,
                color = Color.White.copy(alpha = 0.96f),
                fontSize = 86.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-3).sp,
                lineHeight = 90.sp,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.28f),
                        offset = Offset(0f, 4f),
                        blurRadius = 18f
                    )
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Notification Center Header + List (pinned towards the lower half like iOS 16-18)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                // Header row: Notification Center + Clear button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isNotificationCenterMode) "Notification Center" else "",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (notifications.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f))
                                .clickable { onClearAllNotifications() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear all",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Real notification access prompt chip (if not granted yet)
                AnimatedVisibility(
                    visible = !hasNotificationPermission,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .iosGlassCard(cornerRadius = 18.dp, fillColor = IosColors.SystemBlue.copy(alpha = 0.45f))
                            .clickable { onGrantNotificationAccess() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تفعيل الإشعارات الحقيقية",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "اضغط هنا لمنح صلاحية عرض إشعارات تطبيقاتك",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                if (notifications.isEmpty()) {
                    if (isNotificationCenterMode) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No Older Notifications",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        reverseLayout = false
                    ) {
                        items(notifications.take(6), key = { it.key }) { notif ->
                            IosNotificationCard(
                                notification = notif,
                                onDismiss = { onDismissNotification(notif.key) }
                            )
                        }
                    }
                }
            }

            // Bottom circular iOS Lock Screen shortcuts: Flashlight & Camera
            if (!isNotificationCenterMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                if (status.isFlashlightOn) Color.White
                                else Color.Black.copy(alpha = 0.42f)
                            )
                            .border(
                                width = 0.75.dp,
                                color = Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                            .clickable { onToggleFlashlight() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (status.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            contentDescription = "Flashlight",
                            tint = if (status.isFlashlightOn) Color.Black else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.42f))
                            .border(
                                width = 0.75.dp,
                                color = Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                            .clickable { onOpenCamera() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Camera",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Swipe-up Home Indicator
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isNotificationCenterMode) "Swipe up to close" else "Swipe up to unlock",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.88f))
                )
            }
        }
    }
}

@Composable
fun IosNotificationCard(
    notification: IosNotification,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .iosGlassCard(
                cornerRadius = 22.dp,
                fillColor = Color(0xFF1F1F24).copy(alpha = 0.72f),
                borderAlpha = 0.20f
            )
            .clickable { onDismiss() }
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // App icon
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(IosIconShape)
                .background(IosColors.SystemBlue),
            contentAlignment = Alignment.Center
        ) {
            if (notification.icon != null) {
                Image(
                    bitmap = notification.icon,
                    contentDescription = notification.appName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatRelativeTime(notification.timestamp),
                    color = IosColors.TextTertiary,
                    fontSize = 11.5.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = notification.text,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatLockTime(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}

private fun formatLockDate(): String {
    return SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
}

private fun formatRelativeTime(timestamp: Long): String {
    val diffSec = ((System.currentTimeMillis() - timestamp) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> "now"
        diffSec < 3600 -> "${diffSec / 60}m ago"
        diffSec < 86400 -> "${diffSec / 3600}h ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}
