package com.ioslauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.app.model.SystemStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IosTopWidgetsRow(
    status: SystemStatus,
    modifier: Modifier = Modifier
) {
    val now = Date()
    val dayOfWeek = SimpleDateFormat("EEEE", Locale.getDefault()).format(now).uppercase()
    val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(now)
    val monthName = SimpleDateFormat("MMMM", Locale.getDefault()).format(now)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left: iOS Weather-style widget
        Column(
            modifier = Modifier
                .weight(1f)
                .height(148.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1D4E89), Color(0xFF3E8EDE))
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Honor X8d",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "22°",
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = 44.sp
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = IosColors.SystemYellow,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Mostly Clear",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "H:25°  L:14°",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }

        // Right: iOS Calendar + Battery stacked
        Column(
            modifier = Modifier
                .weight(1f)
                .height(148.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1C1C1E).copy(alpha = 0.88f))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = dayOfWeek,
                    color = IosColors.SystemRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dayNum,
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Light,
                        lineHeight = 38.sp
                    )
                    Text(
                        text = monthName,
                        color = IosColors.TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }

            // Mini battery ring bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(30.dp)) {
                    CircularProgressIndicator(
                        progress = { status.batteryLevel / 100f },
                        modifier = Modifier.size(30.dp),
                        color = if (status.batteryLevel <= 20) IosColors.SystemRed else IosColors.SystemGreen,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = "${status.batteryLevel}",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(
                        text = "Battery",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (status.isCharging) "Charging" else "${status.batteryLevel}%",
                        color = IosColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
