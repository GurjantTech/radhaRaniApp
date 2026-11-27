package com.radharani.app.ui.screens.components

import android.text.format.DateUtils
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.radharani.app.R
import com.radharani.app.data.local.RefreshAvailability
import com.radharani.app.data.local.RefreshLimiter
import com.radharani.app.ui.theme.Marigold
import com.radharani.app.ui.theme.PeacockTeal
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Fresh-content card: live countdown to the next automatic refresh, plus a
 * "Check now" button that unlocks once the usage limit allows it.
 * A manual check resets the automatic timer, so YouTube is called at most twice a week.
 */
@Composable
fun UpdateCard(
    availability: RefreshAvailability,
    autoRefreshAtMillis: Long,
    isChecking: Boolean,
    lastUpdatedMillis: Long,
    onCheck: () -> Unit,
    onTick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(availability, autoRefreshAtMillis) {
        while (true) {
            now = System.currentTimeMillis()
            val manualUnlocked = !availability.canRefresh && now >= availability.nextAvailableAtMillis
            val autoPassed = autoRefreshAtMillis in 1..now
            if (manualUnlocked || autoPassed) {
                onTick() // re-read limits so the card updates on time
                break
            }
            delay(1_000)
        }
    }

    val manualRemaining = (availability.nextAvailableAtMillis - now).coerceAtLeast(0)
    val locked = !availability.canRefresh && manualRemaining > 0
    val autoRemaining = (autoRefreshAtMillis - now).coerceAtLeast(0)
    val autoDue = autoRefreshAtMillis == 0L || autoRemaining == 0L
    val autoProgress = 1f - (autoRemaining.toFloat() / RefreshLimiter.AUTO_INTERVAL_MILLIS).coerceIn(0f, 1f)

    val spin = rememberInfiniteTransition(label = "spin").animateFloat(
        0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "spinAngle"
    )
    val lastUpdated = when {
        lastUpdatedMillis <= 0 -> "Showing saved videos"
        now - lastUpdatedMillis < 60_000 -> "Updated just now"
        else -> "Updated " + DateUtils.getRelativeTimeSpanString(lastUpdatedMillis, now, DateUtils.MINUTE_IN_MILLIS)
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Ring fills up as the next automatic refresh approaches.
                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { if (isChecking) 1f else autoProgress },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 4.dp,
                        color = PeacockTeal,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                    Icon(
                        painterResource(R.drawable.ic_refresh), null,
                        tint = PeacockTeal,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer { rotationZ = if (isChecking) spin.value else 0f }
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        when {
                            isChecking -> "Checking YouTube…"
                            autoDue -> "Updating automatically soon"
                            else -> "Auto-update in ${formatCountdown(autoRemaining)}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(lastUpdated, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${availability.usedThisWeek} of ${availability.maxPerWeek} updates used this week",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "New videos are fetched automatically twice a week. Tap \"Check now\" to update sooner — " +
                    "that counts as one of the two updates.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onCheck,
                enabled = !locked && !isChecking,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painterResource(if (locked) R.drawable.ic_hourglass else R.drawable.ic_refresh), null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    when {
                        isChecking -> "Checking…"
                        locked -> "Check now in ${formatCountdown(manualRemaining)}"
                        else -> "Check now"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
            if (locked) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).background(Marigold, CircleShape))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Updates are limited to twice a week, 3 days apart",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** 2d 14h 05m · 3h 12m 09s · 4m 30s */
fun formatCountdown(millis: Long): String {
    val totalSec = millis / 1000
    val d = totalSec / 86_400
    val h = (totalSec % 86_400) / 3_600
    val m = (totalSec % 3_600) / 60
    val s = totalSec % 60
    return when {
        d > 0 -> String.format(Locale.US, "%dd %dh %02dm", d, h, m)
        h > 0 -> String.format(Locale.US, "%dh %02dm %02ds", h, m, s)
        else -> String.format(Locale.US, "%dm %02ds", m, s)
    }
}
