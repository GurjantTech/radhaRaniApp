package com.radharani.app.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.radharani.app.R
import com.radharani.app.ui.screens.components.AppLogo
import com.radharani.app.ui.screens.components.LightNavigationBarIcons
import com.radharani.app.ui.screens.components.PlayBadge
import com.radharani.app.ui.theme.LotusPink
import com.radharani.app.ui.theme.Marigold
import com.radharani.app.ui.theme.MarigoldLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class OnboardPage(
    val eyebrow: String,
    val title: String,
    val body: String,
    val gradient: List<Color>,
    val accent: Color,
)

private val Pages = listOf(
    OnboardPage(
        eyebrow = "RADHE RADHE 🙏",
        title = "Welcome to\nRadha Rani",
        body = "A joyful world of Krishna stories, bhajans and mantras — made with love for little devotees.",
        gradient = listOf(Color(0xFF0F1A52), Color(0xFF2A3F9E), Color(0xFF5B3FB0)),
        accent = MarigoldLight,
    ),
    OnboardPage(
        eyebrow = "STORIES & SHORTS",
        title = "Stories that\nteach the heart",
        body = "Moral stories and bite-size Shorts full of Krishna's wisdom — kindness, courage, patience and more.",
        gradient = listOf(Color(0xFF6B1240), Color(0xFFD6457F), Color(0xFFFF8A65)),
        accent = Color(0xFFFFE0EA),
    ),
    OnboardPage(
        eyebrow = "MANTRA JAAP",
        title = "Chant with your\nown mala",
        body = "Count your jaap on a 108-bead mala with Radhe Radhe and 4 more mantras — and learn what each one means.",
        gradient = listOf(Color(0xFF6A2600), Color(0xFFE0701A), Color(0xFFFFC25C)),
        accent = Color(0xFFFFF0D0),
    ),
    OnboardPage(
        eyebrow = "FAVOURITES",
        title = "Keep the videos\nyou love",
        body = "Tap ♡ to save your favourite stories, and check for new videos whenever they arrive.",
        gradient = listOf(Color(0xFF2E1065), Color(0xFF6D3FD1), Color(0xFFE8457C)),
        accent = Color(0xFFF1E6FF),
    ),
)

/** Four swipeable intro pages shown once after the first launch. */
@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    LightNavigationBarIcons()
    val pager = rememberPagerState { Pages.size }
    val scope = rememberCoroutineScope()

    // Background colours blend smoothly while swiping between pages.
    val position = pager.currentPage + pager.currentPageOffsetFraction
    val from = Pages[position.toInt().coerceIn(0, Pages.lastIndex)]
    val to = Pages[(position.toInt() + 1).coerceIn(0, Pages.lastIndex)]
    val t = (position - position.toInt()).coerceIn(0f, 1f)
    val colors = from.gradient.indices.map { lerp(from.gradient[it], to.gradient[it], t) }
    val isLast = pager.currentPage == Pages.lastIndex

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors))
    ) {
        BackgroundSparkles()

        Column(Modifier.fillMaxSize()) {
            // Skip
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                val skipAlpha by animateFloatAsState(if (isLast) 0f else 1f, label = "skip")
                Text(
                    "Skip",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier
                        .graphicsLayer { alpha = skipAlpha }
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable(enabled = !isLast, onClick = onFinished)
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }

            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f)
            ) { page ->
                PageContent(page, pager)
            }

            BottomBar(
                pager = pager,
                isLast = isLast,
                accentText = colors[0],
                onNext = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                onFinish = onFinished,
            )
        }
    }
}

@Composable
private fun PageContent(page: Int, pager: PagerState) {
    val data = Pages[page]
    // -1..1 distance of this page from the centre, for parallax.
    val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
    val visible = 1f - abs(offset).coerceIn(0f, 1f)

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(320.dp)
                .graphicsLayer {
                    // Illustration drifts slower than the page and shrinks slightly.
                    translationX = offset * size.width * 0.35f
                    val s = 0.82f + 0.18f * visible
                    scaleX = s; scaleY = s
                    alpha = 0.3f + 0.7f * visible
                },
            contentAlignment = Alignment.Center
        ) {
            when (page) {
                0 -> WelcomeIllustration()
                1 -> StoriesIllustration()
                2 -> JaapIllustration(active = pager.currentPage == 2)
                else -> FavouritesIllustration()
            }
        }

        Spacer(Modifier.height(28.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                translationX = offset * size.width * 0.15f
                alpha = visible
            }
        ) {
            Text(
                data.eyebrow,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                color = data.accent,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                data.title,
                style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 36.sp),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                data.body,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BottomBar(
    pager: PagerState,
    isLast: Boolean,
    accentText: Color,
    onNext: () -> Unit,
    onFinish: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Animated page dots
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Pages.indices.forEach { i ->
                val selected = pager.currentPage == i
                val width by animateDpAsState(if (selected) 28.dp else 8.dp, label = "dot")
                Box(
                    Modifier
                        .height(8.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.35f))
                )
            }
        }

        val interaction = remember { MutableInteractionSource() }
        AnimatedContent(
            targetState = isLast,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
            label = "cta"
        ) { last ->
            Row(
                Modifier
                    .shadow(10.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .clickable(interactionSource = interaction, indication = ripple()) {
                        if (last) onFinish() else onNext()
                    }
                    .padding(horizontal = if (last) 26.dp else 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (last) "Get started 🙏" else "Next",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentText
                )
                if (!last) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        painterResource(R.drawable.ic_chevron_right), null,
                        tint = accentText, modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ───────────────────────────── Illustrations ─────────────────────────────

/** Logo with emoji bubbles orbiting around it. */
@Composable
private fun WelcomeIllustration() {
    val angle by rememberInfiniteTransition(label = "orbit").animateFloat(
        0f, 360f, infiniteRepeatable(tween(14_000, easing = LinearEasing)), label = "orbitAngle"
    )
    val emojis = listOf("📖", "🎵", "🪔", "🦚", "🪷", "📿")
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlowDisc(MarigoldLight, 260)
        Canvas(Modifier.size(270.dp)) {
            drawCircle(Color.White.copy(alpha = 0.18f), radius = size.minDimension / 2f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.1f), radius = size.minDimension / 2.9f, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
        }
        AppLogo(size = 140.dp)
        emojis.forEachIndexed { i, e ->
            val a = Math.toRadians((angle + i * 360f / emojis.size).toDouble())
            Box(
                Modifier
                    .offset(x = (135 * cos(a)).dp, y = (135 * sin(a)).dp)
                    .size(48.dp)
                    .shadow(6.dp, CircleShape)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) { Text(e, fontSize = 22.sp) }
        }
    }
}

/** Three floating video cards fanned out like a deck. */
@Composable
private fun StoriesIllustration() {
    val loop = rememberInfiniteTransition(label = "cards")
    val float by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "f")
    data class Card(val emoji: String, val label: String, val colors: List<Color>, val rot: Float, val x: Int, val phase: Float)
    val cards = listOf(
        Card("🦚", "Bhajans", listOf(Color(0xFF0E9F8E), Color(0xFF6FD6C3)), -16f, -104, 0.0f),
        Card("📖", "Stories", listOf(Color(0xFF2A3F9E), Color(0xFF7B8CFF)), 16f, 104, 0.5f),
        Card("⚡", "Shorts", listOf(Color(0xFFF5A623), Color(0xFFFFD58A)), 0f, 0, 0.25f),
    )
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlowDisc(Color(0xFFFFC2D6), 280)
        cards.forEach { c ->
            val bob = sin((float + c.phase) * Math.PI).toFloat() * 10f
            Column(
                Modifier
                    .offset(x = c.x.dp, y = bob.dp)
                    .rotate(c.rot)
                    // Side cards sit slightly behind and smaller for depth.
                    .graphicsLayer { val s = if (c.x == 0) 1f else 0.86f; scaleX = s; scaleY = s }
                    .size(width = 150.dp, height = 200.dp)
                    .shadow(14.dp, RoundedCornerShape(26.dp))
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(c.colors))
                    .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
                    .padding(14.dp),
                // Side cards keep their content toward the outer edge so it isn't hidden by the front card.
                horizontalAlignment = when {
                    c.x < 0 -> Alignment.Start
                    c.x > 0 -> Alignment.End
                    else -> Alignment.CenterHorizontally
                },
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(c.emoji, fontSize = 54.sp, modifier = Modifier.padding(top = 10.dp))
                PlayBadge(size = 40.dp)
                Text(
                    c.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/** A mala that counts by itself, with floating "राधे" words. */
@Composable
private fun JaapIllustration(active: Boolean) {
    var count by remember { mutableIntStateOf(0) }
    val floats = remember { mutableStateListOf<Long>() }
    LaunchedEffect(active) {
        while (active) {
            delay(420)
            count = (count + 1) % 109
            floats += System.nanoTime()
        }
    }
    val lit by animateFloatAsState(count.toFloat(), tween(300), label = "lit")
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlowDisc(Color(0xFFFFE0A3), 280)
        Canvas(Modifier.size(270.dp)) {
            val beadR = size.minDimension * 0.016f
            val r = size.minDimension / 2f - beadR * 2
            for (i in 0 until 108) {
                val a = Math.toRadians(-90.0 + 360.0 * (i + 0.5) / 108)
                drawCircle(
                    color = if (i < lit) Color.White else Color.White.copy(alpha = 0.3f),
                    radius = beadR,
                    center = Offset(center.x + r * cos(a).toFloat(), center.y + r * sin(a).toFloat())
                )
            }
            drawCircle(Marigold, beadR * 2.6f, Offset(center.x, center.y - r))
        }
        Box(
            Modifier
                .size(170.dp)
                .background(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.08f))), CircleShape)
                .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = count,
                    transitionSpec = {
                        (slideInHorizontally { 0 } + fadeIn(tween(150))) togetherWith fadeOut(tween(100))
                    },
                    label = "count"
                ) { v ->
                    Text("$v", fontSize = 54.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Text("of 108", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
            }
        }
        floats.forEach { id ->
            androidx.compose.runtime.key(id) {
                FloatUp("राधे", Color.White) { floats.remove(id) }
            }
        }
    }
}

/** A pulsing heart with smaller hearts floating up, plus a "new videos" chip. */
@Composable
private fun FavouritesIllustration() {
    val beat by rememberInfiniteTransition(label = "beat").animateFloat(
        1f, 1.14f, infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "beatScale"
    )
    val hearts = remember { mutableStateListOf<Long>() }
    LaunchedEffect(Unit) {
        while (true) {
            delay(450)
            hearts += System.nanoTime()
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlowDisc(Color(0xFFFFB6CF), 280)
        Box(
            Modifier
                .size(170.dp)
                .graphicsLayer { scaleX = beat; scaleY = beat }
                .shadow(18.dp, CircleShape)
                .background(Brush.linearGradient(listOf(LotusPink, Color(0xFFFF8FB1))), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_favorite), null, tint = Color.White, modifier = Modifier.size(86.dp))
        }
        hearts.forEach { id ->
            androidx.compose.runtime.key(id) { FloatUp("💗", Color.Unspecified) { hearts.remove(id) } }
        }
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .shadow(8.dp, RoundedCornerShape(50))
                .background(Color.White, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔔", fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text("New videos added ✨", style = MaterialTheme.typography.labelLarge, color = Color(0xFF6D3FD1))
        }
        Row(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 30.dp, end = 4.dp)
                .rotate(8f)
                .shadow(8.dp, RoundedCornerShape(50))
                .background(Color.White, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.ic_favorite), null, tint = LotusPink, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Saved", style = MaterialTheme.typography.labelLarge, color = LotusPink)
        }
    }
}

// ───────────────────────────── Shared bits ─────────────────────────────

@Composable
private fun GlowDisc(color: Color, sizeDp: Int) {
    val pulse by rememberInfiniteTransition(label = "glow").animateFloat(
        0.9f, 1.08f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glowScale"
    )
    Box(
        Modifier
            .size(sizeDp.dp)
            .graphicsLayer { scaleX = pulse; scaleY = pulse }
            .background(Brush.radialGradient(listOf(color.copy(alpha = 0.55f), Color.Transparent)), CircleShape)
    )
}

@Composable
private fun FloatUp(text: String, color: Color, onDone: () -> Unit) {
    val p = remember { Animatable(0f) }
    val drift = remember { Random.nextInt(-90, 90) }
    LaunchedEffect(Unit) {
        p.animateTo(1f, tween(1500, easing = LinearEasing))
        onDone()
    }
    Text(
        text,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .offset(x = (drift * p.value).dp, y = (-40 - 120 * p.value).dp)
            .graphicsLayer {
                alpha = 1f - p.value
                val s = 0.7f + 0.6f * p.value
                scaleX = s; scaleY = s
            }
    )
}

/** Slowly twinkling dots across the background. */
@Composable
private fun BackgroundSparkles() {
    val t by rememberInfiniteTransition(label = "sparkle").animateFloat(
        0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "sparkleT"
    )
    val dots = remember { List(34) { Triple(Offset(Random.nextFloat(), Random.nextFloat()), Random.nextFloat(), 1f + Random.nextFloat() * 2f) } }
    Canvas(Modifier.fillMaxSize()) {
        dots.forEach { (pos, phase, r) ->
            val a = 0.15f + 0.6f * abs(sin(((t * 2f) + phase) * Math.PI)).toFloat()
            drawCircle(Color.White.copy(alpha = a), r.dp.toPx(), Offset(pos.x * size.width, pos.y * size.height))
        }
    }
}
