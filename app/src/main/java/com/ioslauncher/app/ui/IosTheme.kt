package com.ioslauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

object IosColors {
    val SystemBlue = Color(0xFF007AFF)
    val SystemGreen = Color(0xFF34C759)
    val SystemRed = Color(0xFFFF3B30)
    val SystemOrange = Color(0xFFFF9500)
    val SystemYellow = Color(0xFFFFCC00)
    val SystemPurple = Color(0xFFAF52DE)
    val SystemIndigo = Color(0xFF5856D6)
    val SystemTeal = Color(0xFF5AC8FA)
    val SystemPink = Color(0xFFFF2D55)

    val GlassLight = Color.White.copy(alpha = 0.22f)
    val GlassMedium = Color(0xFF1C1C1E).copy(alpha = 0.58f)
    val GlassDark = Color(0xFF141416).copy(alpha = 0.72f)
    val GlassBorder = Color.White.copy(alpha = 0.22f)
    val DockBg = Color.White.copy(alpha = 0.20f)
    val NotificationCardBg = Color(0xFF1E1E22).copy(alpha = 0.76f)
    val ControlTileBg = Color(0xFF1C1C1E).copy(alpha = 0.65f)
    val ControlTileActiveBg = Color.White.copy(alpha = 0.92f)
    val TextPrimary = Color.White
    val TextSecondary = Color.White.copy(alpha = 0.72f)
    val TextTertiary = Color.White.copy(alpha = 0.50f)
}

/**
 * Authentic iOS continuous-curvature squircle (superellipse).
 * Gives app icons, dock, and widgets that unmistakable Apple look.
 */
class SquircleShape(private val smoothness: Double = 4.2) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val rx = size.width / 2f
        val ry = size.height / 2f
        val cx = rx
        val cy = ry
        val exponent = 2.0 / smoothness
        val steps = 64

        for (i in 0..steps) {
            val angle = (2.0 * Math.PI * i) / steps
            val cosA = cos(angle)
            val sinA = sin(angle)
            val x = cx + rx * kotlin.math.sign(cosA) * kotlin.math.abs(cosA).pow(exponent)
            val y = cy + ry * kotlin.math.sign(sinA) * kotlin.math.abs(sinA).pow(exponent)
            if (i == 0) path.moveTo(x.toFloat(), y.toFloat())
            else path.lineTo(x.toFloat(), y.toFloat())
        }
        path.close()
        return Outline.Generic(path)
    }
}

// GPU-accelerated iOS icon rounding for silky 120fps scrolling on Honor X8d
val IosIconShape: Shape = RoundedCornerShape(percent = 23)

fun Modifier.iosGlassCard(
    cornerRadius: Dp = 24.dp,
    fillColor: Color = IosColors.NotificationCardBg,
    borderAlpha: Float = 0.18f
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        Brush.verticalGradient(
            colors = listOf(
                fillColor.copy(alpha = (fillColor.alpha + 0.08f).coerceAtMost(0.95f)),
                fillColor
            )
        )
    )
    .border(
        width = 0.75.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = borderAlpha * 1.4f),
                Color.White.copy(alpha = borderAlpha * 0.4f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )
