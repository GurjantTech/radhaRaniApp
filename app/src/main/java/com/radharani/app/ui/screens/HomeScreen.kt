package com.radharani.app.ui.screens

import com.radharani.app.ads.BannerAd

import com.radharani.app.analytics.Analytics

import androidx.activity.compose.BackHandler
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.text.style.TextOverflow
import com.radharani.app.ui.screens.components.LocalFavorites
import com.radharani.app.ui.screens.components.PlayerOverlay
import androidx.compose.material3.ripple
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.radharani.app.ui.screens.components.pressScale
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import com.radharani.app.ui.navigation.Screens
import com.radharani.app.ui.screens.components.RevealTracker
import com.radharani.app.ui.screens.components.rememberCountUp
import com.radharani.app.ui.screens.components.rememberRevealTracker
import com.radharani.app.ui.screens.components.revealOnce
import com.radharani.app.ui.screens.model.formatCount
import com.radharani.app.ui.theme.LotusPink
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.radharani.app.R
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import com.radharani.app.ads.ExitDialog
import com.radharani.app.ads.InlineNativeAd
import com.radharani.app.ads.NativeAdCard
import com.radharani.app.ads.NativeAdStyle
import com.radharani.app.ads.NativeAds
import com.radharani.app.ui.screens.components.AppLogo
import com.radharani.app.data.local.JaapStore
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedContent
import com.radharani.app.util.AppLinks
import com.radharani.app.domian.repository.VideoSource
import com.radharani.app.ui.screens.components.FeaturedVideoCard
import com.radharani.app.ui.screens.components.FeedSkeleton
import com.radharani.app.ui.screens.components.MessageState
import com.radharani.app.ui.screens.components.ShortCard
import com.radharani.app.ui.screens.components.VideoCard
import com.radharani.app.ui.screens.model.VideoUi
import com.radharani.app.ui.screens.viewModel.HomeScreenUiState
import com.radharani.app.ui.screens.viewModel.HomeScreenVM
import com.radharani.app.ui.theme.HeaderGradient
import com.radharani.app.ui.theme.KrishnaBlueDeep
import com.radharani.app.ui.theme.Marigold
import com.radharani.app.ui.theme.MarigoldLight

private enum class Category(val label: String) { All("All"), Stories("Stories"), Shorts("Shorts") }

private enum class ShortsSort(val label: String, @DrawableRes val icon: Int) {
    Latest("Latest", R.drawable.ic_schedule),
    Popular("Popular", R.drawable.ic_trending),
}

private val ScreenPadding = 20.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val viewModel: HomeScreenVM = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val todayJaap by viewModel.todayJaap.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }


    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.All) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var shortsSort by rememberSaveable { mutableStateOf(ShortsSort.Latest) }
    val tracker = rememberRevealTracker()

    val videos = (uiState as? HomeScreenUiState.Success)?.videoList.orEmpty()
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    // Fade in a solid status-bar backdrop once the header scrolls away.
    val scrolledPastHeader by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 120 }
    }
    val statusBarAlpha by animateFloatAsState(if (scrolledPastHeader) 1f else 0f, tween(250), label = "sb")

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
    Box(Modifier.fillMaxWidth().weight(1f)) {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item(key = "header") {
                    val success = uiState as? HomeScreenUiState.Success
                    HomeHeader(
                        query = query,
                        onQueryChange = { query = it },
                        onSearch = {
                            focusManager.clearFocus()
                            if (query.isNotBlank()) Analytics.event(Analytics.Event.SEARCH, "search_term" to query.trim())
                        },
                        onSettings = { navController.navigate(Screens.Settings.routes) },
                        onJaap = { navController.navigate(Screens.Jaap.routes) },
                        onFavorites = { navController.navigate(Screens.Favorites.routes) },
                        favoritesCount = LocalFavorites.current?.ids?.size ?: 0,
                        stats = success?.let { channelStatsFor(it) },
                        tracker = tracker,
                    )
                }

                when (val state = uiState) {
                    is HomeScreenUiState.Loading -> item(key = "loading") {
                        FeedSkeleton(Modifier.padding(top = 24.dp))
                    }

                    is HomeScreenUiState.Error -> item(key = "error") {
                        MessageState(
                            icon = R.drawable.ic_video_library,
                            title = "Oops! Something went wrong",
                            message = state.message,
                            actionLabel = "Try again",
                            onAction = viewModel::fetchVideo
                        )
                    }

                    is HomeScreenUiState.Success -> {
                        item(key = "jaap-banner") {
                            JaapBanner(
                                todayCount = todayJaap,
                                onOpen = { navController.navigate(Screens.Jaap.routes) },
                                modifier = Modifier.revealOnce("jaap-banner", tracker, 4)
                            )
                        }
                        item(key = "chips") {
                            CategoryChips(
                                selected = category,
                                counts = mapOf(
                                    Category.All to videos.size,
                                    Category.Stories to videos.count { !it.isShort },
                                    Category.Shorts to videos.count { it.isShort },
                                ),
                                onSelect = {
                                    category = it
                                    Analytics.event(Analytics.Event.CATEGORY_SELECT, "category" to it.name)
                                }
                            )
                        }
                        feedContent(
                            videos = videos,
                            query = query.trim(),
                            category = category,
                            shortsSort = shortsSort,
                            onShortsSort = {
                                shortsSort = it
                                Analytics.event(Analytics.Event.SHORTS_SORT, "sort" to it.name)
                            },
                            tracker = tracker,
                            onPlay = { focusManager.clearFocus(); selectedId = it.id },
                            onSeeAllShorts = {
                                category = Category.Shorts
                                Analytics.event(Analytics.Event.CATEGORY_SELECT, "category" to Category.Shorts.name, "source" to "see_all")
                            },
                            onClearSearch = { query = ""; category = Category.All },
                        )
                        item(key = "footer") { Footer(state.lastUpdatedMillis, state.source) }
                    }
                }
                item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        )

        // Status bar backdrop
        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .graphicsLayer { alpha = statusBarAlpha }
                .background(KrishnaBlueDeep)
        )

        // Player overlay
        var showExit by remember { mutableStateOf(false) }
        val activity = LocalContext.current as? Activity
        BackHandler(enabled = selectedId == null) {
            showExit = true
            Analytics.screen(Analytics.Screen.EXIT_DIALOG)
        }
        if (showExit) {
            ExitDialog(
                onStay = {
                    showExit = false
                    Analytics.event(Analytics.Event.APP_EXIT_CANCEL)
                },
                onExit = {
                    Analytics.event(Analytics.Event.APP_EXIT)
                    activity?.finish()
                }
            )
        }

        PlayerOverlay(videos, selectedId, onSelectedChange = { selectedId = it })
    }
    // Bottom banner, hidden while the video player is open (no ads next to the YouTube player).
    if (selectedId == null) {
        BannerAd(placement = "home", modifier = Modifier.navigationBarsPadding())
    }
    }
}

// ───────────────────────────── Feed ─────────────────────────────

private fun LazyListScope.feedContent(
    videos: List<VideoUi>,
    query: String,
    category: Category,
    shortsSort: ShortsSort,
    onShortsSort: (ShortsSort) -> Unit,
    tracker: RevealTracker,
    onPlay: (VideoUi) -> Unit,
    onSeeAllShorts: () -> Unit,
    onClearSearch: () -> Unit,
) {
    val byCategory = when (category) {
        Category.All -> videos
        Category.Stories -> videos.filter { !it.isShort }
        Category.Shorts -> videos.filter { it.isShort }
    }
    val results = if (query.isBlank()) byCategory else byCategory.filter { v ->
        v.title.contains(query, ignoreCase = true) ||
            v.description.contains(query, ignoreCase = true) ||
            v.tags.any { it.contains(query.removePrefix("#"), ignoreCase = true) }
    }
    // Reveal keys are scoped per tab so switching tabs replays the entrance animation.
    val scope = category.name

    if (results.isEmpty()) {
        item(key = "empty") {
            MessageState(
                icon = R.drawable.ic_search,
                title = "No videos found",
                message = if (query.isNotBlank()) "We couldn't find anything for \"$query\". Try another word like Krishna, Vrindavan or Bhajan."
                else "Nothing here yet. Please check back soon!",
                actionLabel = "Show all videos",
                onAction = onClearSearch
            )
        }
        return
    }

    // Curated home layout: featured + shorts carousel + stories.
    if (query.isBlank() && category == Category.All) {
        val featured = videos.firstOrNull { !it.isShort } ?: videos.first()
        val shorts = videos.filter { it.isShort && it.id != featured.id }
        val stories = videos.filter { !it.isShort && it.id != featured.id }

        item(key = "featured-title") {
            SectionTitle("Featured for you", modifier = Modifier.revealOnce("$scope-ft", tracker, 0))
        }
        item(key = "featured") {
            FeaturedVideoCard(
                video = featured,
                onClick = { onPlay(featured) },
                modifier = Modifier
                    .padding(horizontal = ScreenPadding)
                    .revealOnce("$scope-featured", tracker, 1)
            )
        }

        if (shorts.isNotEmpty()) {
            item(key = "shorts-title") {
                SectionTitle(
                    "Bite-size Shorts", subtitle = "Quick stories & bhajans", onSeeAll = onSeeAllShorts,
                    modifier = Modifier.revealOnce("$scope-st", tracker, 0)
                )
            }
            item(key = "shorts-row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    shorts.chunked(SHORTS_AD_EVERY).forEachIndexed { slot, chunk ->
                        itemsIndexed(chunk, key = { _, it -> it.id }) { i, short ->
                            ShortCard(
                                short, onClick = { onPlay(short) },
                                modifier = Modifier
                                    .width(150.dp)
                                    .revealOnce("$scope-sr-${short.id}", tracker, i)
                            )
                        }
                        val adKey = NativeAds.SHORTS_ROW + slot
                        if (chunk.size == SHORTS_AD_EVERY && !NativeAds.isUnavailable(adKey)) {
                            item(key = "ad-sr-$slot") {
                                InlineNativeAd(adKey, NativeAdStyle.Short, Modifier.width(150.dp))
                            }
                        }
                    }
                }
            }
        }

        item(key = "ad-home-feed") {
            NativeAdCard(
                placement = NativeAds.HOME_FEED,
                modifier = Modifier.padding(horizontal = ScreenPadding).padding(top = 24.dp)
            )
        }

        if (stories.isNotEmpty()) {
            item(key = "stories-title") {
                SectionTitle(
                    "Stories for little hearts", subtitle = "Moral stories with Krishna's wisdom",
                    modifier = Modifier.revealOnce("$scope-stt", tracker, 0)
                )
            }
            videoList(stories, scope, tracker, onPlay)
        }
        return
    }

    if (category == Category.Shorts) {
        shortsPage(results, query, shortsSort, onShortsSort, scope, tracker, onPlay)
        return
    }

    item(key = "results-title") {
        SectionTitle(
            title = when {
                query.isNotBlank() -> "Results for \"$query\""
                category == Category.Stories -> "All Stories"
                else -> "All videos"
            },
            subtitle = "${results.size} video${if (results.size == 1) "" else "s"}",
            modifier = Modifier.revealOnce("$scope-rt", tracker, 0)
        )
    }
    videoList(results, scope, tracker, onPlay)
}

/** Dedicated Shorts tab: gradient banner, sort toggle and a staggered two-column grid. */
private fun LazyListScope.shortsPage(
    shorts: List<VideoUi>,
    query: String,
    sort: ShortsSort,
    onSort: (ShortsSort) -> Unit,
    scope: String,
    tracker: RevealTracker,
    onPlay: (VideoUi) -> Unit,
) {
    val sorted = when (sort) {
        ShortsSort.Latest -> shorts.sortedByDescending { it.publishedAtMillis }
        ShortsSort.Popular -> shorts.sortedByDescending { it.views ?: -1 }
    }
    val ranked = sort == ShortsSort.Popular && sorted.any { it.views != null }

    item(key = "shorts-banner") {
        ShortsBanner(
            count = shorts.size,
            totalViews = shorts.mapNotNull { it.views }.takeIf { it.isNotEmpty() }?.sum(),
            query = query,
            onPlay = { sorted.firstOrNull()?.let(onPlay) },
            modifier = Modifier.revealOnce("$scope-banner", tracker, 0)
        )
    }
    item(key = "shorts-sort") {
        SortToggle(sort, onSort, Modifier.revealOnce("$scope-sort", tracker, 1))
    }

    val rowGap = 14.dp
    val stagger = 40.dp

    // Mix shorts with an ad cell after every SHORTS_AD_EVERY shorts, then lay out two per row.
    val cells = buildList {
        sorted.forEachIndexed { position, v ->
            add(GridCell.Short(position, v))
            val slot = position / SHORTS_AD_EVERY
            if ((position + 1) % SHORTS_AD_EVERY == 0 && position != sorted.lastIndex) {
                val key = NativeAds.SHORTS_GRID + slot
                if (!NativeAds.isUnavailable(key)) add(GridCell.Ad(key))
            }
        }
    }
    cells.chunked(2).forEachIndexed { rowIndex, pair ->
        val rowKey = pair.joinToString("-") { it.key }
        item(key = "shorts-grid-${sort.name}-$rowKey") {
            Row(
                Modifier
                    .padding(horizontal = ScreenPadding)
                    .padding(bottom = rowGap),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                pair.forEachIndexed { col, cell ->
                    // Right column sits lower for a playful staggered look.
                    val cellModifier = Modifier
                        .weight(1f)
                        .then(if (col == 1) Modifier.offset(y = stagger) else Modifier)
                    when (cell) {
                        is GridCell.Ad -> InlineNativeAd(cell.key, NativeAdStyle.Short, cellModifier)
                        is GridCell.Short -> ShortCard(
                            cell.video,
                            onClick = { onPlay(cell.video) },
                            rank = if (ranked && cell.position < 3) cell.position + 1 else null,
                            modifier = cellModifier
                                .revealOnce("$scope-${sort.name}-${cell.video.id}", tracker, col + (rowIndex % 3))
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
    item(key = "shorts-grid-end") { Spacer(Modifier.height(stagger)) }
}

private fun LazyListScope.videoList(
    videos: List<VideoUi>,
    scope: String,
    tracker: RevealTracker,
    onPlay: (VideoUi) -> Unit,
) {
    videos.chunked(STORIES_AD_EVERY).forEachIndexed { slot, chunk ->
        itemsIndexed(chunk, key = { _, it -> "card-${it.id}" }) { i, video ->
            VideoCard(
                video = video,
                onClick = { onPlay(video) },
                modifier = Modifier
                    .padding(horizontal = ScreenPadding)
                    .padding(bottom = 18.dp)
                    .revealOnce("$scope-card-${video.id}", tracker, i % 3)
            )
        }
        // Story-style native ad between groups of cards (not after the very last card).
        val adKey = NativeAds.STORIES + slot
        if (chunk.size == STORIES_AD_EVERY && (slot + 1) * STORIES_AD_EVERY < videos.size &&
            !NativeAds.isUnavailable(adKey)
        ) {
            item(key = "ad-stories-$scope-$slot") {
                InlineNativeAd(
                    adKey, NativeAdStyle.Video,
                    Modifier
                        .padding(horizontal = ScreenPadding)
                        .padding(bottom = 18.dp)
                )
            }
        }
    }
}

/** One cell of the Shorts grid: a short, or a native ad slot. */
private sealed interface GridCell {
    val key: String

    data class Short(val position: Int, val video: VideoUi) : GridCell {
        override val key get() = video.id
    }

    data class Ad(override val key: String) : GridCell
}

/** A native ad card after every N Shorts (carousel and Shorts tab). */
private const val SHORTS_AD_EVERY = 5
/** A native ad card after every N story cards. */
private const val STORIES_AD_EVERY = 5

@Composable
private fun ShortsBanner(
    count: Int,
    totalViews: Long?,
    query: String,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shift by rememberInfiniteTransition(label = "banner").animateFloat(
        0f, 1f, infiniteRepeatable(tween(5000), RepeatMode.Reverse), label = "bannerShift"
    )
    Box(
        modifier
            .padding(horizontal = ScreenPadding)
            .padding(top = 20.dp)
            .fillMaxWidth()
            .shadow(12.dp, MaterialTheme.shapes.large)
            .clip(MaterialTheme.shapes.large)
            .drawBehind {
                drawRect(
                    Brush.linearGradient(
                        listOf(LotusPink, Color(0xFFFF7A59), Marigold),
                        start = Offset(size.width * shift * 0.6f, 0f),
                        end = Offset(size.width * (0.4f + shift * 0.6f) + size.width, size.height)
                    )
                )
                drawCircle(Color.White.copy(alpha = 0.12f), size.height * 0.9f, Offset(size.width * 0.95f, 0f))
                drawCircle(Color.White.copy(alpha = 0.08f), size.height * 0.45f, Offset(size.width * 0.70f, size.height))
            }
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(R.drawable.ic_bolt), null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    if (query.isBlank()) "Shorts" else "Shorts for \"$query\"",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Bite-size bhakti — quick stories, bhajans & little lessons to watch anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f)
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                BannerStat("$count", "shorts")
                if (totalViews != null) {
                    Spacer(Modifier.width(18.dp))
                    BannerStat(formatCount(totalViews), "views")
                }
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .clickable(onClick = onPlay)
                        .padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(painterResource(R.drawable.ic_play), null, tint = LotusPink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Play", style = MaterialTheme.typography.labelLarge, color = LotusPink)
                }
            }
        }
    }
}

@Composable
private fun BannerStat(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
    }
}

@Composable
private fun SortToggle(selected: ShortsSort, onSelect: (ShortsSort) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .padding(horizontal = ScreenPadding, vertical = 18.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(50))
            .padding(4.dp)
    ) {
        ShortsSort.entries.forEach { option ->
            val isSelected = option == selected
            val bg by animateColorAsState(
                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, label = "sortBg"
            )
            val fg by animateColorAsState(
                if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "sortFg"
            )
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .clickable { onSelect(option) }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(option.icon), null, tint = fg, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(option.label, style = MaterialTheme.typography.labelLarge, color = fg)
            }
        }
    }
}

/** Header numbers: prefer channel stats from YouTube, fall back to what we can compute locally. */
private data class HeaderStats(val subscribers: Long?, val views: Long?, val videos: Long?)

private fun channelStatsFor(state: HomeScreenUiState.Success): HeaderStats {
    val ch = state.channel
    return HeaderStats(
        subscribers = ch?.subscriberCount?.takeIf { ch.hiddenSubscriberCount != true },
        views = ch?.viewCount ?: state.videoList.mapNotNull { it.views }.takeIf { it.isNotEmpty() }?.sum(),
        videos = ch?.videoCount ?: state.videoList.size.toLong(),
    )
}

// ───────────────────────────── Header ─────────────────────────────

@Composable
private fun HomeHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onJaap: () -> Unit,
    onFavorites: () -> Unit,
    favoritesCount: Int,
    stats: HeaderStats?,
    tracker: RevealTracker,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(Brush.linearGradient(HeaderGradient))
    ) {
        // Soft decorative shapes
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.98f, size.height * 0.05f)
            )
            drawCircle(
                color = Marigold.copy(alpha = 0.16f),
                radius = size.width * 0.16f,
                center = Offset(size.width * 0.80f, size.height * 0.62f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.02f, size.height * 1.0f)
            )
        }

        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = ScreenPadding, end = ScreenPadding, top = 18.dp, bottom = 26.dp)
        ) {
            // Top row: greeting on the left, quick actions on the right.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.revealOnce("h-actions", tracker, 0)
            ) {
                Text(
                    "Radhe Radhe 🙏",
                    style = MaterialTheme.typography.titleSmall,
                    color = MarigoldLight,
                    modifier = Modifier
                        .weight(1f)
                )
                GlassIconButton(R.drawable.ic_spa, "Mantra Jaap", onJaap)
                Spacer(Modifier.width(8.dp))
                GlassIconButton(R.drawable.ic_favorite, "My favourites", onFavorites, badge = favoritesCount)
                Spacer(Modifier.width(8.dp))
                GlassIconButton(R.drawable.ic_settings, "Settings", onSettings)
            }
            Spacer(Modifier.height(14.dp))
            // Brand row: logo + app name with the full width available.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.revealOnce("h-title", tracker, 1)
            ) {
                AppLogo(size = 54.dp)
                Spacer(Modifier.width(14.dp))
                Text(
                    AppLinks.APP_NAME,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Stories, bhajans & little lessons of love — made for young devotees.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f),
                modifier = Modifier.revealOnce("h-sub", tracker, 1)
            )
            if (stats != null) {
                Spacer(Modifier.height(18.dp))
                ChannelStatsRow(stats, Modifier.revealOnce("h-stats", tracker, 2))
            }
            Spacer(Modifier.height(18.dp))
            Box(Modifier.revealOnce("h-search", tracker, 3)) {
                SearchField(query, onQueryChange, onSearch)
            }
        }
    }
}

@Composable
private fun ChannelStatsRow(stats: HeaderStats, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.subscribers?.let { StatTile(R.drawable.ic_people, it, "Subscribers", Modifier.weight(1f)) }
        stats.views?.let { StatTile(R.drawable.ic_eye, it, "Total views", Modifier.weight(1f)) }
        stats.videos?.let { StatTile(R.drawable.ic_video_library, it, "Videos", Modifier.weight(1f)) }
    }
}

/** Frosted-glass tile with an animated count-up number. */
@Composable
private fun StatTile(@DrawableRes icon: Int, value: Long, label: String, modifier: Modifier = Modifier) {
    val shown = rememberCountUp(value)
    Column(
        modifier
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Icon(painterResource(icon), null, tint = MarigoldLight, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(6.dp))
        Text(formatCount(shown), style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.75f),
            maxLines = 1
        )
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(R.drawable.ic_search), contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    "Search stories, bhajans, festivals…",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(
                    painterResource(R.drawable.ic_close), contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ───────────────────────────── Pieces ─────────────────────────────

@Composable
private fun CategoryChips(
    selected: Category,
    counts: Map<Category, Int>,
    onSelect: (Category) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(top = 20.dp)
    ) {
        items(Category.entries, key = { it.name }) { cat ->
            val isSelected = cat == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(cat) },
                label = {
                    Text(
                        "${cat.label}  ${counts[cat] ?: 0}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                },
                leadingIcon = when (cat) {
                    Category.Stories -> {
                        { Icon(painterResource(R.drawable.ic_auto_stories), null, Modifier.size(18.dp)) }
                    }
                    Category.Shorts -> {
                        { Icon(painterResource(R.drawable.ic_bolt), null, Modifier.size(18.dp)) }
                    }
                    Category.All -> null
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    selectedBorderColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String? = null,
    onSeeAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = ScreenPadding, end = 8.dp, top = 28.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(width = 4.dp, height = 20.dp)
                        .background(Marigold, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
            }
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 14.dp, top = 2.dp)
                )
            }
        }
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text("See all", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun Footer(lastUpdatedMillis: Long, source: VideoSource) {
    val status = when {
        source == VideoSource.Bundled -> "Showing saved videos · tap \"Check now\" for the latest"
        lastUpdatedMillis > 0 -> "Videos updated " + DateUtils.getRelativeTimeSpanString(
            lastUpdatedMillis, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
        )
        else -> null
    }
    Text(
        listOfNotNull("Made with 💛 for little devotees", "Jai Shri Krishna", status).joinToString("\n"),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun GlassIconButton(@DrawableRes icon: Int, description: String, onClick: () -> Unit, badge: Int = 0) {
    Box {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), contentDescription = description, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        AnimatedVisibility(
            visible = badge > 0,
            enter = scaleIn(),
            exit = scaleOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 4.dp, y = (-4).dp)
        ) {
            Text(
                if (badge > 99) "99+" else "$badge",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .background(LotusPink, RoundedCornerShape(50))
                    .border(1.5.dp, KrishnaBlueDeep, RoundedCornerShape(50))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

// ───────────────────────────── Jaap banner ─────────────────────────────

@Composable
private fun JaapBanner(todayCount: Int, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val rotation by rememberInfiniteTransition(label = "mala").animateFloat(
        0f, 360f, infiniteRepeatable(tween(30_000, easing = LinearEasing)), label = "malaRotation"
    )
    val interaction = remember { MutableInteractionSource() }
    val malasToday = todayCount / JaapStore.MALA_SIZE
    // Beads light up as today's chanting progresses through the current mala.
    val litFraction by animateFloatAsState(
        (todayCount % JaapStore.MALA_SIZE) / JaapStore.MALA_SIZE.toFloat(), tween(600), label = "lit"
    )

    Row(
        modifier
            .padding(horizontal = ScreenPadding)
            .padding(top = 18.dp)
            .fillMaxWidth()
            .pressScale(interaction, 0.97f)
            .shadow(10.dp, MaterialTheme.shapes.large)
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(Color(0xFF8E1F5B), Color(0xFFD6457F), Color(0xFF6D3FD1))))
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onOpen)
            .padding(start = 20.dp, end = 14.dp, top = 18.dp, bottom = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("📿 Mantra Jaap", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    todayCount == 0 -> "Start today's jaap — Radhe Radhe & 4 more mantras."
                    malasToday == 0 -> "Lovely chanting! Keep going to complete a mala."
                    malasToday == 1 -> "🌸 1 mala done today — wonderful!"
                    else -> "🌸 $malasToday malas done today — wonderful!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                if (todayCount == 0) "Start jaap  →" else "Continue jaap  →",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF8E1F5B),
                modifier = Modifier
                    .background(Color.White, RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        // Today's count inside a slowly turning mala
        Box(Modifier.size(118.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(96.dp)
                    .background(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)), CircleShape)
            )
            Canvas(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = rotation }
            ) {
                val beads = 36
                val r = size.minDimension / 2f - 5.dp.toPx()
                val lit = (litFraction * beads).toInt()
                for (i in 0 until beads) {
                    val a = Math.toRadians(-90.0 + i * 360.0 / beads)
                    drawCircle(
                        color = when {
                            i == 0 -> Marigold
                            i <= lit -> Color.White
                            else -> Color.White.copy(alpha = 0.3f)
                        },
                        radius = if (i == 0) 5.5.dp.toPx() else 3.2.dp.toPx(),
                        center = Offset(center.x + r * kotlin.math.cos(a).toFloat(), center.y + r * kotlin.math.sin(a).toFloat())
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedContent(
                    targetState = todayCount,
                    transitionSpec = { (fadeIn(tween(250)) + slideInVertically { it / 2 }) togetherWith fadeOut(tween(150)) },
                    label = "todayCount"
                ) { value ->
                    Text(
                        formatCount(value.toLong()),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1
                    )
                }
                Text("today", style = MaterialTheme.typography.labelSmall, color = MarigoldLight)
            }
        }
    }
}
