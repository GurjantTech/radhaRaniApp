package com.radharani.app

import com.radharani.app.update.InAppUpdateManager
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.radharani.app.ads.AdsManager
import com.radharani.app.ui.navigation.NavigationStack
import com.radharani.app.ui.theme.RadhaRaniKidsAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        // The header and player are always dark, so use light status-bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        // Let content draw behind 3-button navigation without a solid white strip.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        // Consent (EEA/UK) + family-safe ad settings, then the Mobile Ads SDK.
        AdsManager.start(this)
        // Google Play in-app updates: register, then check once per launch.
        InAppUpdateManager.register(this)
        InAppUpdateManager.checkForUpdate()
        setContent {
            RadhaRaniKidsAppTheme {
                NavigationStack()
            }
        }
    }
}
