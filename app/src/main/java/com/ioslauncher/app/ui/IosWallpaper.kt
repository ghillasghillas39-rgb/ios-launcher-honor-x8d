package com.ioslauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.ioslauncher.app.model.WallpaperStyle

@Composable
fun IosWallpaperBackground(
    style: WallpaperStyle,
    dimAmount: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height

                val baseBrush: Brush
                val blobs: List<Pair<Brush, Float>>

                when (style) {
                    WallpaperStyle.IOS18_ULTRAMARINE -> {
                        baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A1438),
                                Color(0xFF1A3C8F),
                                Color(0xFF2855C9),
                                Color(0xFF0B0E24)
                            )
                        )
                        blobs = listOf(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF6B8CFF).copy(alpha = 0.72f), Color.Transparent),
                                center = Offset(w * 0.18f, h * 0.28f),
                                radius = w * 0.95f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFCC4B8E).copy(alpha = 0.58f), Color.Transparent),
                                center = Offset(w * 0.85f, h * 0.44f),
                                radius = w * 0.85f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF00D4FF).copy(alpha = 0.45f), Color.Transparent),
                                center = Offset(w * 0.35f, h * 0.70f),
                                radius = w * 0.75f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF7B2FFF).copy(alpha = 0.52f), Color.Transparent),
                                center = Offset(w * 0.70f, h * 0.85f),
                                radius = w * 0.80f
                            ) to 1f
                        )
                    }

                    WallpaperStyle.DESERT_TITANIUM -> {
                        baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1B1410),
                                Color(0xFF3E291C),
                                Color(0xFF6E4730),
                                Color(0xFF1A120D)
                            )
                        )
                        blobs = listOf(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFD9A077).copy(alpha = 0.65f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.34f),
                                radius = w * 0.88f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF9C6644).copy(alpha = 0.55f), Color.Transparent),
                                center = Offset(w * 0.2f, h * 0.68f),
                                radius = w * 0.75f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFF3CFAF).copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(w * 0.8f, h * 0.58f),
                                radius = w * 0.62f
                            ) to 1f
                        )
                    }

                    WallpaperStyle.AURORA_NIGHT -> {
                        baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF060913),
                                Color(0xFF0C1A35),
                                Color(0xFF102A3A),
                                Color(0xFF06080F)
                            )
                        )
                        blobs = listOf(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF00F5A0).copy(alpha = 0.42f), Color.Transparent),
                                center = Offset(w * 0.25f, h * 0.35f),
                                radius = w * 0.85f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF00D9F5).copy(alpha = 0.40f), Color.Transparent),
                                center = Offset(w * 0.78f, h * 0.52f),
                                radius = w * 0.80f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF9B51E0).copy(alpha = 0.48f), Color.Transparent),
                                center = Offset(w * 0.45f, h * 0.78f),
                                radius = w * 0.78f
                            ) to 1f
                        )
                    }

                    WallpaperStyle.MIDNIGHT_OCEAN -> {
                        baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF040914),
                                Color(0xFF091D3A),
                                Color(0xFF0F3561),
                                Color(0xFF030712)
                            )
                        )
                        blobs = listOf(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF2563EB).copy(alpha = 0.58f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.28f),
                                radius = w * 0.90f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.38f), Color.Transparent),
                                center = Offset(w * 0.15f, h * 0.62f),
                                radius = w * 0.72f
                            ) to 1f
                        )
                    }

                    WallpaperStyle.SUNSET_GLOW -> {
                        baseBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1F0A24),
                                Color(0xFF5A1D4D),
                                Color(0xFFB33B46),
                                Color(0xFF1A081A)
                            )
                        )
                        blobs = listOf(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFF8C42).copy(alpha = 0.62f), Color.Transparent),
                                center = Offset(w * 0.52f, h * 0.45f),
                                radius = w * 0.85f
                            ) to 1f,
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFF3E7F).copy(alpha = 0.48f), Color.Transparent),
                                center = Offset(w * 0.22f, h * 0.25f),
                                radius = w * 0.75f
                            ) to 1f
                        )
                    }
                }

                onDrawBehind {
                    drawRect(brush = baseBrush)
                    for ((brush, _) in blobs) {
                        drawRect(brush = brush)
                    }
                }
            }
    ) {
        if (dimAmount > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.85f)))
            )
        }
    }
}
