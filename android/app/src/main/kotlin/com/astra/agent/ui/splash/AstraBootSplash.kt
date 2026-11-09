package com.astra.agent.ui.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.agent.R
import com.astra.agent.ui.theme.AstraAccentLime
import com.astra.agent.ui.theme.AstraPositive
import com.astra.agent.ui.theme.AstraTextMuted
import kotlinx.coroutines.delay

@Composable
fun AstraBootSplash(
    onEnterTerminal: () -> Unit,
    isPaired: Boolean = false,
    deviceName: String = "Android Device",
    modifier: Modifier = Modifier,
) {
    var rawProgress by remember { mutableFloatStateOf(0f) }
    var statusText by remember { mutableStateOf("CONNECTING TO SOLANA MAINNET RPC...") }

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "SplashProgressBar"
    )

    // Smooth 360-degree rotation for the circular spinner
    val infiniteTransition = rememberInfiniteTransition(label = "AstraSpinnerSpin")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SpinnerRotation"
    )

    LaunchedEffect(Unit) {
        delay(350)
        rawProgress = 0.30f
        statusText = "INDEXING DEXSCREENER & PUMP.FUN..."
        delay(400)
        rawProgress = 0.65f
        statusText = "SYNCING GMGN & RUGCHECK ORACLE..."
        delay(450)
        rawProgress = 0.90f
        statusText = "SECURING HARDWARE VAULT KEYS..."
        delay(350)
        rawProgress = 1.00f
        statusText = "ASTRA TERMINAL ONLINE"
        delay(400)
        onEnterTerminal()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable { onEnterTerminal() },
        contentAlignment = Alignment.Center
    ) {
        // 1. Cinematic Background: Space Nebula + Brand Lockup + Horizon Arc
        Image(
            painter = painterResource(R.drawable.astra_splash_portrait_bg),
            contentDescription = "ASTRA Space Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 2. Interactive Overlay with Animated Spinner and Telemetry
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Spacer reaching down past the brand subtitle
            Spacer(modifier = Modifier.weight(1.08f))

            // Animated Glowing Circular Spinner (matching reference visual)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .rotate(rotationAngle),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0x00A4E65E),
                                AstraAccentLime.copy(alpha = 0.4f),
                                AstraAccentLime,
                                Color(0xFFF0FFF0)
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 280f,
                        useCenter = false,
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Live Telemetry Status
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (rawProgress >= 1f) AstraPositive else AstraAccentLime)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = statusText,
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = if (rawProgress >= 1f) AstraPositive else AstraTextMuted,
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Precision Progress Bar (slender & elegant)
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(Color(0xFF161A22))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    AstraAccentLime.copy(alpha = 0.4f),
                                    AstraAccentLime
                                )
                            )
                        )
                )
            }

            // Bottom spacer pushing above the glowing horizon
            Spacer(modifier = Modifier.weight(0.92f))
        }
    }
}
