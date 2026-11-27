package com.radharani.app.ui.screens.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.radharani.app.R

/** The app icon (peacock feather on Krishna blue) as a rounded tile, matching the launcher icon. */
@Composable
fun AppLogo(size: Dp, modifier: Modifier = Modifier, elevation: Dp = size * 0.12f) {
    val shape = RoundedCornerShape(size * 0.26f)
    Image(
        painter = painterResource(R.drawable.ic_app_icon),
        contentDescription = "Radha Rani",
        modifier = modifier
            .size(size)
            .shadow(elevation, shape)
            .clip(shape)
            .border(size * 0.015f, Color.White.copy(alpha = 0.25f), shape)
    )
}
