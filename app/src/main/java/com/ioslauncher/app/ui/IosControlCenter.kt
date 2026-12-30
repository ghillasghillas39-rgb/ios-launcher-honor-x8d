package com.ioslauncher.app.ui

import android.view.KeyEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.app.model.MediaInfo
import com.ioslauncher.app.model.SystemStatus
import kotlin.math.roundToInt

@Composable
fun IosControlCenterOverlay(
    status: SystemStatus,
    mediaInfo: MediaInfo,
    onClose: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleRotation: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleSilent: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMediaAction: (Int) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val animatedOffsetY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = spring(stiffness = 500f),
        label = "ccOffset"
    )
    val closeAlpha = (1f - (-animatedOffsetY / 420f)).coerceIn(0.15f, 1f)
    val currentOnClose by rememberUpdatedState(onClose)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f * closeAlpha))
            .pointerInput(Unit) {
                // Swipe UP from ANYWHERE on Control Center to dismiss smoothly
                // (avoids fighting Honor X8d bottom-edge system Home gesture!)
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        val next = (dragOffsetY + dragAmount).coerceAtMost(0f)
                        dragOffsetY = next
                    },
                    onDragEnd = {
                        if (dragOffsetY < -110f) {
                            currentOnClose()
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = {
                        dragOffsetY = 0f
                    }
                )
            }
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClose() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, animatedOffsetY.roundToInt()) }
                .alpha(closeAlpha)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Subtle iOS-style top drag indicator (no clunky "Done" button!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.38f))
                )
            }

            // Row 1: Connectivity Cluster + Live Music Player Widget
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Connectivity 2x2
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(162.dp)
                        .iosGlassCard(cornerRadius = 28.dp, fillColor = IosColors.ControlTileBg)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ControlCircleButton(
                            icon = Icons.Rounded.AirplanemodeActive,
                            active = status.isAirplaneMode,
                            activeColor = IosColors.SystemOrange,
                            onClick = onToggleAirplane
                        )
                        ControlCircleButton(
                            icon = Icons.Rounded.CellTower,
                            active = status.isCellularConnected && !status.isAirplaneMode,
                            activeColor = IosColors.SystemGreen,
                            onClick = onToggleAirplane
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ControlCircleButton(
                            icon = Icons.Rounded.Wifi,
                            active = status.isWifiEnabled && !status.isAirplaneMode,
                            activeColor = IosColors.SystemBlue,
                            onClick = onToggleWifi
                        )
                        ControlCircleButton(
                            icon = Icons.Rounded.Bluetooth,
                            active = status.isBluetoothEnabled && !status.isAirplaneMode,
                            activeColor = IosColors.SystemBlue,
                            onClick = onToggleBluetooth
                        )
                    }
                }

                // Real Now Playing Music Widget
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(162.dp)
                        .iosGlassCard(
                            cornerRadius = 28.dp,
                            fillColor = if (mediaInfo.isPlaying) {
                                Color(0xFF282038).copy(alpha = 0.86f)
                            } else {
                                IosColors.ControlTileBg
                            }
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Mini Album / Waveform badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        if (mediaInfo.isPlaying) {
                                            listOf(IosColors.SystemPink, IosColors.SystemPurple)
                                        } else {
                                            listOf(Color(0xFF3A3A3C), Color(0xFF2C2C2E))
                                        }
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mediaInfo.title,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (mediaInfo.artist.isNotBlank()) mediaInfo.artist
                                else if (mediaInfo.isPlaying) "Playing" else "Music",
                                color = IosColors.TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Progress indicator line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                    ) {
                        if (mediaInfo.isPlaying || mediaInfo.hasActiveSession) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (mediaInfo.isPlaying) 0.58f else 0.28f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.White.copy(alpha = 0.85f))
                            )
                        }
                    }

                    // Real media transport buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onMediaAction(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable { onMediaAction(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (mediaInfo.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onMediaAction(KeyEvent.KEYCODE_MEDIA_NEXT) }
                        )
                    }
                }
            }

            // Row 2: Brightness & Volume Vertical Sliders + Rotation/Focus/Silent
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VerticalIosSlider(
                    value = status.brightness,
                    icon = Icons.Rounded.BrightnessHigh,
                    label = "Brightness",
                    onValueChange = onBrightnessChange,
                    modifier = Modifier.weight(1f)
                )

                VerticalIosSlider(
                    value = status.volume,
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "Volume",
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SquareControlTile(
                            icon = Icons.Rounded.ScreenLockRotation,
                            active = status.isRotationLocked,
                            activeColor = Color.White,
                            activeTint = IosColors.SystemRed,
                            onClick = onToggleRotation,
                            modifier = Modifier.weight(1f)
                        )
                        SquareControlTile(
                            icon = if (status.isSilentMode) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive,
                            active = status.isSilentMode,
                            activeColor = IosColors.SystemRed,
                            activeTint = Color.White,
                            onClick = onToggleSilent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .iosGlassCard(
                                cornerRadius = 22.dp,
                                fillColor = if (status.isDndOn) Color.White else IosColors.ControlTileBg
                            )
                            .clickable { onToggleDnd() }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = "Focus",
                            tint = if (status.isDndOn) IosColors.SystemIndigo else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (status.isDndOn) "On" else "Focus",
                            color = if (status.isDndOn) Color.Black else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Row 3: Classic iOS Quick Shortcuts (Flashlight, Camera, Calculator, Alarm)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SquareControlTile(
                    icon = Icons.Rounded.FlashlightOn,
                    active = status.isFlashlightOn,
                    activeColor = Color.White,
                    activeTint = IosColors.SystemBlue,
                    onClick = onToggleFlashlight,
                    modifier = Modifier.weight(1f)
                )
                SquareControlTile(
                    icon = Icons.Rounded.CameraAlt,
                    active = false,
                    activeColor = Color.White,
                    activeTint = Color.Black,
                    onClick = {
                        onClose()
                        onOpenCamera()
                    },
                    modifier = Modifier.weight(1f)
                )
                SquareControlTile(
                    icon = Icons.Rounded.Calculate,
                    active = false,
                    activeColor = Color.White,
                    activeTint = Color.Black,
                    onClick = {
                        onClose()
                        onOpenCalculator()
                    },
                    modifier = Modifier.weight(1f)
                )
                SquareControlTile(
                    icon = Icons.Rounded.Alarm,
                    active = false,
                    activeColor = Color.White,
                    activeTint = Color.Black,
                    onClick = {
                        onClose()
                        onOpenAlarms()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 4: Extra Handy Shortcuts (Battery, Screen Cast, Lock Screen, Settings)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SquareControlTile(
                    icon = Icons.Rounded.BatteryChargingFull,
                    active = status.batteryLevel <= 20,
                    activeColor = IosColors.SystemYellow,
                    activeTint = Color.Black,
                    onClick = {
                        onClose()
                        onOpenBattery()
                    },
                    modifier = Modifier.weight(1f)
                )
                SquareControlTile(
                    icon = Icons.Rounded.Cast,
                    active = false,
                    activeColor = Color.White,
                    activeTint = Color.Black,
                    onClick = {
                        onClose()
                        onOpenCast()
                    },
                    modifier = Modifier.weight(1f)
                )
                SquareControlTile(
                    icon = Icons.Rounded.Lock,
                    active = false,
                    activeColor = Color.White,
                    activeTint = Color.Black,
                    onClick = {
                        onClose()
                        onOpenLockScreen()
                    },
                    modifier = Modifier.weight(1f)
                )
                SquareControlTile(
                    icon = Icons.Rounded.Settings,
                    active = false,
                    activeColor = Color.White,
                    activeTint = Color.Black,
                    onClick = {
                        onClose()
                        onOpenSettings()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Safe tap/swipe close hint well above the Honor X8d system gesture edge
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onClose() }
                    .padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "اسحب للأعلى من أي مكان للإغلاق",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.45f))
                )
            }
        }
    }
}

@Composable
private fun ControlCircleButton(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun SquareControlTile(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    activeTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .iosGlassCard(
                cornerRadius = 24.dp,
                fillColor = if (active) activeColor else IosColors.ControlTileBg
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) activeTint else Color.White,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun VerticalIosSlider(
    value: Float,
    icon: ImageVector,
    label: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var localValue by remember { mutableFloatStateOf(value.coerceIn(0.05f, 1f)) }
    var isDragging by remember { mutableStateOf(false) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(value, isDragging) {
        if (!isDragging) {
            localValue = value.coerceIn(0.05f, 1f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(28.dp))
            .background(IosColors.ControlTileBg)
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(28.dp)
            )
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (1f - (offset.y / size.height.toFloat())).coerceIn(0.05f, 1f)
                    localValue = frac
                    currentOnValueChange(frac)
                }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = {
                        isDragging = true
                    },
                    onDragEnd = {
                        isDragging = false
                        currentOnValueChange(localValue)
                    },
                    onDragCancel = {
                        isDragging = false
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        val delta = -dragAmount / size.height.toFloat()
                        val next = (localValue + delta).coerceIn(0.05f, 1f)
                        localValue = next
                        currentOnValueChange(next)
                    }
                )
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(localValue.coerceIn(0.06f, 1f))
                .background(Color.White.copy(alpha = 0.94f))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (localValue > 0.24f) Color(0xFF2C2C2E) else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
