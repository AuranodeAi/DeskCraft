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
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurfaceLight
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * AnimatedNexDayIcon
 *
 * A luxury animated icon for NexDay featuring:
 * 1. Pulsing radial ambient gold aura
 * 2. Continuous rotating celestial orbit ring with shimmering stars
 * 3. Breathing golden shield crest
 * 4. 3D-embossed "N" monogram with calendar header loops
 * 5. Twinkling morning star at the crest apex
 * 6. Interactive spring bounce on tap
 */
@Composable
fun AnimatedNexDayIcon(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    showAura: Boolean = true,
    interactive: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nexday_icon_anim")

    // 1. Continuous slow rotation of orbit rays (360 degrees in 10s)
    val orbitRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_rot"
    )

    // 2. Continuous reverse rotation for outer particles (360 degrees in 14s)
    val counterRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "counter_rot"
    )

    // 3. Ambient aura pulse (alpha 0.15f -> 0.40f)
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )

    // 4. Subtle crest breathing scale (0.97f -> 1.03f)
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )

    // 5. Morning star twinkle (scale 0.75f -> 1.35f, alpha 0.4f -> 1.0f)
    val starScale by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_scale"
    )

    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha"
    )

    // Interactive bounce on tap
    val tapScale = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .size(size)
            .testTag("animated_nexday_icon")
            .then(
                if (interactive) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        coroutineScope.launch {
                            tapScale.animateTo(0.88f, animationSpec = tween(80))
                            tapScale.animateTo(
                                1f,
                                animationSpec = spring(dampingRatio = 0.45f, stiffness = 400f)
                            )
                        }
                    }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val canvasWidth = this.size.width
            val canvasHeight = this.size.height
            val centerX = canvasWidth / 2f
            val centerY = canvasHeight / 2f

            val totalScale = breathingScale * tapScale.value

            // 1. Ambient Glow Aura
            if (showAura) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = auraAlpha),
                            ChampagneGoldLight.copy(alpha = auraAlpha * 0.4f),
                            Color.Transparent
                        ),
                        center = Offset(centerX, centerY),
                        radius = canvasWidth * 0.48f
                    ),
                    radius = canvasWidth * 0.48f,
                    center = Offset(centerX, centerY)
                )
            }

            // 2. Rotating Celestial Orbit Rings & Rays
            rotate(orbitRotation, pivot = Offset(centerX, centerY)) {
                // Outer subtle dotted ring
                drawCircle(
                    color = ChampagneGold.copy(alpha = 0.28f),
                    radius = canvasWidth * 0.42f,
                    center = Offset(centerX, centerY),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)
                    )
                )

                // 8 Sunburst rays
                val rayLength = canvasWidth * 0.08f
                val rayInnerRadius = canvasWidth * 0.36f
                for (i in 0 until 8) {
                    val angle = (i * 45f) * (PI / 180f)
                    val startX = centerX + (rayInnerRadius * cos(angle)).toFloat()
                    val startY = centerY + (rayInnerRadius * sin(angle)).toFloat()
                    val endX = centerX + ((rayInnerRadius + rayLength) * cos(angle)).toFloat()
                    val endY = centerY + ((rayInnerRadius + rayLength) * sin(angle)).toFloat()

                    drawLine(
                        color = ChampagneGold.copy(alpha = 0.35f),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Orbiting planetary spark
                val sparkAngle = (45f) * (PI / 180f)
                val sparkX = centerX + (canvasWidth * 0.42f * cos(sparkAngle)).toFloat()
                val sparkY = centerY + (canvasWidth * 0.42f * sin(sparkAngle)).toFloat()
                drawCircle(
                    color = Color.White,
                    radius = 2.5.dp.toPx(),
                    center = Offset(sparkX, sparkY)
                )
            }

            // Counter-rotating subtle particle dots
            rotate(counterRotation, pivot = Offset(centerX, centerY)) {
                val p1Angle = 135f * (PI / 180f)
                val p1X = centerX + (canvasWidth * 0.42f * cos(p1Angle)).toFloat()
                val p1Y = centerY + (canvasWidth * 0.42f * sin(p1Angle)).toFloat()
                drawCircle(
                    color = ChampagneGoldLight,
                    radius = 2.dp.toPx(),
                    center = Offset(p1X, p1Y)
                )
            }

            // 3. Core Shield Crest and Monogram (with breathing & tap scale)
            scale(scale = totalScale, pivot = Offset(centerX, centerY)) {
                val crestWidth = canvasWidth * 0.58f
                val crestHeight = canvasHeight * 0.62f
                val halfW = crestWidth / 2f

                // Shield Path
                val shieldPath = Path().apply {
                    moveTo(centerX, centerY - crestHeight * 0.50f)
                    lineTo(centerX + halfW, centerY - crestHeight * 0.30f)
                    lineTo(centerX + halfW, centerY + crestHeight * 0.20f)
                    lineTo(centerX, centerY + crestHeight * 0.50f)
                    lineTo(centerX - halfW, centerY + crestHeight * 0.20f)
                    lineTo(centerX - halfW, centerY - crestHeight * 0.30f)
                    close()
                }

                // Shield background fill (Dark luxury navy surface)
                drawPath(
                    path = shieldPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NavySurfaceLight,
                            NavyPrimary,
                            NavyDark
                        ),
                        startY = centerY - crestHeight * 0.50f,
                        endY = centerY + crestHeight * 0.50f
                    ),
                    style = Fill
                )

                // Shield inner gold ambient wash
                drawPath(
                    path = shieldPath,
                    color = ChampagneGold.copy(alpha = 0.12f),
                    style = Fill
                )

                // Shield gold border
                drawPath(
                    path = shieldPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            ChampagneGoldLight,
                            ChampagneGold,
                            Color(0xFFAA8022)
                        )
                    ),
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // 4. Calendar Header Accent
                val calHeaderTop = centerY - crestHeight * 0.36f
                val calHeaderWidth = crestWidth * 0.70f
                val calHeaderHeight = crestHeight * 0.08f

                // Calendar top bar
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(ChampagneGold, ChampagneGoldLight, ChampagneGold)
                    ),
                    topLeft = Offset(centerX - calHeaderWidth / 2f, calHeaderTop),
                    size = Size(calHeaderWidth, calHeaderHeight),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )

                // 3 Calendar binder loops
                val loopSpacing = calHeaderWidth * 0.28f
                for (step in listOf(-loopSpacing, 0f, loopSpacing)) {
                    val loopX = centerX + step
                    val loopY = calHeaderTop - 2.dp.toPx()
                    drawLine(
                        color = Color.White,
                        start = Offset(loopX, loopY - 3.dp.toPx()),
                        end = Offset(loopX, loopY + 3.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // 5. Stylized 3D "N" Monogram
                val nTop = calHeaderTop + calHeaderHeight + 4.dp.toPx()
                val nBottom = centerY + crestHeight * 0.32f
                val nHeight = nBottom - nTop
                val nWidth = crestWidth * 0.56f
                val nLeft = centerX - nWidth / 2f
                val nRight = centerX + nWidth / 2f
                val pillarWidth = nWidth * 0.25f

                // Left Pillar (highlight gold)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFF4D0), ChampagneGoldLight, ChampagneGold)
                    ),
                    topLeft = Offset(nLeft, nTop),
                    size = Size(pillarWidth, nHeight),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                )

                // Right Pillar (shaded metallic bronze/gold for 3D depth)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(ChampagneGold, Color(0xFFAA8022), Color(0xFF7A5912))
                    ),
                    topLeft = Offset(nRight - pillarWidth, nTop),
                    size = Size(pillarWidth, nHeight),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                )

                // Diagonal Strike of the "N"
                val diagonalPath = Path().apply {
                    moveTo(nLeft + pillarWidth * 0.2f, nTop)
                    lineTo(nLeft + pillarWidth * 1.0f, nTop)
                    lineTo(nRight, nBottom)
                    lineTo(nRight - pillarWidth * 0.8f, nBottom)
                    close()
                }

                drawPath(
                    path = diagonalPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFF7DE9B),
                            ChampagneGold,
                            Color(0xFF99731E)
                        ),
                        start = Offset(nLeft, nTop),
                        end = Offset(nRight, nBottom)
                    ),
                    style = Fill
                )

                // Bevel highlight on the diagonal
                drawLine(
                    color = Color.White.copy(alpha = 0.7f),
                    start = Offset(nLeft + pillarWidth * 0.4f, nTop),
                    end = Offset(nRight - pillarWidth * 0.2f, nBottom),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 6. Brilliant Morning Star / Sparkle of NexDay at top-right
            val starCenterX = centerX + canvasWidth * 0.22f
            val starCenterY = centerY - canvasHeight * 0.24f

            scale(scale = starScale, pivot = Offset(starCenterX, starCenterY)) {
                drawStar(
                    center = Offset(starCenterX, starCenterY),
                    radius = canvasWidth * 0.08f,
                    color = Color.White.copy(alpha = starAlpha)
                )
                // Center pinpoint
                drawCircle(
                    color = Color(0xFFFFF8E7),
                    radius = canvasWidth * 0.02f,
                    center = Offset(starCenterX, starCenterY)
                )
            }
        }
    }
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
