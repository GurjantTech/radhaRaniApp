package com.radharani.app.ui.screens.jaap

import com.radharani.app.analytics.Analytics

import com.radharani.app.ads.NativeAdCard
import com.radharani.app.ads.NativeAdStyle
import com.radharani.app.ads.NativeAds
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.radharani.app.R
import com.radharani.app.ui.screens.components.LightNavigationBarIcons
import com.radharani.app.ui.navigation.Screens
import androidx.compose.foundation.layout.width
import com.radharani.app.data.local.JaapStore
import com.radharani.app.ui.screens.model.formatCount
import com.radharani.app.ui.theme.Marigold
import com.radharani.app.ui.theme.MarigoldLight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun JaapScreen(navController: NavHostController) {
    val viewModel: JaapViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val view = LocalView.current
    val mantra = state.mantra

    var showResetDialog by remember { mutableStateOf(false) }
    var celebration by remember { mutableIntStateOf(0) }       // bump → petal burst
    var completedBanner by remember { mutableStateOf<Int?>(null) }

    LightNavigationBarIcons()

    // Keep the screen awake while chanting.
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(Unit) {
        viewModel.malaCompleted.collect { malas ->
            Analytics.event(Analytics.Event.MALA_COMPLETE, "mantra_id" to state.mantra.id, "malas" to malas)
            celebration++
            completedBanner = malas
            delay(2600)
            completedBanner = null
        }
    }

    // Background colours glide between mantras.
    val top by animateColorAsState(mantra.gradient[0], tween(700), label = "bgTop")
    val mid by animateColorAsState(mantra.gradient[1], tween(700), label = "bgMid")
    val bottom by animateColorAsState(mantra.gradient[2], tween(700), label = "bgBottom")
    val accent by animateColorAsState(mantra.accent, tween(700), label = "accent")

    BackHandler { navController.popBackStack() }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(top, mid, bottom)))
    ) {
        AmbientGlow(accent)

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar(
                vibrationOn = state.vibrationEnabled,
                onBack = { navController.popBackStack() },
                onToggleVibration = {
                    val enabled = !state.vibrationEnabled
                    viewModel.toggleVibration()
                    Analytics.event(Analytics.Event.JAAP_VIBRATION, "enabled" to enabled)
                },
                onReset = { showResetDialog = true },
                onInfo = { navController.navigate(Screens.mantraInfo(mantra.id)) },
            )

            MantraSelector(selected = mantra, onSelect = {
                viewModel.selectMantra(it)
                Analytics.event(Analytics.Event.MANTRA_SELECT, "mantra_id" to it.id)
            })

            Spacer(Modifier.height(18.dp))

            ChantDial(
                count = state.progress.current,
                accent = accent,
                floatWord = mantra.floatWord,
                celebration = celebration,
                onChant = {
                    val completed = viewModel.chant()
                    if (state.vibrationEnabled) {
                        view.performHapticFeedback(
                            if (completed) HapticFeedbackConstants.LONG_PRESS
                            else HapticFeedbackConstants.KEYBOARD_TAP,
                            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
                        )
                    }
                }
            )

            Spacer(Modifier.height(20.dp))

            MantraCard(mantra, onClick = { navController.navigate(Screens.mantraInfo(mantra.id)) })

            Spacer(Modifier.height(16.dp))

            StatsRow(
                today = state.progress.today.toLong(),
                malas = state.progress.malasCompleted.toLong(),
                lifetime = state.progress.lifetime,
            )
            // Ad sits at the very bottom, well away from the tap-to-chant dial.
            Spacer(Modifier.height(32.dp))
            NativeAdCard(
                placement = NativeAds.JAAP,
                style = NativeAdStyle.Small,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(24.dp))
        }

        // "Mala complete" banner
        AnimatedVisibility(
            visible = completedBanner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp)
        ) {
            Row(
                Modifier
                    .background(Color.White, RoundedCornerShape(50))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎉", fontSize = 20.sp)
                Spacer(Modifier.size(8.dp))
                Text(
                    "Mala ${completedBanner ?: ""} complete! Jai Shri Krishna",
                    style = MaterialTheme.typography.titleSmall,
                    color = mantra.gradient[0]
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Restart this mala?") },
            text = { Text("The current count goes back to 0. Your completed malas and totals are kept.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetRound(); showResetDialog = false
                    Analytics.event(Analytics.Event.JAAP_RESET, "mantra_id" to mantra.id)
                }) { Text("Restart") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ───────────────────────────── Pieces ─────────────────────────────

@Composable
private fun TopBar(
    vibrationOn: Boolean,
    onBack: () -> Unit,
    onToggleVibration: () -> Unit,
    onReset: () -> Unit,
    onInfo: () -> Unit,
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
        Column(Modifier.weight(1f)) {
            Text("Mantra Jaap", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text("Tap the mala to count", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
        }
        IconButton(onClick = onInfo) {
            Icon(painterResource(R.drawable.ic_info), "About this mantra", tint = Color.White)
        }
        IconButton(onClick = onToggleVibration) {
            Icon(
                painterResource(R.drawable.ic_vibration),
                contentDescription = if (vibrationOn) "Turn vibration off" else "Turn vibration on",
                tint = Color.White.copy(alpha = if (vibrationOn) 1f else 0.4f)
            )
        }
        IconButton(onClick = onReset) {
            Icon(painterResource(R.drawable.ic_refresh), "Restart mala", tint = Color.White)
        }
    }
}

@Composable
private fun MantraSelector(selected: Mantra, onSelect: (Mantra) -> Unit) {
    val listState = rememberLazyListState()
    LaunchedEffect(selected.id) {
        listState.animateScrollToItem(Mantras.indexOf(selected).coerceAtLeast(0))
    }
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        itemsIndexed(Mantras, key = { _, m -> m.id }) { _, m ->
            val isSelected = m.id == selected.id
            val bg by animateColorAsState(
                if (isSelected) Color.White else Color.White.copy(alpha = 0.14f), label = "chipBg"
            )
            val fg by animateColorAsState(
                if (isSelected) m.gradient[0] else Color.White, label = "chipFg"
            )
            Text(
                m.name,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .border(1.dp, Color.White.copy(alpha = if (isSelected) 0f else 0.25f), RoundedCornerShape(50))
                    .clickable { onSelect(m) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

/** The 108-bead mala with a big tappable centre that shows the count. */
@Composable
private fun ChantDial(
    count: Int,
    accent: Color,
    floatWord: String,
    celebration: Int,
    onChant: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val press = remember { Animatable(1f) }
    val floats = remember { mutableStateListOf<Long>() }
    val animatedCount by animateFloatAsState(count.toFloat(), tween(220), label = "beads")

    // Soft breathing glow around the centre.
    val breathe by rememberInfiniteTransition(label = "breathe").animateFloat(
        0.85f, 1f, infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breatheScale"
    )

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        val dialSize: Dp = min(maxWidth.value, 330f).dp
        Box(
            Modifier
                .size(dialSize)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    onChant()
                    floats += System.nanoTime()
                    scope.launch {
                        press.snapTo(0.92f)
                        press.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Beads
            Canvas(Modifier.fillMaxSize()) {
                val beadR = size.minDimension * 0.0125f
                val ringR = size.minDimension / 2f - beadR * 3.2f
                val c = center
                // Progress arc behind the beads
                drawArc(
                    color = accent.copy(alpha = 0.35f),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedCount / JaapStore.MALA_SIZE,
                    useCenter = false,
                    topLeft = Offset(c.x - ringR, c.y - ringR),
                    size = Size(ringR * 2, ringR * 2),
                    style = Stroke(width = beadR * 3.6f, cap = StrokeCap.Round)
                )
                for (i in 0 until JaapStore.MALA_SIZE) {
                    val angle = Math.toRadians((-90.0 + 360.0 * (i + 0.5) / JaapStore.MALA_SIZE))
                    val pos = Offset(c.x + ringR * cos(angle).toFloat(), c.y + ringR * sin(angle).toFloat())
                    val lit = i < animatedCount
                    val isNext = i == count
                    drawCircle(
                        color = when {
                            lit -> Color.White
                            isNext -> accent
                            else -> Color.White.copy(alpha = 0.28f)
                        },
                        radius = if (isNext) beadR * 1.6f else beadR,
                        center = pos
                    )
                }
                // Sumeru (guru) bead at the top
                drawCircle(Marigold, beadR * 2.4f, Offset(c.x, c.y - ringR))
                drawCircle(MarigoldLight, beadR * 1.1f, Offset(c.x, c.y - ringR))
            }

            // Breathing halo
            Box(
                Modifier
                    .size(dialSize * 0.70f)
                    .graphicsLayer { scaleX = breathe; scaleY = breathe; alpha = 0.55f }
                    .background(
                        Brush.radialGradient(listOf(accent.copy(alpha = 0.55f), Color.Transparent)),
                        CircleShape
                    )
            )

            // Centre button
            Box(
                Modifier
                    .size(dialSize * 0.58f)
                    .graphicsLayer { scaleX = press.value; scaleY = press.value }
                    .background(
                        Brush.radialGradient(listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.08f))),
                        CircleShape
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedContent(
                        targetState = count,
                        transitionSpec = {
                            (slideInVertically { it / 2 } + fadeIn(tween(160))) togetherWith
                                (slideOutVertically { -it / 2 } + fadeOut(tween(120)))
                        },
                        label = "count"
                    ) { value ->
                        Text(
                            "$value",
                            fontSize = 64.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        "of ${JaapStore.MALA_SIZE}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "TAP TO CHANT",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }

            // Floating words on each tap
            floats.forEach { id ->
                key(id) {
                    FloatingWord(floatWord, accent) { floats.remove(id) }
                }
            }

            PetalBurst(celebration, accent)
        }
    }
}

@Composable
private fun FloatingWord(word: String, accent: Color, onDone: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val drift = remember { Random.nextInt(-60, 60) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1100, easing = LinearEasing))
        onDone()
    }
    Text(
        word,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier
            .offset(x = (drift * progress.value).dp, y = (-40 - 130 * progress.value).dp)
            .graphicsLayer {
                alpha = 1f - progress.value
                val s = 0.8f + 0.5f * progress.value
                scaleX = s; scaleY = s
            }
            .background(accent.copy(alpha = 0.25f * (1f - progress.value)), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 2.dp)
    )
}

/** Burst of petals when a mala completes. [trigger] changes → plays once. */
@Composable
private fun PetalBurst(trigger: Int, accent: Color) {
    if (trigger == 0) return
    val progress = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) { progress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing)) }
    val colors = listOf(Color.White, Marigold, accent, Color(0xFFFF7BA5))
    Canvas(Modifier.fillMaxSize()) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val maxR = size.minDimension * 0.75f
        for (i in 0 until 28) {
            val angle = Math.toRadians(i * (360.0 / 28) + i * 7)
            val r = maxR * p * (0.6f + (i % 4) * 0.12f)
            val pos = Offset(center.x + r * cos(angle).toFloat(), center.y + r * sin(angle).toFloat())
            rotate(degrees = (i * 40f) + p * 360f, pivot = pos) {
                drawOval(
                    color = colors[i % colors.size].copy(alpha = 1f - p),
                    topLeft = Offset(pos.x - 7.dp.toPx(), pos.y - 3.5.dp.toPx()),
                    size = Size(14.dp.toPx(), 7.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun MantraCard(mantra: Mantra, onClick: () -> Unit) {
    AnimatedContent(
        targetState = mantra,
        transitionSpec = {
            (fadeIn(tween(350)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut(tween(200)) + scaleOut(targetScale = 0.96f)
        },
        label = "mantraCard",
        modifier = Modifier.padding(horizontal = 20.dp)
    ) { m ->
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.13f), RoundedCornerShape(26.dp))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                m.devanagari,
                style = MaterialTheme.typography.titleLarge.copy(lineHeight = 32.sp),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                m.transliteration,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                m.meaning,
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_info), null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Learn the meaning", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Icon(painterResource(R.drawable.ic_chevron_right), null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun StatsRow(today: Long, malas: Long, lifetime: Long) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        JaapStat("Today", today, R.drawable.ic_schedule, Modifier.weight(1f))
        JaapStat("Malas", malas, R.drawable.ic_spa, Modifier.weight(1f))
        JaapStat("Total", lifetime, R.drawable.ic_star, Modifier.weight(1f))
    }
}

@Composable
private fun JaapStat(label: String, value: Long, icon: Int, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Color.White.copy(alpha = 0.13f), RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(painterResource(icon), null, tint = MarigoldLight, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(4.dp))
        Text(formatCount(value), style = MaterialTheme.typography.titleLarge, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
    }
}

/** Slowly drifting soft lights in the background. */
@Composable
private fun AmbientGlow(accent: Color) {
    val t by rememberInfiniteTransition(label = "ambient").animateFloat(
        0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse), label = "ambientT"
    )
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(
            Brush.radialGradient(
                listOf(accent.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(size.width * (0.2f + 0.6f * t), size.height * 0.3f),
                radius = size.width * 0.7f
            ),
            radius = size.width * 0.7f,
            center = Offset(size.width * (0.2f + 0.6f * t), size.height * 0.3f)
        )
        drawCircle(
            Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * (0.9f - 0.5f * t), size.height * 0.85f),
                radius = size.width * 0.6f
            ),
            radius = size.width * 0.6f,
            center = Offset(size.width * (0.9f - 0.5f * t), size.height * 0.85f)
        )
    }
}
