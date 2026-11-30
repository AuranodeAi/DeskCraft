package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * AnimatedDeskCraftIcon
 *
 * Lightweight, accessibility-aware animated DeskCraft "D" monogram:
 * - Preserves the deep navy (#040D2D -> #09235E) and electric blue/cyan (#00F0FF -> #0052EA) identity
 * - Elliptical orbit animation sweeps smoothly from the left side of the "D" towards the right side of the "D"
 * - Automatically respects Android Accessibility "Remove animations" (ANIMATOR_DURATION_SCALE == 0f)
 * - Uses a single lightweight infinite animation phase so scrolling performance remains silky smooth
 */
@Composable
fun AnimatedDeskCraftIcon(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    showAura: Boolean = true,
    interactive: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val animationsEnabled = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        } catch (_: Exception) {
            true
        }
    }

    // Single lightweight phase driving the left-to-right orbital sweep and gentle glow
    val orbitPhase: Float = if (animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "deskcraft_orbit")
        val animatedPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit_phase"
        )
        animatedPhase
    } else {
        0.35f // Balanced static highlight frame when system animations are disabled
    }

    val coroutineScope = rememberCoroutineScope()
    val tapScale = remember { Animatable(1f) }

    Box(
        modifier = modifier
            .size(size)
            .testTag("deskcraft_animated_icon")
            .then(
                if (interactive) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onClick?.invoke()
                        if (animationsEnabled) {
                            coroutineScope.launch {
                                tapScale.animateTo(0.90f, spring(dampingRatio = 0.55f, stiffness = 600f))
                                tapScale.animateTo(1.0f, spring(dampingRatio = 0.45f, stiffness = 420f))
                            }
                        }
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)

            // 1. Deep Midnight Navy Squircle Backing
            val cornerRadius = w * 0.22f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF040D2D),
                        Color(0xFF071946),
                        Color(0xFF09235E)
                    ),
                    startY = 0f,
                    endY = h
                ),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )

            // Subtle electric blue inner border
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x6600F0FF),
                        Color(0x180077FE),
                        Color(0x4400D2FF)
                    )
                ),
                topLeft = Offset(1.5f, 1.5f),
                size = Size(w - 3f, h - 3f),
                cornerRadius = CornerRadius(cornerRadius - 1f, cornerRadius - 1f),
                style = Stroke(width = (w * 0.016f).coerceAtLeast(1f))
            )

            // 2. Soft Ambient Electric Blue Aura
            if (showAura) {
                val auraPulse = 0.24f + 0.14f * sin(orbitPhase * 2f * PI).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00E5FF).copy(alpha = auraPulse),
                            Color(0xFF0077FE).copy(alpha = auraPulse * 0.45f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = w * 0.48f
                    ),
                    radius = w * 0.48f,
                    center = center
                )
            }

            // Orbit ellipse geometry: tilted slightly (-18 deg) so the comet sweeps gracefully
            // from the left side of the "D" towards the right side of the "D" across the front!
            val rx = w * 0.43f
            val ry = h * 0.17f
            // Angle goes from PI (left) -> 0 (right) on front pass (phase 0..0.5),
            // and 0 -> -PI (right -> left) behind the D (phase 0.5..1.0).
            val theta = (PI - orbitPhase * 2.0 * PI)
            val isFrontPass = orbitPhase <= 0.5f

            // 3A. Back half of the tilted orbital ring (behind the "D")
            rotate(degrees = -18f, pivot = center) {
                drawOrbitArcTrack(
                    center = center,
                    rx = rx,
                    ry = ry,
                    startAngleRad = 0.0,
                    endAngleRad = -PI,
                    color = Color(0xFF0077FE).copy(alpha = 0.30f),
                    strokeWidth = (w * 0.018f).coerceAtLeast(1f)
                )
                if (!isFrontPass) {
                    drawOrbitComet(
                        center = center,
                        rx = rx,
                        ry = ry,
                        theta = theta,
                        width = w,
                        alphaMultiplier = 0.55f
                    )
                }
            }

            // 4. DeskCraft 3D "D" Monogram
            scale(tapScale.value, pivot = center) {
                val sf = w / 108f

                // Inner Perspective Counter
                val innerCounterPath = Path().apply {
                    moveTo(45f * sf, 39f * sf)
                    lineTo(55f * sf, 36f * sf)
                    cubicTo(68f * sf, 36f * sf, 78f * sf, 44f * sf, 78f * sf, 55f * sf)
                    cubicTo(78f * sf, 66f * sf, 68f * sf, 73f * sf, 55f * sf, 73f * sf)
                    lineTo(45f * sf, 73f * sf)
                    close()
                }
                drawPath(
                    path = innerCounterPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF041238), Color(0xFF082260)),
                        startY = 36f * sf,
                        endY = 73f * sf
                    )
                )

                // Outer Curving Electric Azure Loop of "D"
                val dLoopPath = Path().apply {
                    moveTo(27f * sf, 24f * sf)
                    cubicTo(27f * sf, 23f * sf, 29f * sf, 22f * sf, 32f * sf, 22f * sf)
                    lineTo(56f * sf, 22f * sf)
                    cubicTo(76f * sf, 22f * sf, 90f * sf, 36f * sf, 90f * sf, 55f * sf)
                    cubicTo(90f * sf, 74f * sf, 76f * sf, 86f * sf, 56f * sf, 86f * sf)
                    lineTo(45f * sf, 86f * sf)
                    lineTo(45f * sf, 73f * sf)
                    lineTo(55f * sf, 73f * sf)
                    cubicTo(69f * sf, 73f * sf, 78f * sf, 65f * sf, 78f * sf, 55f * sf)
                    cubicTo(78f * sf, 44f * sf, 68f * sf, 35f * sf, 55f * sf, 35f * sf)
                    lineTo(38f * sf, 35f * sf)
                    cubicTo(32f * sf, 35f * sf, 27f * sf, 31f * sf, 27f * sf, 24f * sf)
                    close()
                }
                drawPath(
                    path = dLoopPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF00E5FF), Color(0xFF0088FE), Color(0xFF0052EA)),
                        start = Offset(27f * sf, 22f * sf),
                        end = Offset(90f * sf, 86f * sf)
                    )
                )

                // Top Neon Cyan Gloss Arc Facet
                val topArcPath = Path().apply {
                    moveTo(27f * sf, 24f * sf)
                    cubicTo(27f * sf, 23f * sf, 29f * sf, 22f * sf, 32f * sf, 22f * sf)
                    lineTo(56f * sf, 22f * sf)
                    cubicTo(76f * sf, 22f * sf, 89f * sf, 35f * sf, 90f * sf, 50f * sf)
                    cubicTo(85f * sf, 38f * sf, 73f * sf, 31f * sf, 56f * sf, 31f * sf)
                    lineTo(35f * sf, 31f * sf)
                    cubicTo(30f * sf, 31f * sf, 27f * sf, 28f * sf, 27f * sf, 24f * sf)
                    close()
                }
                drawPath(
                    path = topArcPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF38E1FF), Color(0xFF00B4D8)),
                        startX = 27f * sf,
                        endX = 90f * sf
                    )
                )

                // Left Folded Isometric Ribbon Stem
                val stemPath = Path().apply {
                    moveTo(23f * sf, 54f * sf)
                    cubicTo(23f * sf, 50f * sf, 25f * sf, 47f * sf, 28f * sf, 45f * sf)
                    lineTo(45f * sf, 36f * sf)
                    lineTo(45f * sf, 75f * sf)
                    lineTo(23f * sf, 84f * sf)
                    close()
                }
                drawPath(
                    path = stemPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0077FE), Color(0xFF0050DE)),
                        startY = 36f * sf,
                        endY = 84f * sf
                    )
                )

                // Front Illuminated Cyan Wing of the Stem
                val cyanWingPath = Path().apply {
                    moveTo(23f * sf, 54f * sf)
                    cubicTo(24f * sf, 51f * sf, 26f * sf, 48f * sf, 29f * sf, 46f * sf)
                    lineTo(45f * sf, 36f * sf)
                    lineTo(45f * sf, 64f * sf)
                    lineTo(23f * sf, 80f * sf)
                    close()
                }
                drawPath(
                    path = cyanWingPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF00F0FF), Color(0xFF00A3FF)),
                        start = Offset(23f * sf, 46f * sf),
                        end = Offset(45f * sf, 64f * sf)
                    )
                )

                // Bottom 3D Crease Facet
                val bottomCreasePath = Path().apply {
                    moveTo(23f * sf, 84f * sf)
                    lineTo(45f * sf, 73f * sf)
                    lineTo(56f * sf, 73f * sf)
                    lineTo(45f * sf, 86f * sf)
                    close()
                }
                drawPath(
                    path = bottomCreasePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0038A8), Color(0xFF0055DD)),
                        startX = 23f * sf,
                        endX = 56f * sf
                    )
                )

                // Specular Gloss Highlight on Top Arc
                val specPath = Path().apply {
                    moveTo(38f * sf, 23.5f * sf)
                    lineTo(56f * sf, 23.5f * sf)
                    cubicTo(73f * sf, 23.5f * sf, 85f * sf, 34f * sf, 88f * sf, 48f * sf)
                }
                drawPath(
                    path = specPath,
                    color = Color.White.copy(alpha = 0.85f),
                    style = Stroke(
                        width = (w * 0.014f).coerceAtLeast(1f),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Apex Diamond Star Flare
                val starCenter = Offset(78f * sf, 28f * sf)
                val starScale = 0.9f + 0.2f * sin(orbitPhase * 2f * PI).toFloat()
                drawStar(
                    center = starCenter,
                    radius = w * 0.042f * starScale,
                    color = Color.White
                )
            }

            // 3B. Front half of the orbital track + Left-to-Right Comet Orb (in front of "D")
            rotate(degrees = -18f, pivot = center) {
                drawOrbitArcTrack(
                    center = center,
                    rx = rx,
                    ry = ry,
                    startAngleRad = PI,
                    endAngleRad = 0.0,
                    color = Color(0xFF00F0FF).copy(alpha = 0.55f),
                    strokeWidth = (w * 0.022f).coerceAtLeast(1.2f)
                )
                if (isFrontPass) {
                    drawOrbitComet(
                        center = center,
                        rx = rx,
                        ry = ry,
                        theta = theta,
                        width = w,
                        alphaMultiplier = 1f
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawOrbitArcTrack(
    center: Offset,
    rx: Float,
    ry: Float,
    startAngleRad: Double,
    endAngleRad: Double,
    color: Color,
    strokeWidth: Float
) {
    val steps = 20
    val path = Path()
    for (i in 0..steps) {
        val t = i.toDouble() / steps
        val angle = startAngleRad + (endAngleRad - startAngleRad) * t
        val x = center.x + (rx * cos(angle)).toFloat()
        val y = center.y + (ry * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawOrbitComet(
    center: Offset,
    rx: Float,
    ry: Float,
    theta: Double,
    width: Float,
    alphaMultiplier: Float
) {
    // Draw glowing trailing tail behind the comet (trailing toward the left)
    val tailSteps = 8
    for (i in 1..tailSteps) {
        val trailAngle = theta + (i * 0.09) // Behind the left-to-right motion
        val tx = center.x + (rx * cos(trailAngle)).toFloat()
        val ty = center.y + (ry * sin(trailAngle)).toFloat()
        val fade = (1f - (i.toFloat() / (tailSteps + 1))) * 0.7f * alphaMultiplier
        drawCircle(
            color = Color(0xFF00F0FF).copy(alpha = fade),
            radius = (width * 0.026f * (1f - i * 0.08f)).coerceAtLeast(1f),
            center = Offset(tx, ty)
        )
    }

    val px = center.x + (rx * cos(theta)).toFloat()
    val py = center.y + (ry * sin(theta)).toFloat()

    // Outer cyan glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF00F0FF).copy(alpha = 0.85f * alphaMultiplier),
                Color.Transparent
            ),
            center = Offset(px, py),
            radius = width * 0.08f
        ),
        radius = width * 0.08f,
        center = Offset(px, py)
    )
    // Bright white-cyan core
    drawCircle(
        color = Color.White.copy(alpha = alphaMultiplier),
        radius = (width * 0.026f).coerceAtLeast(1.5f),
        center = Offset(px, py)
    )
}

/**
 * AnimatedNexDayIcon alias for backward compatibility across the codebase
 */
@Composable
fun AnimatedNexDayIcon(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    showAura: Boolean = true,
    interactive: Boolean = true
) {
    AnimatedDeskCraftIcon(
        modifier = modifier,
        size = size,
        showAura = showAura,
        interactive = interactive
    )
}

private fun DrawScope.drawStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        val innerRadius = radius * 0.28f
        for (i in 0 until 8) {
            val r = if (i % 2 == 0) radius else innerRadius
            val angle = (i * 45f - 90f) * (PI / 180f)
            val x = center.x + (r * cos(angle)).toFloat()
            val y = center.y + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path = path, color = color, style = Fill)
}
