package com.radharani.app.ui.screens.components

import com.radharani.app.analytics.Analytics

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.radharani.app.ui.screens.model.VideoUi

/**
 * Full-screen player that slides up over the current screen when [selectedId] is set.
 * Back closes it. [videos] supplies the "Up next" list.
 */
@Composable
fun PlayerOverlay(
    videos: List<VideoUi>,
    selectedId: String?,
    onSelectedChange: (String?) -> Unit,
) {
    val selected = videos.firstOrNull { it.id == selectedId }
    // Keep showing the last video while the exit animation runs.
    var lastShown by remember { mutableStateOf<VideoUi?>(null) }
    if (selected != null) lastShown = selected

    // One video_play (+ player screen_view) each time a different video opens.
    LaunchedEffect(selected?.id) {
        selected?.let {
            Analytics.screen(Analytics.Screen.PLAYER)
            Analytics.event(
                Analytics.Event.VIDEO_PLAY,
                "video_id" to it.id, "video_title" to it.title, "is_short" to it.isShort
            )
        }
    }

    BackHandler(enabled = selected != null) { onSelectedChange(null) }

    AnimatedVisibility(
        visible = selected != null,
        enter = slideInVertically(tween(320)) { it / 3 } + fadeIn(tween(220)),
        exit = slideOutVertically(tween(260)) { it / 3 } + fadeOut(tween(200)),
    ) {
        val current = selected ?: lastShown
        if (current != null) {
            PlayerSheet(
                video = current,
                upNext = videos
                    .filter { it.id != current.id }
                    .sortedBy { it.isShort != current.isShort },
                onSelect = { onSelectedChange(it.id) },
                onClose = { onSelectedChange(null) }
            )
        }
    }
}
