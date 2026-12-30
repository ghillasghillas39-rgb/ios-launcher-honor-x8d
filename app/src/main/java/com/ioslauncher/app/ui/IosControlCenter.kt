package com.ioslauncher.app.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.app.model.SystemStatus

@Composable
fun IosControlCenterOverlay(
    status: SystemStatus,
    onClose: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleRotation: () -> Unit,
    onToggleDnd: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClose() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Done",
                    color = IosColors.SystemBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onClose() }
                )
            }

            // Row 1: Connectivity Cluster + Media Player
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(160.dp)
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

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(160.dp)
                        .iosGlassCard(cornerRadius = 28.dp, fillColor = IosColors.ControlTileBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = if (isPlaying) "Playing" else "Not Playing",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Prev",
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { isPlaying = !isPlaying }
                        )
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Row 2: Brightness & Volume Vertical Pill Sliders + Quick Toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SquareControlTile(
                        icon = Icons.Rounded.ScreenLockRotation,
                        active = status.isRotationLocked,
                        activeColor = Color.White,
                        activeTint = IosColors.SystemRed,
                        onClick = onToggleRotation,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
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

            // Row 3: Quick action buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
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

            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 12.dp)
                    .width(134.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.72f))
                    .clickable { onClose() }
            )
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
            modifier = Modifier.size(26.dp)
        )
    }
}

/**
 * Smooth, zero-latency iOS vertical pill slider.
 * Uses local visual state + rememberUpdatedState so dragging NEVER freezes or snaps back.
 */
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
