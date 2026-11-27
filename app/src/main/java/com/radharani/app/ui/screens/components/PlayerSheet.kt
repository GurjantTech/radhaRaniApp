package com.radharani.app.ui.screens.components

import com.radharani.app.analytics.Analytics

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import com.radharani.app.ui.theme.LotusPink
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.radharani.app.R
import com.radharani.app.ui.screens.model.VideoUi
import com.radharani.app.ui.screens.model.formatCount
import androidx.annotation.DrawableRes

/**
 * Full-screen "Now playing" experience: embedded player on top,
 * details + actions + "Up next" list underneath.
 */
@Composable
fun PlayerSheet(
    video: VideoUi,
    upNext: List<VideoUi>,
    onSelect: (VideoUi) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var descriptionExpanded by remember(video.id) { mutableStateOf(false) }

    LaunchedEffect(video.id) { listState.scrollToItem(0) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Player area (dark, edge-to-edge under the status bar)
        Column(
            Modifier
                .background(Color.Black)
                .statusBarsPadding()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        painterResource(R.drawable.ic_chevron_down),
                        contentDescription = "Close player",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    "Now playing",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    Analytics.event(Analytics.Event.VIDEO_SHARE, "video_id" to video.id)
                    shareVideo(context, video)
                }) {
                    Icon(
                        painterResource(R.drawable.ic_share),
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            YouTubePlayerBox(videoId = video.id)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item(key = "details-${video.id}") {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TypeBadge(video.isShort)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            listOf(video.channelTitle, relativeTime(video.publishedAtMillis))
                                .filter { it.isNotBlank() }.joinToString("  •  "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        video.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (video.views != null) {
                        Spacer(Modifier.height(14.dp))
                        // Equal-width tiles: labels can never wrap, however large the numbers are.
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.medium)
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerStat(R.drawable.ic_eye, video.views, "view", "views", Modifier.weight(1f))
                            StatDivider()
                            PlayerStat(R.drawable.ic_thumb_up, video.likes, "like", "likes", Modifier.weight(1f))
                            StatDivider()
                            PlayerStat(R.drawable.ic_comment, video.comments, "comment", "comments", Modifier.weight(1f))
                        }
                    }
                    if (video.tags.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        TagRow(video.tags)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                Analytics.event(Analytics.Event.VIDEO_OPEN_YOUTUBE, "video_id" to video.id)
                                openOnYouTube(context, video)
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_open_in_new), null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Open in YouTube")
                        }
                        val favorites = LocalFavorites.current
                        if (favorites != null) {
                            val isFav = favorites.isFavorite(video)
                            OutlinedButton(
                                onClick = { favorites.onToggle(video) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    1.dp,
                                    if (isFav) LotusPink else MaterialTheme.colorScheme.outline
                                ),
                            ) {
                                Icon(
                                    painterResource(if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
                                    null,
                                    tint = LotusPink,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (isFav) "Saved" else "Save", color = if (isFav) LotusPink else MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    if (video.description.isNotBlank()) {
                        Spacer(Modifier.height(18.dp))
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.shapes.medium
                                )
                                .clickable { descriptionExpanded = !descriptionExpanded }
                                .padding(16.dp)
                                .animateContentSize()
                        ) {
                            Text(
                                video.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (descriptionExpanded) "Show less" else "Show more",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (upNext.isNotEmpty()) {
                item(key = "upnext-header") {
                    Text(
                        "Up next",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp)
                    )
                }
                items(upNext, key = { "next-${it.id}" }) { next ->
                    CompactVideoRow(
                        video = next,
                        onClick = { onSelect(next) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
        }
    }
}

@Composable
private fun PlayerStat(
    @DrawableRes icon: Int,
    value: Long?,
    singular: String,
    plural: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(icon), null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                value?.let { formatCount(it) } ?: "–",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1
            )
        }
        Text(
            if (value == 1L) singular else plural,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
            maxLines = 1
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        Modifier
            .fillMaxHeight()
            .width(1.dp)
            .background(MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f))
    )
}

@Composable
private fun YouTubePlayerBox(videoId: String) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var player by remember { mutableStateOf<YouTubePlayer?>(null) }

    // Load (or switch) the video whenever the player is ready or the id changes.
    LaunchedEffect(player, videoId) {
        player?.loadVideo(videoId, 0f)
    }

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                YouTubePlayerView(ctx).apply {
                    lifecycleOwner.lifecycle.addObserver(this)
                    addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            player = youTubePlayer
                        }
                    })
                }
            },
            onRelease = { view ->
                lifecycleOwner.lifecycle.removeObserver(view)
                view.release()
            }
        )
    }
}

private fun openOnYouTube(context: Context, video: VideoUi) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.watchUrl))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

private fun shareVideo(context: Context, video: VideoUi) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, video.title)
        putExtra(Intent.EXTRA_TEXT, "${video.title}\n\nWatch on the Radha Rani app 🙏\n${video.watchUrl}")
    }
    runCatching { context.startActivity(Intent.createChooser(send, "Share video")) }
}
