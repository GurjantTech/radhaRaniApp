package com.radharani.app.ui.screens.model

import androidx.core.text.HtmlCompat
import com.radharani.app.data.remote.dto.ItemDto
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Presentation model for a single video, prepared for display. */
data class VideoUi(
    val id: String,
    val title: String,
    val description: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val tags: List<String>,
    val isShort: Boolean,
    val publishedAtMillis: Long,
    val views: Long? = null,
    val likes: Long? = null,
    val comments: Long? = null,
    val durationSeconds: Long? = null,
) {
    val watchUrl: String
        get() = if (isShort) "https://www.youtube.com/shorts/$id"
        else "https://www.youtube.com/watch?v=$id"
}

private val hashtagRegex = Regex("#[\\p{L}\\p{N}_]+")
private val shortTags = setOf("short", "shorts", "ytshorts")
private val noiseTags = shortTags + setOf("video", "viral", "trending")

fun ItemDto.toUi(): VideoUi {
    val rawTitle = decodeHtml(snippet.title)
    val hashtags = hashtagRegex.findAll(rawTitle)
        .map { it.value.removePrefix("#").lowercase(Locale.ROOT) }
        .distinct()
        .toList()

    return VideoUi(
        id = id.videoId,
        title = cleanTitle(rawTitle),
        description = decodeHtml(snippet.description),
        channelTitle = snippet.channelTitle.orEmpty(),
        // hqdefault is sharper than the "medium" thumbnail returned by search.
        thumbnailUrl = "https://i.ytimg.com/vi/${id.videoId}/hqdefault.jpg",
        tags = hashtags.filterNot { it in noiseTags }.take(3),
        // A #short hashtag, or a vertical-length video of a minute or less.
        isShort = hashtags.any { it in shortTags } ||
            (stats?.durationSeconds?.let { it in 1..60 } == true),
        publishedAtMillis = parseIsoDate(snippet.publishedAt),
        views = stats?.viewCount,
        likes = stats?.likeCount,
        comments = stats?.commentCount,
        durationSeconds = stats?.durationSeconds,
    )
}

private fun decodeHtml(text: String?): String =
    if (text.isNullOrEmpty()) "" else
        HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()

/** Removes hashtags and dangling separators so titles read cleanly. */
private fun cleanTitle(title: String): String =
    title.replace(hashtagRegex, "")
        .replace(Regex("\\s{2,}"), " ")
        .trim()
        .trimEnd('|', '-', '–', '—', ':', ' ')
        .ifBlank { title }

private fun parseIsoDate(value: String?): Long {
    if (value.isNullOrBlank()) return 0L
    return try {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .parse(value)?.time ?: 0L
    } catch (_: Exception) {
        0L
    }
}

/** 950 → "950", 1_250 → "1.2K", 3_400_000 → "3.4M". */
fun formatCount(value: Long): String = when {
    value >= 1_000_000_000 -> trimDecimal(value / 1_000_000_000.0) + "B"
    value >= 1_000_000 -> trimDecimal(value / 1_000_000.0) + "M"
    value >= 1_000 -> trimDecimal(value / 1_000.0) + "K"
    else -> value.toString()
}

private fun trimDecimal(v: Double): String {
    val rounded = Math.floor(v * 10) / 10
    return if (rounded >= 100 || rounded % 1.0 == 0.0) rounded.toLong().toString()
    else String.format(Locale.US, "%.1f", rounded)
}

/** 56 → "0:56", 3725 → "1:02:05". */
fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}
