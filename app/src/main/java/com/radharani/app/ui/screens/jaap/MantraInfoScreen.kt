package com.radharani.app.ui.screens.jaap

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.radharani.app.ads.AdsManager
import com.radharani.app.ads.InterstitialAdManager
import com.radharani.app.ads.NativeAdCard
import com.radharani.app.ads.NativeAdStyle
import com.radharani.app.ads.NativeAds
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.radharani.app.R
import com.radharani.app.ui.screens.components.RevealTracker
import com.radharani.app.ui.screens.components.pressScale
import com.radharani.app.ui.screens.components.rememberRevealTracker
import com.radharani.app.ui.screens.components.revealOnce
import com.radharani.app.ui.theme.Marigold
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MantraInfoScreen(navController: NavHostController, mantraId: String) {
    val mantra = Mantras.firstOrNull { it.id == mantraId } ?: Mantras.first()
    val info = MantraInfos[mantra.id] ?: return
    val tracker = rememberRevealTracker()
    val context = LocalContext.current

    // Preload so the interstitial is ready by the time the user leaves this page.
    val canRequestAds = AdsManager.canRequestAds
    LaunchedEffect(canRequestAds) { InterstitialAdManager.load(context) }

    // Every way out (← arrow, system Back, "Start chanting"): go back first, then show
    // the interstitial over the Jaap screen (only if one is ready and the caps allow it).
    var left by remember { mutableStateOf(false) }
    val leave: () -> Unit = {
        if (!left) {
            left = true
            navController.popBackStack()
            (context as? Activity)?.let { InterstitialAdManager.showIfAllowed(it) }
        }
    }
    BackHandler(onBack = leave)
    val dark = mantra.gradient[0]
    val mid = mantra.gradient[1]
    val scrollState = rememberScrollState()
    // Solid strip behind the status bar once the coloured hero scrolls away.
    val statusBarAlpha by animateFloatAsState(
        if (scrollState.value > 600) 1f else 0f, tween(250), label = "sb"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.verticalScroll(scrollState)) {
            InfoHero(mantra, info.source, tracker, onBack = leave)

            // Content sheet slides up over the hero.
            Column(
                Modifier
                    .offset(y = (-28).dp)
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp, vertical = 26.dp)
            ) {
                SectionTitle("🔤", "Word by word", mid, Modifier.revealOnce("t-words", tracker, 0))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    info.words.forEachIndexed { i, w ->
                        WordRow(w, dark, mid, Modifier.revealOnce("w-$i", tracker, i))
                    }
                }

                Spacer(Modifier.height(30.dp))
                SectionTitle("💫", "What it means", mid, Modifier.revealOnce("t-mean", tracker, 0))
                MeaningCard(info.fullMeaning, mantra, Modifier.revealOnce("mean", tracker, 1))

                Spacer(Modifier.height(30.dp))
                SectionTitle("🌸", "Why we chant it", mid, Modifier.revealOnce("t-ben", tracker, 0))
                info.benefits.chunked(2).forEachIndexed { row, pair ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEachIndexed { col, b ->
                            BenefitTile(
                                b, mantra,
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .revealOnce("b-$row-$col", tracker, row * 2 + col)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(18.dp))
                SectionTitle("📿", "How to chant", mid, Modifier.revealOnce("t-how", tracker, 0))
                info.howToChant.forEachIndexed { i, step ->
                    StepRow(i + 1, step, mantra, isLast = i == info.howToChant.lastIndex, Modifier.revealOnce("s-$i", tracker, i))
                }

                Spacer(Modifier.height(30.dp))
                NativeAdCard(placement = NativeAds.MANTRA_INFO)
                Spacer(Modifier.height(30.dp))
                StoryCard(info.storyTitle, info.story, mantra, Modifier.revealOnce("story", tracker, 0))

                Spacer(Modifier.height(28.dp))
                StartButton(mantra, onClick = leave, Modifier.revealOnce("cta", tracker, 0))
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .graphicsLayer { alpha = statusBarAlpha }
                .background(dark)
        )
    }
}

// ───────────────────────────── Hero ─────────────────────────────

@Composable
private fun InfoHero(mantra: Mantra, source: String, tracker: RevealTracker, onBack: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "hero")
    val rotation by transition.animateFloat(
        0f, 360f, infiniteRepeatable(tween(24_000, easing = LinearEasing)), label = "ring"
    )
    val glow by transition.animateFloat(
        0.85f, 1.1f, infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow"
    )
    val float by transition.animateFloat(
        -5f, 5f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float"
    )

    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(mantra.gradient))
    ) {
        // Soft light spots
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                Brush.radialGradient(
                    listOf(mantra.accent.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.15f), radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f, center = Offset(size.width * 0.85f, size.height * 0.15f)
            )
            drawCircle(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.8f), radius = size.width * 0.5f
                ),
                radius = size.width * 0.5f, center = Offset(size.width * 0.1f, size.height * 0.8f)
            )
        }

        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(bottom = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_arrow_back), "Back", tint = Color.White)
                }
                Text("About this mantra", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }

            // Rotating mala around a glowing seed-syllable
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .size(190.dp)
                    .graphicsLayer { translationY = float * density }
                    .revealOnce("hero-mala", tracker, 0),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(150.dp)
                        .graphicsLayer { scaleX = glow; scaleY = glow }
                        .background(
                            Brush.radialGradient(listOf(mantra.accent.copy(alpha = 0.7f), Color.Transparent)),
                            CircleShape
                        )
                )
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = rotation }
                ) {
                    val r = size.minDimension / 2f - 6.dp.toPx()
                    val count = 54
                    for (i in 0 until count) {
                        val a = Math.toRadians(i * 360.0 / count)
                        drawCircle(
                            color = if (i == 0) Marigold else Color.White.copy(alpha = 0.55f),
                            radius = if (i == 0) 6.dp.toPx() else 3.2.dp.toPx(),
                            center = Offset(center.x + r * cos(a).toFloat(), center.y + r * sin(a).toFloat())
                        )
                    }
                }
                Box(
                    Modifier
                        .size(118.dp)
                        .background(Color.White.copy(alpha = 0.16f), CircleShape)
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        mantra.floatWord,
                        fontSize = if (mantra.floatWord.length > 2) 40.sp else 56.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                mantra.name,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.revealOnce("hero-name", tracker, 1)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                source,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .revealOnce("hero-src", tracker, 2)
            )
            Spacer(Modifier.height(20.dp))
            Column(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
                    .padding(18.dp)
                    .revealOnce("hero-text", tracker, 3),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    mantra.devanagari,
                    style = MaterialTheme.typography.titleLarge.copy(lineHeight = 34.sp),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    mantra.transliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ───────────────────────────── Sections ─────────────────────────────

@Composable
private fun SectionTitle(emoji: String, title: String, color: Color, modifier: Modifier = Modifier) {
    Row(modifier.padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(36.dp)
                .background(color.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 18.sp) }
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun WordRow(word: MantraWord, dark: Color, mid: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(104.dp)
                    .background(
                        Brush.linearGradient(listOf(mid.copy(alpha = 0.16f), mid.copy(alpha = 0.06f))),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(vertical = 12.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    word.devanagari,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isDarkBackground()) mid else dark,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(word.roman, style = MaterialTheme.typography.labelLarge, color = mid)
                Spacer(Modifier.height(2.dp))
                Text(word.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun isDarkBackground(): Boolean =
    MaterialTheme.colorScheme.background.let { (it.red + it.green + it.blue) / 3f < 0.5f }

@Composable
private fun MeaningCard(text: String, mantra: Mantra, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(
                Brush.linearGradient(
                    listOf(mantra.gradient[1].copy(alpha = 0.14f), mantra.gradient[2].copy(alpha = 0.10f))
                )
            )
            .border(1.dp, mantra.gradient[1].copy(alpha = 0.2f), MaterialTheme.shapes.large)
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp)
    ) {
        Text(
            "“",
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold,
            color = mantra.gradient[1].copy(alpha = 0.35f),
            modifier = Modifier.offset(x = (-4).dp, y = (-6).dp)
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 40.dp)
        )
    }
}

@Composable
private fun BenefitTile(benefit: MantraBenefit, mantra: Mantra, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(
                        Brush.linearGradient(listOf(mantra.gradient[1].copy(alpha = 0.2f), mantra.accent.copy(alpha = 0.5f))),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) { Text(benefit.emoji, fontSize = 22.sp) }
            Spacer(Modifier.height(10.dp))
            Text(benefit.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            Text(benefit.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StepRow(number: Int, text: String, mantra: Mantra, isLast: Boolean, modifier: Modifier = Modifier) {
    Row(modifier.height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(34.dp)
                    .background(Brush.linearGradient(mantra.gradient.take(2)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("$number", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
            if (!isLast) {
                Box(
                    Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(mantra.gradient[1].copy(alpha = 0.25f))
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 6.dp, bottom = if (isLast) 0.dp else 18.dp)
        )
    }
}

@Composable
private fun StoryCard(title: String, story: String, mantra: Mantra, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .shadow(10.dp, MaterialTheme.shapes.large)
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(mantra.gradient))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.08f), size.width * 0.35f, Offset(size.width, 0f))
            drawCircle(Color.White.copy(alpha = 0.06f), size.width * 0.2f, Offset(0f, size.height))
        }
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📖", fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                Text("The story", style = MaterialTheme.typography.labelLarge, color = mantra.accent)
            }
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(10.dp))
            Text(
                story,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun StartButton(mantra: Mantra, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.96f)
            .shadow(8.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(mantra.gradient.take(2)))
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("📿", fontSize = 20.sp)
        Spacer(Modifier.width(10.dp))
        Text("Start chanting", style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
    }
}
