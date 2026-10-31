package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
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
 * A luxury 3D animated icon representing DeskCraft:
 * 1. Deep midnight-navy squircle backing (#040D2D -> #081848)
 * 2. Continuous rotating celestial orbit ring with electric cyan particles
 * 3. 3D folded geometric letter "D" featuring cyan (#00F0FF) to royal azure (#0077FE) ribbons
 * 4. Deep 3D perspective shadow facet in the inner counter
 * 5. Dynamic glint / specular gleam gliding smoothly across the top crest
 * 6. Twinkling 8-point diamond star flare at the apex
 * 7. Tactile interactive spring bounce on tap
 */
@Composable
fun AnimatedDeskCraftIcon(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    showAura: Boolean = true,
    interactive: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "deskcraft_icon_anim")

    // 1. Continuous slow rotation of outer orbit ring (360 deg in 10s)
    val orbitRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_rot"
    )

    // 2. Continuous counter rotation for floating particles (360 deg in 14s)
    val counterRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "counter_rot"
    )

    // 3. Ambient cyan aura pulse (alpha 0.18f -> 0.45f)
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )

    // 4. Subtle 3D breathing scale of the "D" crest (1.0f -> 1.035f)
    val crestBreathing by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crest_breath"
    )

    // 5. Twinkling star flare rotation and scale at crest apex
    val starScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_scale"
    )

    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 90f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_rot"
    )

    // 6. Interactive spring bounce on tap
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
                        coroutineScope.launch {
                            tapScale.animateTo(0.88f, spring(dampingRatio = 0.5f, stiffness = 600f))
                            tapScale.animateTo(1.0f, spring(dampingRatio = 0.4f, stiffness = 400f))
                        }
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val canvasWidth = this.size.width
            val canvasHeight = this.size.height
            val center = Offset(canvasWidth / 2f, canvasHeight / 2f)

            // Combined scale: breathing + tap interaction
            val totalScale = crestBreathing * tapScale.value

            // 1. Outer Midnight Blue Squircle Backing
            val cornerRadius = canvasWidth * 0.22f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF040D2D),
                        Color(0xFF071946),
                        Color(0xFF09235E)
                    ),
                    startY = 0f,
                    endY = canvasHeight
                ),
                topLeft = Offset.Zero,
                size = Size(canvasWidth, canvasHeight),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )

            // Squircle subtle inner border
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x5500F0FF),
                        Color(0x110077FE),
                        Color(0x3300D2FF)
                    )
                ),
                topLeft = Offset(1.5f, 1.5f),
                size = Size(canvasWidth - 3f, canvasHeight - 3f),
                cornerRadius = CornerRadius(cornerRadius - 1f, cornerRadius - 1f),
                style = Stroke(width = canvasWidth * 0.015f)
            )

            // 2. Ambient Pulsing Radial Aura
            if (showAura) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00E5FF).copy(alpha = auraAlpha * 0.45f),
                            Color(0xFF0077FE).copy(alpha = auraAlpha * 0.2f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = canvasWidth * 0.48f
                    ),
                    radius = canvasWidth * 0.48f,
                    center = center
                )
            }

            // 3. Rotating Celestial Orbit Rings & Particles
            rotate(orbitRotation, pivot = center) {
                // Circular Orbit Ring
                drawCircle(
                    color = Color(0x3300E5FF),
                    radius = canvasWidth * 0.40f,
                    center = center,
                    style = Stroke(
                        width = canvasWidth * 0.012f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 16f), 0f)
                    )
                )

                // 4 Cardinal Star Nodes
                val ringRadius = canvasWidth * 0.40f
                for (i in 0 until 4) {
                    val angle = (i * 90f) * (PI / 180f)
                    val px = center.x + (ringRadius * cos(angle)).toFloat()
                    val py = center.y + (ringRadius * sin(angle)).toFloat()
                    drawCircle(
                        color = Color(0xFF00F0FF),
                        radius = canvasWidth * 0.02f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = canvasWidth * 0.01f,
                        center = Offset(px, py)
                    )
                }
            }

            rotate(counterRotation, pivot = center) {
                val outerRadius = canvasWidth * 0.44f
                for (i in 0 until 6) {
                    val angle = (i * 60f + 30f) * (PI / 180f)
                    val px = center.x + (outerRadius * cos(angle)).toFloat()
                    val py = center.y + (outerRadius * sin(angle)).toFloat()
                    drawCircle(
                        color = Color(0x8838E1FF),
                        radius = canvasWidth * 0.012f,
                        center = Offset(px, py)
                    )
                }
            }

            // 4. Main 3D DeskCraft "D" Emblem (Scale applied with pivot at center)
            scale(totalScale, pivot = center) {
                val scaleFactor = canvasWidth / 108f

                // --- Part A: Inner Perspective Shadow (Deep 3D Counter) ---
                val innerCounterPath = Path().apply {
                    moveTo(45f * scaleFactor, 39f * scaleFactor)
                    lineTo(55f * scaleFactor, 36f * scaleFactor)
                    cubicTo(
                        68f * scaleFactor, 36f * scaleFactor,
                        78f * scaleFactor, 44f * scaleFactor,
                        78f * scaleFactor, 55f * scaleFactor
                    )
                    cubicTo(
                        78f * scaleFactor, 66f * scaleFactor,
                        68f * scaleFactor, 73f * scaleFactor,
                        55f * scaleFactor, 73f * scaleFactor
                    )
                    lineTo(45f * scaleFactor, 73f * scaleFactor)
                    close()
                }
                drawPath(
                    path = innerCounterPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF041238), Color(0xFF082260)),
                        startY = 36f * scaleFactor,
                        endY = 73f * scaleFactor
                    )
                )

                // --- Part B: Outer Curving Azure Loop of "D" ---
                val dLoopPath = Path().apply {
                    moveTo(27f * scaleFactor, 24f * scaleFactor)
                    cubicTo(
                        27f * scaleFactor, 23f * scaleFactor,
                        29f * scaleFactor, 22f * scaleFactor,
                        32f * scaleFactor, 22f * scaleFactor
                    )
                    lineTo(56f * scaleFactor, 22f * scaleFactor)
                    cubicTo(
                        76f * scaleFactor, 22f * scaleFactor,
                        90f * scaleFactor, 36f * scaleFactor,
                        90f * scaleFactor, 55f * scaleFactor
                    )
                    cubicTo(
                        90f * scaleFactor, 74f * scaleFactor,
                        76f * scaleFactor, 86f * scaleFactor,
                        56f * scaleFactor, 86f * scaleFactor
                    )
                    lineTo(45f * scaleFactor, 86f * scaleFactor)
                    lineTo(45f * scaleFactor, 73f * scaleFactor)
                    lineTo(55f * scaleFactor, 73f * scaleFactor)
                    cubicTo(
                        69f * scaleFactor, 73f * scaleFactor,
                        78f * scaleFactor, 65f * scaleFactor,
                        78f * scaleFactor, 55f * scaleFactor
                    )
                    cubicTo(
                        78f * scaleFactor, 44f * scaleFactor,
                        68f * scaleFactor, 35f * scaleFactor,
                        55f * scaleFactor, 35f * scaleFactor
                    )
                    lineTo(38f * scaleFactor, 35f * scaleFactor)
                    cubicTo(
                        32f * scaleFactor, 35f * scaleFactor,
                        27f * scaleFactor, 31f * scaleFactor,
                        27f * scaleFactor, 24f * scaleFactor
                    )
                    close()
                }
                drawPath(
                    path = dLoopPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF00E5FF),
                            Color(0xFF0088FE),
                            Color(0xFF0052EA)
                        ),
                        start = Offset(27f * scaleFactor, 22f * scaleFactor),
                        end = Offset(90f * scaleFactor, 86f * scaleFactor)
                    )
                )

                // --- Part C: Top Neon Cyan Gloss Arc Facet ---
                val topArcPath = Path().apply {
                    moveTo(27f * scaleFactor, 24f * scaleFactor)
                    cubicTo(
                        27f * scaleFactor, 23f * scaleFactor,
                        29f * scaleFactor, 22f * scaleFactor,
                        32f * scaleFactor, 22f * scaleFactor
                    )
                    lineTo(56f * scaleFactor, 22f * scaleFactor)
                    cubicTo(
                        76f * scaleFactor, 22f * scaleFactor,
                        89f * scaleFactor, 35f * scaleFactor,
                        90f * scaleFactor, 50f * scaleFactor
                    )
                    cubicTo(
                        85f * scaleFactor, 38f * scaleFactor,
                        73f * scaleFactor, 31f * scaleFactor,
                        56f * scaleFactor, 31f * scaleFactor
                    )
                    lineTo(35f * scaleFactor, 31f * scaleFactor)
                    cubicTo(
                        30f * scaleFactor, 31f * scaleFactor,
                        27f * scaleFactor, 28f * scaleFactor,
                        27f * scaleFactor, 24f * scaleFactor
                    )
                    close()
                }
                drawPath(
                    path = topArcPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF38E1FF), Color(0xFF00B4D8)),
                        startX = 27f * scaleFactor,
                        endX = 90f * scaleFactor
                    )
                )

                // --- Part D: Left Folded Isometric Ribbon Stem ---
                val stemPath = Path().apply {
                    moveTo(23f * scaleFactor, 54f * scaleFactor)
                    cubicTo(
                        23f * scaleFactor, 50f * scaleFactor,
                        25f * scaleFactor, 47f * scaleFactor,
                        28f * scaleFactor, 45f * scaleFactor
                    )
                    lineTo(45f * scaleFactor, 36f * scaleFactor)
                    lineTo(45f * scaleFactor, 75f * scaleFactor)
                    lineTo(23f * scaleFactor, 84f * scaleFactor)
                    close()
                }
                drawPath(
                    path = stemPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0077FE), Color(0xFF0050DE)),
                        startY = 36f * scaleFactor,
                        endY = 84f * scaleFactor
                    )
                )

                // --- Part E: Front Illuminated Cyan Wing of the Stem ---
                val cyanWingPath = Path().apply {
                    moveTo(23f * scaleFactor, 54f * scaleFactor)
                    cubicTo(
                        24f * scaleFactor, 51f * scaleFactor,
                        26f * scaleFactor, 48f * scaleFactor,
                        29f * scaleFactor, 46f * scaleFactor
                    )
                    lineTo(45f * scaleFactor, 36f * scaleFactor)
                    lineTo(45f * scaleFactor, 64f * scaleFactor)
                    lineTo(23f * scaleFactor, 80f * scaleFactor)
                    close()
                }
                drawPath(
                    path = cyanWingPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF00F0FF), Color(0xFF00A3FF)),
                        start = Offset(23f * scaleFactor, 46f * scaleFactor),
                        end = Offset(45f * scaleFactor, 64f * scaleFactor)
                    )
                )

                // --- Part F: Bottom 3D Crease Transition Facet ---
                val bottomCreasePath = Path().apply {
                    moveTo(23f * scaleFactor, 84f * scaleFactor)
                    lineTo(45f * scaleFactor, 73f * scaleFactor)
                    lineTo(56f * scaleFactor, 73f * scaleFactor)
                    lineTo(45f * scaleFactor, 86f * scaleFactor)
                    lineTo(23f * scaleFactor, 84f * scaleFactor)
                    close()
                }
                drawPath(
                    path = bottomCreasePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0038A8), Color(0xFF0055DD)),
                        startX = 23f * scaleFactor,
                        endX = 56f * scaleFactor
                    )
                )

                // --- Part G: Specular Gloss Highlight on Top Arc ---
                val specPath = Path().apply {
                    moveTo(38f * scaleFactor, 23.5f * scaleFactor)
                    lineTo(56f * scaleFactor, 23.5f * scaleFactor)
                    cubicTo(
                        73f * scaleFactor, 23.5f * scaleFactor,
                        85f * scaleFactor, 34f * scaleFactor,
                        88f * scaleFactor, 48f * scaleFactor
                    )
                }
                drawPath(
                    path = specPath,
                    color = Color.White.copy(alpha = 0.85f),
                    style = Stroke(
                        width = canvasWidth * 0.015f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // 5. Twinkling Diamond Star Flare at the Apex
                val starCenterX = 78f * scaleFactor
                val starCenterY = 28f * scaleFactor
                val baseStarRadius = canvasWidth * 0.045f * starScale

                rotate(starRotation, pivot = Offset(starCenterX, starCenterY)) {
                    drawStar(
                        center = Offset(starCenterX, starCenterY),
                        radius = baseStarRadius,
                        color = Color.White
                    )
                }
                drawCircle(
                    color = Color(0xFFD8F6FF),
                    radius = canvasWidth * 0.018f,
                    center = Offset(starCenterX, starCenterY)
                )
            }
        }
    }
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

/**
 * Draws an 8-pointed luxury diamond star
 */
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
