package com.radharani.app.update

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.radharani.app.ui.theme.KrishnaBlue
import com.radharani.app.ui.theme.KrishnaBlueDeep
import com.radharani.app.ui.theme.MarigoldLight

/**
 * Bottom banner for flexible updates: shows download progress, then "Restart to update".
 * Invisible when there is nothing to show.
 */
@Composable
fun UpdateBanner(modifier: Modifier = Modifier) {
    val state = InAppUpdateManager.state
    AnimatedVisibility(
        visible = state != InAppUpdateManager.State.Idle,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 12.dp,
            color = Color.Transparent,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(
                Modifier
                    .background(Brush.linearGradient(listOf(KrishnaBlueDeep, KrishnaBlue)))
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                when (state) {
                    is InAppUpdateManager.State.Downloading -> {
                        Text("✨ Downloading the new version…", style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { state.progress },
                            color = MarigoldLight,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${(state.progress * 100).toInt()}% · you can keep using the app",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                    InAppUpdateManager.State.Downloaded -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Update ready 🎉", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(
                                "Restart to get the newest stories & features",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = { InAppUpdateManager.completeUpdate() },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = KrishnaBlueDeep)
                        ) { Text("Restart") }
                    }
                    InAppUpdateManager.State.Idle -> Unit
                }
            }
        }
    }
}
