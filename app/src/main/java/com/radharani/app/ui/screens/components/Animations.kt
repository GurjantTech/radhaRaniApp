package com.radharani.app.ui.screens.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Remembers which items have already played their entrance animation,
 * so scrolling back up doesn't replay it.
 */
class RevealTracker {
    private val seen = mutableSetOf<Any>()
    fun shouldAnimate(key: Any): Boolean = key !in seen
    fun markSeen(key: Any) { seen += key }
}

@Composable
fun rememberRevealTracker(): RevealTracker = remember { RevealTracker() }

/** Fade + rise + slight scale the first time an item appears. [index] staggers neighbours. */
@Composable
fun Modifier.revealOnce(key: Any, tracker: RevealTracker, index: Int = 0): Modifier {
    val animate = remember(key) { tracker.shouldAnimate(key) }
    val progress = remember(key) { Animatable(if (animate) 0f else 1f) }
    val rise = with(LocalDensity.current) { 40.dp.toPx() }
    LaunchedEffect(key) {
        if (animate) {
            tracker.markSeen(key)
            delay(index.coerceAtMost(6) * 55L)
            progress.animateTo(1f, tween(480, easing = LinearOutSlowInEasing))
        }
    }
    return this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * rise
        val s = 0.95f + 0.05f * p
        scaleX = s
        scaleY = s
    }
}

/** Shrinks slightly while pressed, then springs back. */
@Composable
fun Modifier.pressScale(interactionSource: InteractionSource, pressedScale: Float = 0.96f): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "pressScale"
    )
    return this.graphicsLayer { scaleX = scale; scaleY = scale }
}

/** Animates from 0 to [target] once, for stat counters. */
@Composable
fun rememberCountUp(target: Long, durationMillis: Int = 1400): Long {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(target) {
        anim.animateTo(target.toFloat(), tween(durationMillis, easing = FastOutSlowInEasing))
    }
    return anim.value.toLong()
}

/** Expanding, fading rings behind a play button. */
@Composable
fun PulseHalo(size: Dp, color: Color = Color.White, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "halo")
    val t by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "haloT"
    )
    Canvas(modifier.size(size)) {
        val base = this.size.minDimension / 2f * 0.55f
        for (offset in listOf(0f, 0.5f)) {
            val p = (t + offset) % 1f
            drawCircle(
                color = color.copy(alpha = (1f - p) * 0.55f),
                radius = base + (this.size.minDimension / 2f - base) * p,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}
