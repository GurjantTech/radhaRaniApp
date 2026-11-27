package com.radharani.app.ui.screens.favorites

import com.radharani.app.ads.BannerAd

import com.radharani.app.ads.InlineNativeAd
import com.radharani.app.ads.NativeAdStyle
import com.radharani.app.ads.NativeAds
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.radharani.app.R
import com.radharani.app.ui.screens.components.FeedSkeleton
import com.radharani.app.ui.screens.components.PlayerOverlay
import com.radharani.app.ui.screens.components.VideoCard
import com.radharani.app.ui.screens.components.rememberRevealTracker
import com.radharani.app.ui.screens.components.revealOnce
import com.radharani.app.ui.theme.LotusPink
import com.radharani.app.ui.theme.Marigold

private val FavGradient = listOf(Color(0xFF8E1F5B), LotusPink, Color(0xFF6D3FD1))
private val FavStatusBar = Color(0xFF8E1F5B)

private enum class FavFilter(val label: String) { All("All"), Stories("Stories"), Shorts("Shorts") }

@Composable
fun FavoritesScreen(navController: NavHostController, viewModel: FavoritesViewModel) {
    LaunchedEffect(Unit) { viewModel.loadVideos() }

    val favorites by viewModel.favoriteVideos.collectAsState()
    var filter by rememberSaveable { mutableStateOf(FavFilter.All) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val tracker = rememberRevealTracker()

    val all = favorites.orEmpty()
    val shown = when (filter) {
        FavFilter.All -> all
        FavFilter.Stories -> all.filter { !it.isShort }
        FavFilter.Shorts -> all.filter { it.isShort }
    }

    val scrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 120 }
    }
    val statusBarAlpha by animateFloatAsState(if (scrolled) 1f else 0f, tween(250), label = "sb")

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
    Box(Modifier.fillMaxWidth().weight(1f)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "header") {
                FavoritesHeader(count = all.size, onBack = { navController.popBackStack() })
            }

            when {
                favorites == null -> item(key = "loading") { FeedSkeleton(Modifier.padding(top = 24.dp)) }

                all.isEmpty() -> item(key = "empty") {
                    EmptyFavorites(onExplore = { navController.popBackStack() })
                }

                else -> {
                    item(key = "filters") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
                        ) {
                            items(FavFilter.entries, key = { it.name }) { f ->
                                val count = when (f) {
                                    FavFilter.All -> all.size
                                    FavFilter.Stories -> all.count { !it.isShort }
                                    FavFilter.Shorts -> all.count { it.isShort }
                                }
                                FilterChip(
                                    selected = f == filter,
                                    onClick = { filter = f },
                                    label = {
                                        Text(
                                            "${f.label}  $count",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        selectedContainerColor = LotusPink,
                                        selectedLabelColor = Color.White,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = f == filter,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                                        selectedBorderColor = Color.Transparent,
                                    ),
                                )
                            }
                        }
                    }

                    if (shown.isEmpty()) {
                        item(key = "empty-filter") {
                            Text(
                                "No ${filter.label.lowercase()} in your favourites yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp)
                            )
                        }
                    }

                    itemsIndexed(shown, key = { _, v -> v.id }) { index, video ->
                        VideoCard(
                            video = video,
                            onClick = { selectedId = video.id },
                            modifier = Modifier
                                .animateItem()
                                .padding(horizontal = 20.dp, vertical = 9.dp)
                                .revealOnce("${filter.name}-${video.id}", tracker, index % 3)
                        )
                        // Story-style native ad after every 5 favourites (not after the last one).
                        val slot = index / FAVORITES_AD_EVERY
                        val adKey = NativeAds.FAVORITES_LIST + slot
                        if ((index + 1) % FAVORITES_AD_EVERY == 0 && index != shown.lastIndex &&
                            !NativeAds.isUnavailable(adKey)
                        ) {
                            InlineNativeAd(
                                adKey, NativeAdStyle.Video,
                                Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .graphicsLayer { alpha = statusBarAlpha }
                .background(FavStatusBar)
        )

        PlayerOverlay(shown, selectedId, onSelectedChange = { selectedId = it })
    }
    // Bottom banner, hidden while the video player is open (no ads next to the YouTube player).
    if (selectedId == null) {
        BannerAd(placement = "favorites", modifier = Modifier.navigationBarsPadding())
    }
    }
}

@Composable
private fun FavoritesHeader(count: Int, onBack: () -> Unit) {
    val beat by rememberInfiniteTransition(label = "beat").animateFloat(
        1f, 1.12f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "beatScale"
    )
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(Brush.linearGradient(FavGradient))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.08f), size.width * 0.4f, Offset(size.width * 0.95f, 0f))
            drawCircle(Marigold.copy(alpha = 0.16f), size.width * 0.14f, Offset(size.width * 0.1f, size.height))
        }
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 28.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), "Back", tint = Color.White)
            }
            Row(
                Modifier.padding(start = 12.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(60.dp)
                        .background(Color.White.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.ic_favorite), null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(30.dp)
                            .graphicsLayer { scaleX = beat; scaleY = beat }
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("My Favourites", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text(
                        when (count) {
                            0 -> "Save the videos you love"
                            1 -> "1 saved video"
                            else -> "$count saved videos"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFavorites(onExplore: () -> Unit) {
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        -6f, 6f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "floatY"
    )
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(110.dp)
                .graphicsLayer { translationY = float * density }
                .background(LotusPink.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_favorite_border), null,
                tint = LotusPink, modifier = Modifier.size(52.dp)
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            "No favourites yet",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Tap the ♡ on any story or short to save it here, so you can find it again anytime.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onExplore, shape = RoundedCornerShape(50)) {
            Text("Explore videos")
        }
    }
}

/** A native ad card after every N favourites. */
private const val FAVORITES_AD_EVERY = 5
