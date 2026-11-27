package com.radharani.app.ui.screens.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.radharani.app.R
import com.radharani.app.ui.screens.model.VideoUi
import com.radharani.app.ui.theme.LotusPink
import kotlinx.coroutines.launch

/** What cards need to show and toggle hearts. Provided once near the root. */
class FavoritesController(
    val ids: Set<String>,
    val onToggle: (VideoUi) -> Unit,
) {
    fun isFavorite(video: VideoUi) = video.id in ids
}

val LocalFavorites = compositionLocalOf<FavoritesController?> { null }

/**
 * Round heart button that pops when tapped. Reads [LocalFavorites];
 * renders nothing when favourites aren't provided (e.g. previews).
 */
@Composable
fun FavoriteButton(
    video: VideoUi,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    container: Color = Color.Black.copy(alpha = 0.38f),
    idleTint: Color = Color.White,
) {
    val controller = LocalFavorites.current ?: return
    val isFav = controller.isFavorite(video)
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    Box(
        modifier
            .size(size)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .clip(CircleShape)
            .background(container)
            .clickable {
                controller.onToggle(video)
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                scope.launch {
                    scale.snapTo(0.6f)
                    scale.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessMedium))
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
            contentDescription = if (isFav) "Remove from favourites" else "Add to favourites",
            tint = if (isFav) LotusPink else idleTint,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}
