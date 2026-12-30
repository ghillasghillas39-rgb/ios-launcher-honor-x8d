package com.ioslauncher.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.app.model.IosNotification
import com.ioslauncher.app.model.SystemStatus
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IosStatusBar(
    status: SystemStatus,
    showDynamicIsland: Boolean = true,
    isLockScreen: Boolean = false,
    bannerNotification: IosNotification? = null,
    onIslandClick: () -> Unit = {},
    onRightSideClick: () -> Unit = {},
    onLeftSideClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var timeText by remember { mutableStateOf(formatTime()) }
    var isIslandExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            timeText = formatTime()
            delay(5000L)
        }
    }

    LaunchedEffect(bannerNotification) {
        if (bannerNotification != null) {
            isIslandExpanded = true
            delay(4000L)
            isIslandExpanded = false
        }
    }

    val islandWidth by animateDpAsState(
        targetValue = when {
            isIslandExpanded && bannerNotification != null -> 310.dp
            isIslandExpanded -> 210.dp
            else -> 112.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "islandWidth"
    )
    val islandHeight by animateDpAsState(
        targetValue = when {
            isIslandExpanded && bannerNotification != null -> 66.dp
            isIslandExpanded -> 48.dp
            else -> 31.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "islandHeight"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .height(if (isIslandExpanded) 70.dp else 34.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Left: Time (or Carrier on lock screen)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .height(32.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onLeftSideClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isLockScreen) "5G" else timeText,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp
            )
        }

        // Center: Dynamic Island
        if (showDynamicIsland) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(islandWidth)
                    .height(islandHeight)
                    .clip(RoundedCornerShape(34.dp))
                    .background(Color.Black)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        isIslandExpanded = !isIslandExpanded
                        onIslandClick()
                    }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = Triple(isIslandExpanded, bannerNotification, status.isFlashlightOn),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "islandContent"
                ) { (expanded, banner, flash) ->
                    when {
                        expanded && banner != null -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(IosIconShape)
                                        .background(IosColors.SystemBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = banner.title,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = banner.text,
                                        color = IosColors.TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        expanded -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(IosColors.SystemGreen)
                                    )
                                    Text(
                                        text = if (flash) "Flashlight On" else "Dynamic Island",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "${status.batteryLevel}%",
                                    color = IosColors.SystemGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        flash -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FlashlightOn,
                                    contentDescription = null,
                                    tint = IosColors.SystemYellow,
                                    modifier = Modifier.size(14.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1A1A1A))
                                )
                            }
                        }

                        else -> {
                            // Subtle camera lens circle inside the pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF121520))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right: Cellular + Wi-Fi + iOS Battery Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .height(32.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onRightSideClick() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IosSignalBars(strength = if (status.isAirplaneMode) 0 else status.signalStrength)
            if (status.isWifiEnabled && !status.isAirplaneMode) {
                Icon(
                    imageVector = Icons.Rounded.Wifi,
                    contentDescription = "Wi-Fi",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
            IosBatteryPill(level = status.batteryLevel, isCharging = status.isCharging)
        }
    }
}

@Composable
fun IosSignalBars(strength: Int) {
    Canvas(modifier = Modifier.size(width = 16.dp, height = 11.dp)) {
        val barWidth = 2.6.dp.toPx()
        val gap = 1.6.dp.toPx()
        val heights = listOf(0.32f, 0.52f, 0.74f, 1.0f)
        heights.forEachIndexed { index, frac ->
            val bh = size.height * frac
            val x = index * (barWidth + gap)
            val y = size.height - bh
            drawRoundRect(
                color = if (index < strength) Color.White else Color.White.copy(alpha = 0.3f),
                topLeft = Offset(x, y),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())
            )
        }
    }
}

@Composable
fun IosBatteryPill(level: Int, isCharging: Boolean) {
    val fillColor = when {
        isCharging -> IosColors.SystemGreen
        level <= 20 -> IosColors.SystemRed
        else -> Color.White
    }
    Box(
        modifier = Modifier
            .width(28.dp)
            .height(13.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val bodyWidth = size.width - 3.dp.toPx()
            val bodyHeight = size.height
            // Outer border
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset.Zero,
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            // Cap nub
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(bodyWidth + 1.2.dp.toPx(), bodyHeight * 0.3f),
                size = Size(1.8.dp.toPx(), bodyHeight * 0.4f),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
            // Fill
            val frac = (level.coerceIn(5, 100)) / 100f
            val innerPad = 1.8.dp.toPx()
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(innerPad, innerPad),
                size = Size((bodyWidth - innerPad * 2) * frac, bodyHeight - innerPad * 2),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
        Text(
            text = level.toString(),
            color = if (fillColor == Color.White && level > 45) Color.Black else Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(end = 3.dp)
        )
    }
}

private fun formatTime(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
