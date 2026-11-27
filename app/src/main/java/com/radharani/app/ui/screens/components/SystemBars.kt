package com.radharani.app.ui.screens.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Use on screens with a dark background behind the navigation bar
 * (splash, jaap) so the system navigation icons are drawn light.
 * Restores the previous style when the screen leaves.
 */
@Composable
fun LightNavigationBarIcons() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        if (window == null) {
            onDispose { }
        } else {
            val controller = WindowCompat.getInsetsController(window, view)
            val previous = controller.isAppearanceLightNavigationBars
            controller.isAppearanceLightNavigationBars = false
            onDispose { controller.isAppearanceLightNavigationBars = previous }
        }
    }
}
