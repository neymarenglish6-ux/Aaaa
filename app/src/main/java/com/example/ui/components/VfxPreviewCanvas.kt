package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StudioBorderBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VfxPreviewStage(
    mediaUri: String,
    fallbackRes: Int = R.drawable.img_batter_motion,
    aspectRatioLabel: String,
    effects: Set<String>,
    isPlaying: Boolean,
    brightness: Float = 0f,
    contrast: Float = 1f,
    saturation: Float = 1f,
    captionText: String = "",
    isGreenScreen: Boolean = false,
    isKeyframeEnabled: Boolean = true,
    speedFactor: Float = 1f,
    modifier: Modifier = Modifier,
) {
    val ratio = when (aspectRatioLabel) {
        "16:9" -> 16f / 9f
        "1:1" -> 1f
        else -> 9f / 14f
    }

    val cycleMs = (2400f / speedFactor.coerceIn(0.25f, 2.5f)).toInt()
    val transition = rememberInfiniteTransition(label = "vfx_stage")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )

    val activePhase = if (isPlaying) phase else 0.32f
    val zoomScale = when {
        "zoom" in effects || isKeyframeEnabled -> 1.0f + 0.1f * sin(activePhase * 2f * PI).toFloat().coerceAtLeast(0f)
        else -> 1.0f
    }
    val shakeX = if ("camera_shake" in effects && isPlaying) sin(activePhase * 34f * PI).toFloat() * 7f else 0f
    val shakeY = if ("camera_shake" in effects && isPlaying) cos(activePhase * 28f * PI).toFloat() * 5f else 0f
    val rotY = if ("rotation_3d" in effects) sin(activePhase * 2f * PI).toFloat() * 9f else 0f

    val colorMatrix = ColorMatrix().apply {
        setToSaturation(saturation)
        val b = brightness * 80f
        val c = contrast
        val t = 128f * (1f - c) + b
        val adjust = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        timesAssign(adjust)
    }

    Box(
        modifier = modifier
            .aspectRatio(ratio)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isGreenScreen) Color(0xFF00A84F) else ObsidianVoid)
            .border(1.dp, StudioBorderBright, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        val imageModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = zoomScale
                scaleY = zoomScale
                translationX = shakeX
                translationY = shakeY
                rotationY = rotY
                cameraDistance = 12f * density
            }

        if (mediaUri.isNotBlank()) {
            AsyncImage(
                model = mediaUri,
                contentDescription = "Selected media preview",
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(colorMatrix),
                alpha = if (isGreenScreen) 0.78f else 1f,
                modifier = imageModifier,
            )
        } else {
            StudioDrawableImage(
                resId = fallbackRes,
                contentDescription = "Studio preview backdrop",
                contentScale = ContentScale.Crop,
                modifier = imageModifier,
            )
        }

        // Animated VFX procedural canvas overlays
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if ("cinematic_lighting" in effects) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0x55000000),
                            Color.Transparent,
                            Color(0xAA04070F),
                        )
                    )
                )
            }

            if ("stadium_lights" in effects) {
                val sweepX = w * (0.15f + 0.7f * activePhase)
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(ElectricBlue.copy(alpha = 0.55f), Color.Transparent),
                        start = Offset(sweepX, 0f),
                        end = Offset(w * 0.5f, h),
                    ),
                    start = Offset(sweepX, 0f),
                    end = Offset(w * 0.5f, h),
                    strokeWidth = w * 0.16f,
                )
            }

            if ("smoke" in effects) {
                val drift = sin(activePhase * 2f * PI).toFloat() * w * 0.08f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x558EA7CC), Color.Transparent),
                        center = Offset(w * 0.35f + drift, h * 0.85f),
                        radius = w * 0.55f,
                    ),
                    radius = w * 0.55f,
                    center = Offset(w * 0.35f + drift, h * 0.85f),
                )
            }

            if ("fire" in effects) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x55FF6B2C), Color(0x88FF2D00))
                    ),
                    topLeft = Offset(0f, h * 0.5f),
                )
                for (i in 0 until 12) {
                    val px = ((i * 73 + activePhase * 90f) % 100f) / 100f * w
                    val py = h - (((activePhase + i * 0.13f) % 1f) * h * 0.75f)
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFFB020) else Color(0xFFFF5A1F),
                        radius = (3f + (i % 4) * 1.5f),
                        center = Offset(px, py),
                        alpha = 0.78f,
                    )
                }
            }

            if ("particles" in effects) {
                for (i in 0 until 18) {
                    val px = ((i * 41f) % 100f) / 100f * w
                    val py = ((i * 29f + activePhase * 100f) % 100f) / 100f * h
                    drawCircle(
                        color = if (i % 3 == 0) NeonGreen else CyberCyan,
                        radius = (2f + (i % 3) * 1.2f),
                        center = Offset(px, py),
                        alpha = 0.65f,
                    )
                }
            }

            if ("lightning" in effects || "thunder" in effects) {
                val boltAlpha = if ("thunder" in effects) (0.35f + 0.6f * ((sin(activePhase * 18f) + 1f) / 2f)) else 0.75f
                val path = Path().apply {
                    val startX = w * (0.25f + 0.5f * ((sin(activePhase * 6f) + 1f) / 2f))
                    moveTo(startX, 0f)
                    lineTo(startX - 24f, h * 0.28f)
                    lineTo(startX + 18f, h * 0.44f)
                    lineTo(startX - 16f, h * 0.72f)
                    lineTo(startX + 10f, h * 0.92f)
                }
                drawPath(path, ElectricBlue.copy(alpha = boltAlpha), style = Stroke(width = 7f, cap = StrokeCap.Round))
                drawPath(path, Color.White.copy(alpha = boltAlpha * 0.9f), style = Stroke(width = 2.5f, cap = StrokeCap.Round))
            }

            if ("neon" in effects) {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(ElectricBlue, NeonGreen)),
                    style = Stroke(width = 6f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
                )
            }

            if ("glitch" in effects || "rgb" in effects) {
                val barY = (activePhase * h) % h
                drawRect(
                    color = CyberCyan.copy(alpha = 0.24f),
                    topLeft = Offset(0f, barY),
                    size = androidx.compose.ui.geometry.Size(w, 8f),
                )
                drawRect(
                    color = Color(0x33FF3B7F),
                    topLeft = Offset(0f, (barY + h * 0.2f) % h),
                    size = androidx.compose.ui.geometry.Size(w, 6f),
                )
            }

            if ("motion_blur" in effects) {
                for (i in 0 until 6) {
                    val y = h * (0.15f + i * 0.14f)
                    val x = ((activePhase * 1.4f + i * 0.2f) % 1f) * w
                    drawLine(
                        color = Color.White.copy(alpha = 0.18f),
                        start = Offset(x - 60f, y),
                        end = Offset(x + 60f, y),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            if ("explosion_vfx" in effects) {
                val radius = (0.15f + 0.6f * activePhase) * w
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x66FF4D6A), Color(0x33FFB020), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.52f),
                        radius = radius,
                    ),
                    radius = radius,
                    center = Offset(w * 0.5f, h * 0.52f),
                )
            }

            if ("flash" in effects && activePhase in 0.45f..0.55f) {
                drawRect(color = Color.White.copy(alpha = 0.35f))
            }
        }

        // Caption overlay
        if (captionText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianVoid.copy(alpha = 0.72f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = captionText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NeonGreen,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
