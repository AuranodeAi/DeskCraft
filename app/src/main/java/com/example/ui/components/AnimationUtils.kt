package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch

/**
 * Reusable micro-interaction modifier that applies a smooth, tactile spring bounce
 * when tapped/pressed, elevating the feel of buttons, cards, and icons across DeskCraft.
 */
fun Modifier.bounceClick(
    scaleDown: Float = 0.92f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            scale.animateTo(scaleDown, spring(dampingRatio = 0.6f, stiffness = 600f))
        } else {
            scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 500f))
        }
    }

    this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Continuous smooth rotation modifier for refresh/sync icons and spinners.
 */
fun Modifier.spinAnimation(isSpinning: Boolean, durationMillis: Int = 1200): Modifier = composed {
    if (!isSpinning) return@composed this

    val transition = rememberInfiniteTransition(label = "spin_anim")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_angle"
    )

    this.rotate(angle)
}

/**
 * Animated rotation transition for expand/collapse chevrons or toggles.
 */
fun Modifier.expandRotation(isExpanded: Boolean): Modifier = composed {
    val rotation = remember { Animatable(if (isExpanded) 180f else 0f) }
    LaunchedEffect(isExpanded) {
        rotation.animateTo(
            targetValue = if (isExpanded) 180f else 0f,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f)
        )
    }
    this.rotate(rotation.value)
}

/**
 * Subtle pulse animation for highlighted badges or important action items.
 */
fun Modifier.subtlePulse(enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this

    val transition = rememberInfiniteTransition(label = "pulse_anim")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    this.scale(scale)
}
