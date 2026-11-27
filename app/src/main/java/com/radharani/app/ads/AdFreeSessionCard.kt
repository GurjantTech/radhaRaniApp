package com.radharani.app.ads

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Settings card: "Watch one short video to turn off full-screen ads for this session".
 * The rewarded ad is strictly opt-in — nothing plays until the user taps the button.
 */
@Composable
fun AdFreeSessionCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val paused = AdsManager.fullScreenAdsPaused
    val canRequest = AdsManager.canRequestAds
    val state = RewardedAdManager.state

    LaunchedEffect(canRequest, paused) {
        if (canRequest && !paused) RewardedAdManager.load(context)
    }

    val gradient = if (paused) listOf(Color(0xFF00403A), Color(0xFF0E9F8E))
    else listOf(Color(0xFF2E1065), Color(0xFF6D3FD1))

    Surface(
        shape = MaterialTheme.shapes.large,
        shadowElevation = 4.dp,
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(Modifier.background(Brush.linearGradient(gradient))) {
            AnimatedContent(targetState = paused, label = "adFree") { active ->
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .background(Color.White.copy(alpha = 0.18f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text(if (active) "✅" else "🎁", fontSize = 22.sp) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (active) "Ad-free session active" else "Go ad-free for this session",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                if (active) "No full-screen ads until you close the app 🙏"
                                else "Watch one short video to turn off full-screen ads until you close the app.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    if (!active) {
                        Spacer(Modifier.height(14.dp))
                        val activity = context as? Activity
                        when (state) {
                            RewardedAdManager.State.Ready -> Button(
                                onClick = { activity?.let { RewardedAdManager.show(it) } },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF2E1065)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("▶  Watch video & go ad-free", style = MaterialTheme.typography.labelLarge) }

                            RewardedAdManager.State.Failed -> OutlinedButton(
                                onClick = { RewardedAdManager.load(context) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Video not available right now · Retry") }

                            else -> Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("Getting the video ready…", color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Small card ads may still appear.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
    }
}
