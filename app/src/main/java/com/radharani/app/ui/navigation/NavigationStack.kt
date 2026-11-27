package com.radharani.app.ui.navigation

import com.radharani.app.analytics.Analytics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.radharani.app.update.UpdateBanner
import android.app.Activity
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import com.radharani.app.ads.AppOpenAdManager
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.navigation.NavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.radharani.app.ui.screens.components.FavoritesController
import com.radharani.app.ui.screens.components.LocalFavorites
import com.radharani.app.ui.screens.favorites.FavoritesScreen
import com.radharani.app.ui.screens.favorites.FavoritesViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.radharani.app.ui.screens.HomeScreen
import com.radharani.app.ui.screens.SettingsScreen
import com.radharani.app.ui.screens.SplashScreen
import com.radharani.app.ui.screens.onboarding.OnboardingScreen
import com.radharani.app.data.local.OnboardingPrefs
import androidx.compose.ui.platform.LocalContext
import com.radharani.app.ui.screens.jaap.MantraInfoScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.radharani.app.ui.screens.jaap.JaapScreen

private const val NAV_ANIM_MS = 350

@Composable
fun NavigationStack() {
    val navController = rememberNavController()
    // Firebase screen_view for every navigation destination.
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, arguments ->
            when (destination.route) {
                Screens.SplashScreen.routes -> Analytics.screen(Analytics.Screen.SPLASH)
                Screens.Onboarding.routes -> Analytics.screen(Analytics.Screen.ONBOARDING)
                Screens.HomeScreen.routes -> Analytics.screen(Analytics.Screen.HOME)
                Screens.Settings.routes -> Analytics.screen(Analytics.Screen.SETTINGS)
                Screens.Jaap.routes -> Analytics.screen(Analytics.Screen.JAAP)
                Screens.Favorites.routes -> Analytics.screen(Analytics.Screen.FAVORITES)
                Screens.MantraInfo.routes -> {
                    Analytics.screen(Analytics.Screen.MANTRA_INFO)
                    Analytics.event(Analytics.Event.MANTRA_OPEN, "mantra_id" to arguments?.getString("id"))
                }
                else -> destination.route?.let { Analytics.screen(it) }
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    val context = LocalContext.current
    val onboardingPrefs = remember { OnboardingPrefs(context.applicationContext) }
    // Activity-scoped so every screen shares the same favourites.
    val favoritesViewModel: FavoritesViewModel = hiltViewModel()
    val favoriteIds by favoritesViewModel.favoriteIds.collectAsState()
    val controller = remember(favoriteIds) {
        FavoritesController(favoriteIds.keys) { video ->
            val added = favoritesViewModel.toggle(video)
            Analytics.event(
                Analytics.Event.FAVORITE_TOGGLE,
                "video_id" to video.id, "is_short" to video.isShort, "added" to added
            )
        }
    }

    CompositionLocalProvider(LocalFavorites provides controller) {
    Box(Modifier.fillMaxSize()) {
    NavHost(
        navController,
        startDestination = Screens.SplashScreen.routes,
        enterTransition = { slideIntoContainer(SlideDirection.Start, tween(NAV_ANIM_MS)) + fadeIn(tween(NAV_ANIM_MS)) },
        exitTransition = { slideOutOfContainer(SlideDirection.Start, tween(NAV_ANIM_MS)) { it / 4 } + fadeOut(tween(NAV_ANIM_MS)) },
        popEnterTransition = { slideIntoContainer(SlideDirection.End, tween(NAV_ANIM_MS)) { it / 4 } + fadeIn(tween(NAV_ANIM_MS)) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End, tween(NAV_ANIM_MS)) + fadeOut(tween(NAV_ANIM_MS)) },
    ) {
        composable(
            route = Screens.SplashScreen.routes,
            exitTransition = { fadeOut(tween(500)) },
        ) {
            SplashScreen(onFinished = {
                // App open ad (if one is ready and allowed), shown over Home.
                (context as? Activity)?.let { AppOpenAdManager.showIfAvailable(it) }
                // First launch → intro pages; afterwards straight to Home.
                val next = if (onboardingPrefs.completed) Screens.HomeScreen.routes else Screens.Onboarding.routes
                navController.navigate(next) {
                    // Splash is never shown again on Back.
                    popUpTo(Screens.SplashScreen.routes) { inclusive = true }
                    launchSingleTop = true
                }
            })
        }
        composable(
            route = Screens.Onboarding.routes,
            enterTransition = { fadeIn(tween(600)) },
            exitTransition = { fadeOut(tween(500)) },
        ) {
            OnboardingScreen(onFinished = {
                Analytics.event(Analytics.Event.ONBOARDING_COMPLETE, "first_time" to !onboardingPrefs.completed)
                onboardingPrefs.completed = true
                if (navController.previousBackStackEntry != null) {
                    // Opened again from Settings → just go back.
                    navController.popBackStack()
                } else {
                    navController.navigate(Screens.HomeScreen.routes) {
                        popUpTo(Screens.Onboarding.routes) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            })
        }
        composable(
            route = Screens.HomeScreen.routes,
            enterTransition = {
                val from = initialState.destination.route
                if (from == Screens.SplashScreen.routes || from == Screens.Onboarding.routes) fadeIn(tween(600))
                else slideIntoContainer(SlideDirection.Start, tween(NAV_ANIM_MS)) + fadeIn(tween(NAV_ANIM_MS))
            },
        ) {
            HomeScreen(navController)
        }
        composable(route = Screens.Settings.routes) {
            SettingsScreen(navController)
        }
        composable(route = Screens.Jaap.routes) {
            JaapScreen(navController)
        }
        composable(
            route = Screens.MantraInfo.routes,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            MantraInfoScreen(navController, entry.arguments?.getString("id").orEmpty())
        }
        composable(route = Screens.Favorites.routes) {
            FavoritesScreen(navController, favoritesViewModel)
        }
    }
    // In-app update progress / "Restart to update", above every screen.
    UpdateBanner(Modifier.align(Alignment.BottomCenter))
    }
    }
}
