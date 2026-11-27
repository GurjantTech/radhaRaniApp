package com.radharani.app.ui.screens

import com.radharani.app.analytics.Analytics

import android.widget.Toast
import com.radharani.app.update.InAppUpdateManager
import com.radharani.app.ads.AdFreeSessionCard
import com.radharani.app.ads.NativeAdCard
import com.radharani.app.ads.NativeAdStyle
import com.radharani.app.ads.NativeAds
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import com.radharani.app.ui.theme.KrishnaBlueDeep
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.radharani.app.BuildConfig
import com.radharani.app.R
import com.radharani.app.ui.screens.components.AppLogo
import com.radharani.app.ui.screens.components.UpdateCard
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.radharani.app.ui.navigation.Screens
import com.radharani.app.ui.screens.components.pressScale
import com.radharani.app.ui.screens.components.revealOnce
import com.radharani.app.ui.screens.components.rememberRevealTracker
import com.radharani.app.ui.theme.HeaderGradient
import com.radharani.app.ui.theme.KrishnaBlue
import com.radharani.app.ui.theme.LotusPink
import com.radharani.app.ui.theme.Marigold
import com.radharani.app.ui.theme.MarigoldLight
import com.radharani.app.ui.theme.PeacockTeal
import com.radharani.app.util.AppLinks
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel: SettingsViewModel = hiltViewModel()
    val availability by viewModel.availability.collectAsState()
    val autoRefreshAt by viewModel.autoRefreshAt.collectAsState()
    val lastUpdated by viewModel.lastUpdated.collectAsState()
    val isChecking by viewModel.isChecking.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbarHostState.showSnackbar(it) } }
    val tracker = rememberRevealTracker()
    val scrollState = rememberScrollState()
    // Keep the white status-bar icons readable once the blue header scrolls away.
    val statusBarAlpha by animateFloatAsState(
        if (scrollState.value > 300) 1f else 0f, tween(250), label = "sb"
    )

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        SettingsHeader(onBack = { navController.popBackStack() })

        // Rating card overlaps the header slightly.
        RateCard(
            onRate = { AppLinks.rateApp(context) },
            modifier = Modifier
                .offset(y = (-36).dp)
                .padding(horizontal = 20.dp)
                .revealOnce("rate", tracker, 0)
        )

        Column(Modifier.offset(y = (-16).dp)) {
            AdFreeSessionCard(
                Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .revealOnce("adfree", tracker, 1)
            )
            Column(
                Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .revealOnce("fresh", tracker, 1)
            ) {
                Text(
                    "FRESH CONTENT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )
                UpdateCard(
                    availability = availability,
                    autoRefreshAtMillis = autoRefreshAt,
                    isChecking = isChecking,
                    lastUpdatedMillis = lastUpdated,
                    onCheck = viewModel::checkNow,
                    onTick = viewModel::refreshTimers,
                )
            }

            NativeAdCard(
                placement = NativeAds.SETTINGS,
                style = NativeAdStyle.Small,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            SettingsSection("Share & support", Modifier.revealOnce("s1", tracker, 1)) {
                SettingsRow(
                    icon = R.drawable.ic_share, tint = KrishnaBlue,
                    title = "Share the app",
                    subtitle = "Invite family & friends to Radha Rani",
                    onClick = {
                        Analytics.event(Analytics.Event.SETTINGS_ACTION, "action" to "share_app")
                        AppLinks.shareApp(context)
                    }
                )
                RowDivider()
                SettingsRow(
                    icon = R.drawable.ic_star, tint = Marigold,
                    title = "Rate us on Play Store",
                    subtitle = "Your rating helps more children find us",
                    onClick = {
                        Analytics.event(Analytics.Event.SETTINGS_ACTION, "action" to "rate_app")
                        AppLinks.rateApp(context)
                    }
                )
                RowDivider()
                SettingsRow(
                    icon = R.drawable.ic_subscriptions, tint = Color(0xFFE53935),
                    title = "Subscribe on YouTube",
                    subtitle = "Never miss a new story",
                    onClick = {
                        Analytics.event(Analytics.Event.SETTINGS_ACTION, "action" to "youtube_subscribe")
                        AppLinks.openYouTubeChannel(context)
                    }
                )
            }

            SettingsSection("Help & more", Modifier.revealOnce("s2", tracker, 2)) {
                SettingsRow(
                    icon = R.drawable.ic_feedback, tint = PeacockTeal,
                    title = "Send feedback",
                    subtitle = "Ideas, requests or a problem? Tell us",
                    onClick = {
                        Analytics.event(Analytics.Event.SETTINGS_ACTION, "action" to "feedback")
                        AppLinks.sendFeedback(context)
                    }
                )
                RowDivider()
                SettingsRow(
                    icon = R.drawable.ic_apps, tint = LotusPink,
                    title = "More apps",
                    subtitle = "Explore our other apps on Google Play",
                    onClick = {
                        Analytics.event(Analytics.Event.SETTINGS_ACTION, "action" to "more_apps")
                        AppLinks.moreApps(context)
                    }
                )
            }

            SettingsSection("About", Modifier.revealOnce("s3", tracker, 3)) {
                SettingsRow(
                    icon = R.drawable.ic_info, tint = KrishnaBlue,
                    title = "App version",
                    subtitle = "${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                    onClick = null
                )
                RowDivider()
                SettingsRow(
                    icon = R.drawable.ic_refresh, tint = PeacockTeal,
                    title = "Check for updates",
                    subtitle = "Get the latest version from Google Play",
                    onClick = {
                        Analytics.event(Analytics.Event.SETTINGS_ACTION, "action" to "check_update")
                        InAppUpdateManager.checkForUpdate(userInitiated = true) { message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                RowDivider()
                SettingsRow(
                    icon = R.drawable.ic_spa, tint = LotusPink,
                    title = "View intro again",
                    subtitle = "See the welcome screens one more time",
                    onClick = {
                        Analytics.event(Analytics.Event.SETTINGS_ACTION, "action" to "view_intro")
                        navController.navigate(Screens.Onboarding.routes)
                    }
                )

            }

            Text(
                "Made with 💛 for little devotees\nJai Shri Krishna 🙏",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .graphicsLayer { alpha = statusBarAlpha }
            .background(KrishnaBlueDeep)
    )
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(16.dp)
    )
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(Brush.linearGradient(HeaderGradient))
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.06f), size.width * 0.45f, Offset(size.width, 0f))
            drawCircle(Marigold.copy(alpha = 0.14f), size.width * 0.18f, Offset(size.width * 0.12f, size.height * 0.85f))
        }
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_arrow_back), "Back", tint = Color.White)
                }
                Text(
                    "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            Spacer(Modifier.height(8.dp))
            AppLogo(size = 96.dp)
            Spacer(Modifier.height(14.dp))
            Text(AppLinks.APP_NAME, style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text(
                AppLinks.versionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MarigoldLight,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}


@Composable
private fun RateCard(onRate: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onRate,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.97f)
    ) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Enjoying ${AppLinks.APP_NAME}?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(5) { i -> PoppingStar(delayMillis = 250 + i * 110) }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Tap to rate us on Google Play",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PoppingStar(delayMillis: Int) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        scale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow))
    }
    Icon(
        painterResource(R.drawable.ic_star), contentDescription = null,
        tint = Marigold,
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
    )
}

@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
        ) {
            Column(Modifier.padding(vertical = 4.dp)) { content() }
        }
    }
}

@Composable
private fun SettingsRow(
    @DrawableRes icon: Int,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(42.dp)
                .background(tint.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(icon), null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (onClick != null) {
            Icon(
                painterResource(R.drawable.ic_chevron_right), null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
