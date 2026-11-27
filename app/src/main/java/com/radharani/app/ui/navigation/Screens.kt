package com.radharani.app.ui.navigation

sealed class Screens(val routes: String) {
    object SplashScreen : Screens("splash_screen")
    object HomeScreen : Screens("home_screen")
    object Settings : Screens("settings")
    object Jaap : Screens("jaap")
    object Favorites : Screens("favorites")
    object Onboarding : Screens("onboarding")
    object MantraInfo : Screens("mantra_info/{id}")

    companion object {
        fun mantraInfo(id: String) = "mantra_info/$id"
    }
}
