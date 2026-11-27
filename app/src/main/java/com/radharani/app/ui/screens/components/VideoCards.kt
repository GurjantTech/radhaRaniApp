package com.radharani.app.ui.screens.components

import android.text.format.DateUtils
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.radharani.app.R
import com.radharani.app.ui.screens.model.VideoUi
import com.radharani.app.ui.screens.model.formatCount
import com.radharani.app.ui.screens.model.formatDuration
import com.radharani.app.ui.theme.KrishnaBlue
import com.radharani.app.ui.theme.LotusPink
import com.radharani.app.ui.theme.Marigold

fun relativeTime(millis: Long): String =
    if (millis <= 0L) "" else DateUtils.getRelativeTimeSpanString(
        millis, System.currentTimeMillis(), DateUtils.DAY_IN_MILLIS
    ).toString()

/** Pink → marigold → violet ring used around Shorts. */
val ShortsRingBrush = Brush.linearGradient(listOf(LotusPink, Marigold, Color(0xFF7B5CFF)))

/** Thumbnail image with a soft placeholder while it loads. */
@Composable
fun VideoThumbnail(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        overlay()
    }
}

@Composable
fun PlayBadge(size: Dp = 52.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, CircleShape)
            .background(Color.White.copy(alpha = 0.95f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_play),
            contentDescription = "Play",
            tint = KrishnaBlue,
            modifier = Modifier
                .size(size * 0.55f)
                .padding(start = size * 0.04f)
        )
    }
}

@Composable
fun TypeBadge(isShort: Boolean, modifier: Modifier = Modifier) {
    val (label, color, icon) = if (isShort) Triple("SHORT", LotusPink, R.drawable.ic_bolt)
    else Triple("STORY", Marigold, R.drawable.ic_auto_stories)
    Pill(label = label, container = color, content = Color.White, icon = icon, modifier = modifier)
}

@Composable
fun Pill(
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
) {
    Row(
        modifier = modifier
            .background(container, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon), contentDescription = null,
                tint = content, modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = content)
    }
}

/** Dark translucent duration chip, e.g. "1:18". */
@Composable
fun DurationChip(seconds: Long?, modifier: Modifier = Modifier) {
    if (seconds == null || seconds <= 0) return
    Text(
        formatDuration(seconds),
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

/** Icon + compact number, e.g. 👁 1.2K. */
@Composable
fun StatItem(
    @DrawableRes icon: Int,
    value: Long?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    suffix: String = "",
) {
    if (value == null) return
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            formatCount(value) + suffix,
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

/** Views · likes · date row used under cards. */
@Composable
fun VideoStatsRow(video: VideoUi, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StatItem(R.drawable.ic_eye, video.views, suffix = " views")
        StatItem(R.drawable.ic_thumb_up, video.likes)
        Spacer(Modifier.weight(1f))
        Text(
            relativeTime(video.publishedAtMillis),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TagRow(tags: List<String>, modifier: Modifier = Modifier) {
    if (tags.isEmpty()) return
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        tags.forEach { tag ->
            Text(
                text = "#$tag",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

private val bottomScrim = Brush.verticalGradient(
    0f to Color.Transparent,
    0.45f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.85f)
)

/** Large hero card used for the featured video at the top of the feed. */
@Composable
fun FeaturedVideoCard(video: VideoUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.97f)
    ) {
        Column {
            VideoThumbnail(
                url = video.thumbnailUrl,
                contentDescription = video.title,
                modifier = Modifier
                    .fillMaxWidth()
                    // hqdefault thumbnails are letterboxed 4:3; a 16:9 crop hides the bars.
                    .aspectRatio(16f / 9f)
            ) {
                Box(Modifier.fillMaxSize().background(bottomScrim))
                Pill(
                    label = "✨ FEATURED",
                    container = Marigold,
                    content = Color(0xFF3A2500),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                )
                FavoriteButton(
                    video,
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
                PulseHalo(size = 110.dp, modifier = Modifier.align(Alignment.Center))
                PlayBadge(size = 60.dp, modifier = Modifier.align(Alignment.Center))
                DurationChip(
                    video.durationSeconds,
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                )
            }
            Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (video.description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = video.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatItem(R.drawable.ic_eye, video.views)
                            StatItem(R.drawable.ic_thumb_up, video.likes)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = relativeTime(video.publishedAtMillis),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                            .padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_play), contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Watch now",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

/** Standard feed card: 16:9 thumbnail with details underneath. */
@Composable
fun VideoCard(video: VideoUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction)
    ) {
        Column {
            VideoThumbnail(
                url = video.thumbnailUrl,
                contentDescription = video.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                TypeBadge(
                    isShort = video.isShort,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )
                FavoriteButton(
                    video,
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                )
                PlayBadge(size = 48.dp, modifier = Modifier.align(Alignment.Center))
                DurationChip(
                    video.durationSeconds,
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                )
            }
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (video.tags.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    TagRow(video.tags.take(2))
                }
                Spacer(Modifier.height(10.dp))
                VideoStatsRow(video)
            }
        }
    }
}

/**
 * Tall Shorts card with a gradient story-ring, duration, views and an optional rank badge.
 */
@Composable
fun ShortCard(
    video: VideoUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rank: Int? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .pressScale(interaction, 0.94f)
            .shadow(6.dp, shape)
            .background(ShortsRingBrush, shape)
            .padding(2.5.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onClick)
    ) {
        VideoThumbnail(
            url = video.thumbnailUrl,
            contentDescription = video.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.35f),
                            0.25f to Color.Transparent,
                            0.5f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.9f)
                        )
                    )
            )
            // Top row: rank / duration on the left, bolt on the right
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (rank != null) {
                    Text(
                        "🔥 #$rank",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF3A2500),
                        modifier = Modifier
                            .background(Marigold, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                DurationChip(video.durationSeconds)
                Spacer(Modifier.weight(1f))
                FavoriteButton(video, size = 30.dp)
            }
            PlayBadge(
                size = 40.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 24.dp)
            )
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.labelLarge.copy(lineHeight = 18.sp),
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (video.views != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatItem(R.drawable.ic_eye, video.views, color = Color.White.copy(alpha = 0.9f))
                        StatItem(R.drawable.ic_thumb_up, video.likes, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
        }
    }
}

/** Compact horizontal row used in the "Up next" list of the player. */
@Composable
fun CompactVideoRow(video: VideoUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VideoThumbnail(
            url = video.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier
                .width(136.dp)
                .aspectRatio(16f / 9f)
                .clip(MaterialTheme.shapes.small)
        ) {
            TypeBadge(
                isShort = video.isShort,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            )
            DurationChip(
                video.durationSeconds,
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = listOfNotNull(
                    video.views?.let { "${formatCount(it)} views" },
                    relativeTime(video.publishedAtMillis).ifBlank { null }
                ).joinToString("  •  "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
