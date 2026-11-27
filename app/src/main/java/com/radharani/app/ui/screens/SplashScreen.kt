package com.radharani.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.radharani.app.ui.screens.components.AppLogo
import com.radharani.app.ui.screens.components.LightNavigationBarIcons
import com.radharani.app.util.AppLinks
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private val SplashBgCenter = Color(0xFF22338A)   // same as the system splash icon circle
private val SplashBgEdge = Color(0xFF0E1547)     // same as the system splash background
private val Gold = Color(0xFFFFCF6B)

private const val SPLASH_MS = 2100L

/** A different holy name each day, so the splash feels fresh on every visit. */
private val NaamOfTheDay = listOf(
    "राधे राधे" to "Radhe Radhe",
    "जय श्री कृष्ण" to "Jai Shri Krishna",
    "हरे कृष्ण" to "Hare Krishna",
    "श्री कृष्णः शरणं मम" to "Shri Krishnah Sharanam Mama",
    "ॐ नमो भगवते वासुदेवाय" to "Om Namo Bhagavate Vasudevaya",
    "जय श्री राधे" to "Jai Shri Radhe",
    "गोविन्द गोपाल" to "Govinda Gopala",
)

private fun greetingForNow(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..11 -> "🌅  Suprabhat"
    in 12..16 -> "☀️  Shubh Dopahar"
    in 17..20 -> "🪔  Shubh Sandhya"
    else -> "🌙  Shubh Ratri"
}

/**
 * Calm, professional splash: the app icon with a single gold ring that draws once,
 * the app name, a time-of-day greeting and a "naam of the day". ~2 s, tap to skip.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val finish by rememberUpdatedState(onFinished)
    LightNavigationBarIcons()

    val naam = remember { NaamOfTheDay[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % NaamOfTheDay.size] }
    val greeting = remember { greetingForNow() }

    val logoScale = remember { Animatable(0.86f) }
    val logoAlpha = remember { Animatable(0f) }
    val ring = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textRise = remember { Animatable(16f) }
    val footerAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(350)) }
        launch { logoScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)) }
        launch { delay(150); ring.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
        launch {
            delay(300)
            launch { textAlpha.animateTo(1f, tween(500)) }
            textRise.animateTo(0f, tween(500, easing = FastOutSlowInEasing))
        }
        launch { delay(650); footerAlpha.animateTo(1f, tween(500)) }
        delay(SPLASH_MS)
        finish()
    }

    val breathe by rememberInfiniteTransition(label = "breathe").animateFloat(
        0.92f, 1.06f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(SplashBgCenter, SplashBgEdge), radius = 1400f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { finish() }
    ) {
        // Time-of-day greeting at the top
        Text(
            greeting,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 28.dp)
                .graphicsLayer { alpha = footerAlpha.value }
        )

        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                // Soft breathing glow
                Box(
                    Modifier
                        .size(190.dp)
                        .graphicsLayer { scaleX = breathe; scaleY = breathe; alpha = logoAlpha.value }
                        .background(
                            Brush.radialGradient(listOf(Gold.copy(alpha = 0.22f), Color.Transparent)),
                            CircleShape
                        )
                )
                // Thin gold ring that draws itself once
                Canvas(Modifier.size(172.dp)) {
                    val stroke = 2.dp.toPx()
                    drawCircle(Color.White.copy(alpha = 0.08f), radius = size.minDimension / 2 - stroke, style = Stroke(stroke))
                    drawArc(
                        brush = Brush.sweepGradient(listOf(Gold.copy(alpha = 0.2f), Gold, Gold.copy(alpha = 0.2f))),
                        startAngle = -90f,
                        sweepAngle = 360f * ring.value,
                        useCenter = false,
                        topLeft = Offset(stroke, stroke),
                        size = androidx.compose.ui.geometry.Size(size.width - 2 * stroke, size.height - 2 * stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                AppLogo(
                    size = 124.dp,
                    elevation = 18.dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = logoScale.value; scaleY = logoScale.value; alpha = logoAlpha.value
                    }
                )
            }

            Spacer(Modifier.height(26.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textRise.value * density
                }
            ) {
                Text(
                    AppLinks.APP_NAME,
                    style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 0.5.sp),
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(width = 18.dp, height = 1.dp).background(Gold.copy(alpha = 0.6f)))
                    Text(
                        "  STORIES · BHAJANS · MANTRA JAAP  ",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = Gold.copy(alpha = 0.9f)
                    )
                    Box(Modifier.size(width = 18.dp, height = 1.dp).background(Gold.copy(alpha = 0.6f)))
                }
            }
        }

        // Naam of the day
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp)
                .graphicsLayer { alpha = footerAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "TODAY'S NAAM",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                color = Color.White.copy(alpha = 0.5f)
            )
            Text(
                "॥ ${naam.first} ॥",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )
            Text(
                naam.second,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}
