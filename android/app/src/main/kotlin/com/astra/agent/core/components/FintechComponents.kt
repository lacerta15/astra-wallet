package com.astra.agent.core.components

import com.astra.agent.data.CandleData
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import java.util.Locale
import com.astra.agent.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.astra.agent.ui.theme.AstraAccentLime
import com.astra.agent.ui.theme.AstraBadgePurple
import com.astra.agent.ui.theme.AstraBorder
import com.astra.agent.ui.theme.AstraBorderSubtle
import com.astra.agent.ui.theme.AstraNegative
import com.astra.agent.ui.theme.AstraPositive
import com.astra.agent.ui.theme.AstraSurfaceElevated
import com.astra.agent.ui.theme.AstraSurfacePrimary
import com.astra.agent.ui.theme.AstraSurfaceSecondary
import com.astra.agent.ui.theme.AstraTextMuted
import com.astra.agent.ui.theme.AstraTextPrimary
import com.astra.agent.ui.theme.AstraTextSecondary
import com.astra.agent.ui.theme.AstraWarning

/**
 * Editorial Minimalism & Fintech Card:
 * Pure dark slate canvas, crisp 0.5dp-1dp border, disciplined corner radius, zero neon glow.
 */
@Composable
fun FintechCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    backgroundColor: Color = AstraSurfacePrimary,
    borderColor: Color = AstraBorder,
    borderWidth: Dp = 0.8.dp,
    contentPadding: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(cornerRadius))
            .padding(contentPadding)
    ) {
        content()
    }
}

/**
 * Modern Segmented Control / Filter Bar:
 * Tactile pill switcher with clear active state without loud neon.
 */
@Composable
fun FintechSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AstraSurfaceSecondary)
            .border(0.5.dp, AstraBorder, RoundedCornerShape(8.dp))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) AstraSurfaceElevated else Color.Transparent)
                    .border(
                        width = if (isSelected) 0.5.dp else 0.dp,
                        color = if (isSelected) AstraBorder else Color.Transparent,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onSelectIndex(index) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) AstraTextPrimary else AstraTextSecondary
                )
            }
        }
    }
}

/**
 * Tabular Price & Delta Badge:
 * Format price change with monospace tabular numbers and disciplined positive/negative tints.
 */
@Composable
fun PriceChangeBadge(
    changeText: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier,
    isInline: Boolean = false
) {
    val textColor = if (isPositive) AstraPositive else AstraNegative
    val bgColor = if (isInline) Color.Transparent else textColor.copy(alpha = 0.12f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = if (isInline) 0.dp else 5.dp, vertical = if (isInline) 0.dp else 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = changeText,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Primary Fintech Action Button:
 * Uses the intentional lime accent sparingly for key financial CTAs.
 */
@Composable
fun FintechPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    cornerRadius: Dp = 12.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = AstraAccentLime,
            contentColor = Color(0xFF0D0F12),
            disabledContainerColor = AstraSurfaceSecondary,
            disabledContentColor = AstraTextMuted
        )
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.2.sp
        )
    }
}

/**
 * Secondary Fintech Action Button:
 * Understated dark surface with crisp border.
 */
@Composable
fun FintechSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    cornerRadius: Dp = 12.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = AstraSurfaceElevated,
            contentColor = AstraTextPrimary,
            disabledContainerColor = AstraSurfaceSecondary.copy(alpha = 0.5f),
            disabledContentColor = AstraTextMuted
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, AstraBorder)
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Subtle Status Indicator:
 * Replaces pulsing, glowing orbs with a disciplined 6dp dot.
 */
@Composable
fun CompactStatusIndicator(
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = AstraPositive
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isActive) activeColor else AstraTextMuted)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            color = AstraTextSecondary
        )
    }
}

/**
 * Contextual ASTRA Insight Banner:
 * Looks like an intelligent, quiet assistant notification (not a marketing billboard).
 * e.g. "Two tokens in your watchlist show unusual volume activity." [Review] [Dismiss]
 */
@Composable
fun CompactAgentInsightBanner(
    title: String = "ASTRA INSIGHT",
    message: String,
    actionLabel: String = "Review",
    onActionClick: () -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AstraSurfacePrimary)
            .border(1.dp, AstraBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(AstraAccentLime)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraAccentLime,
                        letterSpacing = 0.5.sp
                    )
                }

                IconButton(
                    onClick = onDismissClick,
                    modifier = Modifier.size(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = AstraTextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = message,
                fontSize = 12.sp,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextPrimary,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Dismiss",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    color = AstraTextSecondary,
                    modifier = Modifier
                        .clickable { onDismissClick() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = actionLabel,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    color = AstraAccentLime,
                    modifier = Modifier
                        .clickable { onActionClick() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Hairline Divider
 */
@Composable
fun FintechDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 0.5.dp,
        color = AstraBorderSubtle
    )
}

/**
 * Central Token Logo & Vector Asset Resolver.
 * Maps crypto tokens to dedicated vector drawables, DexScreener/CDN URLs,
 * and high-fidelity crypto coin fallbacks so tokens never degrade to plain-text initials.
 */
object TokenLogoResolver {
    fun getLocalDrawableRes(symbol: String): Int {
        val clean = symbol.trim().removePrefix("$").uppercase(Locale.ROOT)
        return when (clean) {
            "SOL", "WSOL" -> R.drawable.ic_token_sol
            "USDC" -> R.drawable.ic_token_usdc
            "BONK" -> R.drawable.ic_token_bonk
            "WIF" -> R.drawable.ic_token_wif
            "POPCAT" -> R.drawable.ic_token_popcat
            "PENGUIN" -> R.drawable.ic_token_penguin
            "FLOAT" -> R.drawable.ic_token_float
            "FROG", "PEPE" -> R.drawable.ic_token_frog
            "BORK" -> R.drawable.ic_token_bork
            "PI" -> R.drawable.ic_token_pi
            "KURO" -> R.drawable.ic_token_kuro
            "GIGAHUG" -> R.drawable.ic_token_gigahug
            "HOPE" -> R.drawable.ic_token_hope
            "GATO" -> R.drawable.ic_token_gato
            "COGE" -> R.drawable.ic_token_coge
            "BTC", "WBTC" -> R.drawable.ic_token_btc
            "ETH", "WETH" -> R.drawable.ic_token_eth
            "JUP" -> R.drawable.ic_token_jup
            "RAY" -> R.drawable.ic_token_ray
            "MEW" -> R.drawable.ic_token_mew
            "BOME" -> R.drawable.ic_token_bome
            "TRUMP" -> R.drawable.ic_token_trump
            else -> R.drawable.ic_token_generic_crypto
        }
    }

    fun hasDedicatedDrawable(symbol: String): Boolean {
        val clean = symbol.trim().removePrefix("$").uppercase(Locale.ROOT)
        return clean in setOf(
            "SOL", "WSOL", "USDC", "BONK", "WIF", "POPCAT", "PENGUIN",
            "FLOAT", "FROG", "PEPE", "BORK", "PI", "KURO", "GIGAHUG",
            "HOPE", "GATO", "COGE", "BTC", "WBTC", "ETH", "WETH", "JUP", "RAY", "MEW", "BOME", "TRUMP"
        )
    }

    fun resolveRemoteUrl(symbol: String, mint: String? = null, rawUrl: String? = null): String {
        if (!rawUrl.isNullOrBlank() && (rawUrl.startsWith("http://") || rawUrl.startsWith("https://"))) {
            return rawUrl
        }
        val clean = symbol.trim().removePrefix("$").uppercase(Locale.ROOT)
        return when (clean) {
            "SOL", "WSOL" -> "https://raw.githubusercontent.com/solana-labs/token-list/main/assets/mainnet/So11111111111111111111111111111111111111112/logo.png"
            "USDC" -> "https://raw.githubusercontent.com/solana-labs/token-list/main/assets/mainnet/EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v/logo.png"
            "BONK" -> "https://dd.dexscreener.com/ds-data/tokens/solana/DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263.png"
            "WIF" -> "https://dd.dexscreener.com/ds-data/tokens/solana/EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm.png"
            "POPCAT" -> "https://dd.dexscreener.com/ds-data/tokens/solana/7GCihgDB8fe6KNjn2MYtkzZcRjQy3t9GHdC8uHYmW2hr.png"
            "MEW" -> "https://dd.dexscreener.com/ds-data/tokens/solana/MEW1gQWJ3nEXg2qgERiKu7FAFj79PHvQVREQUzScPP5.png"
            "BOME" -> "https://dd.dexscreener.com/ds-data/tokens/solana/ukHH6c7mMyiWCf1b9pnWe25TSpkDDt3H5pQZgZ74J82.png"
            "PENGUIN" -> "https://dd.dexscreener.com/ds-data/tokens/solana/2zMMhcVQEXDtdE6vsFS7S7D5oUodfJHE8vd1gnBouauv.png"
            "FLOAT" -> "https://dd.dexscreener.com/ds-data/tokens/solana/Hy4iuJwuo9hAUMgMsNpFXANvKSnGmFFqcjBZuiCFpJCP.png"
            "FROG" -> "https://dd.dexscreener.com/ds-data/tokens/solana/2b1kV6DkPAnxd5ixfnxCpjxmKwqjjaYmCZfHsFu24GXo.png"
            else -> if (!mint.isNullOrBlank()) "https://dd.dexscreener.com/ds-data/tokens/solana/$mint.png" else ""
        }
    }
}

/**
 * Real Token Symbol / Logo with vector-based crypto graphics fallback.
 * Guarantees that every token renders a crisp visual icon, NEVER plain-text initials.
 */
@Composable
fun TokenLogoImage(
    imageUrl: String?,
    symbol: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    fallbackTextColor: Color = AstraAccentLime
) {
    val cleanSymbol = symbol.trim().removePrefix("$")
    val localRes = TokenLogoResolver.getLocalDrawableRes(cleanSymbol)
    val resolvedUrl = if (!imageUrl.isNullOrBlank()) imageUrl else TokenLogoResolver.resolveRemoteUrl(cleanSymbol)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(AstraSurfaceSecondary)
            .border(0.5.dp, AstraBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!resolvedUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(resolvedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = cleanSymbol,
                contentScale = ContentScale.Crop,
                loading = {
                    Image(
                        painter = painterResource(localRes),
                        contentDescription = cleanSymbol,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                },
                error = {
                    Image(
                        painter = painterResource(localRes),
                        contentDescription = cleanSymbol,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Image(
                painter = painterResource(localRes),
                contentDescription = cleanSymbol,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

// ============================================================================
// UI Design Sheet v1.0 Specific Components
// ============================================================================

enum class FintechBadgeType {
    LIVE,
    ALERT,
    HIGH_RISK,
    NEW,
    EMBEDDED
}

/**
 * Component Library: Badges & Tags (Live, Alert, High Risk, New, Embedded)
 */
@Composable
fun FintechBadge(
    type: FintechBadgeType,
    customText: String? = null,
    modifier: Modifier = Modifier
) {
    val (label, dotColor, textColor, icon) = when (type) {
        FintechBadgeType.LIVE -> Quad(
            first = customText ?: "Live",
            second = AstraPositive,
            third = AstraTextPrimary,
            fourth = null
        )
        FintechBadgeType.ALERT -> Quad(
            first = customText ?: "Alert",
            second = AstraWarning,
            third = AstraWarning,
            fourth = Icons.Default.Warning
        )
        FintechBadgeType.HIGH_RISK -> Quad(
            first = customText ?: "High Risk",
            second = AstraNegative,
            third = AstraNegative,
            fourth = null
        )
        FintechBadgeType.NEW -> Quad(
            first = customText ?: "New",
            second = AstraBadgePurple,
            third = AstraBadgePurple,
            fourth = Icons.Default.Bolt
        )
        FintechBadgeType.EMBEDDED -> Quad(
            first = customText ?: "Embedded",
            second = AstraPositive,
            third = AstraPositive,
            fourth = null
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(AstraSurfaceSecondary)
            .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = dotColor,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                fontSize = 10.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                color = textColor
            )
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

/**
 * Portfolio Sparkline Chart:
 * Smooth neon lime Bezier curve with subtle vertical fill gradient and highlighted end point.
 */
@Composable
fun PortfolioSparklineChart(
    modifier: Modifier = Modifier,
    points: List<Float> = listOf(35f, 48f, 42f, 65f, 54f, 78f, 70f, 88f, 82f, 96f),
    lineColor: Color = AstraAccentLime
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(65.dp)
    ) {
        if (points.size < 2) return@Canvas

        val w = size.width
        val h = size.height
        val minVal = (points.minOrNull() ?: 0f) - 5f
        val maxVal = (points.maxOrNull() ?: 100f) + 5f
        val range = (maxVal - minVal).coerceAtLeast(1f)

        val stepX = w / (points.size - 1)
        val coords = points.mapIndexed { idx, v ->
            val normY = 1f - ((v - minVal) / range)
            Offset(idx * stepX, normY * (h * 0.75f) + (h * 0.12f))
        }

        // 1. Build smooth cubic bezier curve
        val strokePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.size - 1) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }

        // 2. Build fill gradient path beneath curve
        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        // Draw fill gradient
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.22f),
                    lineColor.copy(alpha = 0.04f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = h
            )
        )

        // Draw main stroke
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw highlighted point marker at the latest value
        val lastPoint = coords.last()
        drawCircle(
            color = lineColor.copy(alpha = 0.35f),
            radius = 6.dp.toPx(),
            center = lastPoint
        )
        drawCircle(
            color = lineColor,
            radius = 3.dp.toPx(),
            center = lastPoint
        )
    }
}

/**
 * Interactive Candlestick Chart:
 * Authentic green & red candles, wicks, volume histogram, and price gridlines.
 * Dynamically binds to real DEX OHLCV data with real price scale labels.
 */
@Composable
fun CandlestickChart(
    candles: List<CandleData> = emptyList(),
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(135.dp)
    ) {
        if (isLoading && candles.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = AstraAccentLime
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Memuat Candlestick Live DEX...",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AstraTextMuted
                    )
                }
            }
        } else if (candles.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Menunggu data candlestick dari liquidity pool...",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
            }
        } else {
            val minRaw = candles.minOfOrNull { it.low } ?: 0f
            val maxRaw = candles.maxOfOrNull { it.high } ?: 1f

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 58.dp)
            ) {
                val w = size.width
                val h = size.height

                val chartHeight = h * 0.72f
                val volumeTop = chartHeight + 10f
                val volumeHeight = h - volumeTop

                val padding = if (maxRaw > minRaw) (maxRaw - minRaw) * 0.12f else maxRaw * 0.05f
                val minPrice = minRaw - padding
                val maxPrice = maxRaw + padding
                val priceRange = if (maxPrice > minPrice) maxPrice - minPrice else 1f

                val maxVol = candles.maxOfOrNull { it.volume } ?: 1f
                val safeMaxVol = if (maxVol > 0) maxVol else 1f

                val candleCount = maxOf(candles.size, 1)
                val candleSpacing = w / candleCount
                val candleBodyWidth = (candleSpacing * 0.55f).coerceAtLeast(3f)

                // Draw horizontal grid lines
                for (i in 1..3) {
                    val gridY = (chartHeight / 4) * i
                    drawLine(
                        color = Color(0xFF1E232B),
                        start = Offset(0f, gridY),
                        end = Offset(w, gridY),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }

                // Draw candlesticks & volume bars
                candles.forEachIndexed { i, c ->
                    val centerX = i * candleSpacing + (candleSpacing / 2f)
                    val isBullish = c.close >= c.open
                    val candleColor = if (isBullish) AstraPositive else AstraNegative

                    val openY = chartHeight - ((c.open - minPrice) / priceRange) * chartHeight
                    val closeY = chartHeight - ((c.close - minPrice) / priceRange) * chartHeight
                    val highY = chartHeight - ((c.high - minPrice) / priceRange) * chartHeight
                    val lowY = chartHeight - ((c.low - minPrice) / priceRange) * chartHeight

                    // Wick
                    drawLine(
                        color = candleColor,
                        start = Offset(centerX, highY),
                        end = Offset(centerX, lowY),
                        strokeWidth = 1.2.dp.toPx()
                    )

                    // Body
                    val topBody = minOf(openY, closeY)
                    val bodyHeight = maxOf(kotlin.math.abs(closeY - openY), 2.5f)
                    drawRect(
                        color = candleColor,
                        topLeft = Offset(centerX - candleBodyWidth / 2f, topBody),
                        size = Size(candleBodyWidth, bodyHeight)
                    )

                    // Volume bar
                    val normVol = (c.volume / safeMaxVol).coerceIn(0.08f, 1.0f)
                    val barH = normVol * volumeHeight
                    drawRect(
                        color = candleColor.copy(alpha = 0.35f),
                        topLeft = Offset(centerX - candleBodyWidth / 2f, h - barH),
                        size = Size(candleBodyWidth, barH)
                    )
                }
            }

            // Right Price Axis Labels
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                fun fmt(p: Float): String = when {
                    p >= 1000f -> String.format(java.util.Locale.US, "$%,.0f", p)
                    p >= 1f -> String.format(java.util.Locale.US, "$%.2f", p)
                    p >= 0.001f -> String.format(java.util.Locale.US, "$%.4f", p)
                    p > 0f -> String.format(java.util.Locale.US, "$%.7f", p)
                    else -> "$0.00"
                }

                Text(
                    text = fmt(maxRaw),
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraPositive
                )
                Text(
                    text = fmt((maxRaw + minRaw) / 2f),
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
                Text(
                    text = fmt(minRaw),
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraNegative
                )
            }
        }
    }
}

/**
 * 4 Quick Action Tile (Kirim, Terima, Swap, Trade/Kelola)
 */
@Composable
fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AstraSurfacePrimary)
            .border(0.8.dp, AstraBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isAccent) AstraAccentLime else AstraTextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                color = AstraTextPrimary
            )
        }
    }
}

/**
 * ASTRA Day-by-Day Financial History & PnL Tracking Card.
 * Allows users to track daily profit/loss, win rate, and realized/unrealized gains.
 */
@Composable
fun DayByDayPnlCard(
    overview: com.astra.agent.data.WalletPnlOverview,
    modifier: Modifier = Modifier
) {
    FintechCard(
        backgroundColor = AstraSurfacePrimary,
        borderColor = AstraBorder,
        contentPadding = 14.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "FINANCIAL PERFORMANCE",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraAccentLime,
                        letterSpacing = 0.8.sp
                    )
                }

                FintechBadge(
                    type = FintechBadgeType.LIVE,
                    customText = "ASTRA PnL"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Core Financial Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Net PnL Tile
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text(
                            text = "Net Profit (7D)",
                            fontSize = 10.sp,
                            color = AstraTextMuted,
                            fontFamily = FontFamily.SansSerif
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        val netSign = if (overview.netPnlUsd >= 0) "+" else "-"
                        val netColor = if (overview.netPnlUsd >= 0) AstraPositive else AstraNegative
                        Text(
                            text = String.format(java.util.Locale.US, "%s$%,.2f", netSign, kotlin.math.abs(overview.netPnlUsd)),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = netColor
                        )
                        val netPctSign = if (overview.netPnlPct >= 0) "+" else "-"
                        Text(
                            text = String.format(java.util.Locale.US, "%s%.1f%% Total", netPctSign, kotlin.math.abs(overview.netPnlPct)),
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = netColor
                        )
                    }
                }

                // Win Rate Tile
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text(
                            text = "Win Rate",
                            fontSize = 10.sp,
                            color = AstraTextMuted,
                            fontFamily = FontFamily.SansSerif
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%.1f%%", overview.winRatePct),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = AstraAccentLime
                        )
                        Text(
                            text = "${overview.winningTradesCount}/${overview.totalTradesCount} Won",
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sub-metrics: Realized vs Unrealized
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Realized PnL
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Realized Gain", fontSize = 10.sp, color = AstraTextMuted)
                            val rSign = if (overview.totalRealizedPnlUsd >= 0) "+" else "-"
                            val rColor = if (overview.totalRealizedPnlUsd >= 0) AstraPositive else AstraNegative
                            Text(
                                text = String.format(java.util.Locale.US, "%s$%,.2f", rSign, kotlin.math.abs(overview.totalRealizedPnlUsd)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                color = rColor
                            )
                        }
                    }
                }

                // Unrealized PnL
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Floating PnL", fontSize = 10.sp, color = AstraTextMuted)
                            val uSign = if (overview.totalUnrealizedPnlUsd >= 0) "+" else "-"
                            val uColor = if (overview.totalUnrealizedPnlUsd >= 0) AstraPositive else AstraNegative
                            Text(
                                text = String.format(java.util.Locale.US, "%s$%,.2f", uSign, kotlin.math.abs(overview.totalUnrealizedPnlUsd)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                color = uColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            FintechDivider()
            Spacer(modifier = Modifier.height(10.dp))

            // Day-by-Day Breakdown Sub-header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAY-BY-DAY BREAKDOWN",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTextSecondary
                )
                Text(
                    text = "Past 7 Days",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Day-by-Day rows
            overview.dailyHistory.forEachIndexed { idx, day ->
                val pnlColor = if (day.isProfit) AstraPositive else AstraNegative
                val pnlSign = if (day.isProfit) "+" else "-"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = day.dayLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = AstraTextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AstraSurfaceSecondary)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${day.tradesCount} trades",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = AstraTextMuted
                                )
                            }
                        }
                        Text(
                            text = "${day.topToken} • $${String.format(java.util.Locale.US, "%,.0f", day.volumeUsd)} Vol",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextMuted
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = String.format(java.util.Locale.US, "%s$%,.2f", pnlSign, kotlin.math.abs(day.netPnlUsd)),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = pnlColor
                        )
                        Text(
                            text = String.format(java.util.Locale.US, "%s%.2f%%", pnlSign, kotlin.math.abs(day.pnlPct)),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = pnlColor
                        )
                    }
                }

                if (idx < overview.dailyHistory.size - 1) {
                    FintechDivider(modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}

/**
 * Token Position & PnL Breakdown Card (for Trade Terminal & Token Detail)
 * Displays Average Buy Price, Average Sell Price, Realized PnL, and Unrealized PnL.
 */
@Composable
fun TokenPositionPnlCard(
    summary: com.astra.agent.data.TokenPnlSummary,
    modifier: Modifier = Modifier
) {
    FintechCard(
        backgroundColor = AstraSurfacePrimary,
        borderColor = AstraBorder,
        contentPadding = 12.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "YOUR POSITION & PnL",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraAccentLime,
                    letterSpacing = 0.5.sp
                )

                val pnlSign = if (summary.totalPnlUsd >= 0) "+" else "-"
                val pnlColor = if (summary.totalPnlUsd >= 0) AstraPositive else AstraNegative

                Text(
                    text = String.format(java.util.Locale.US, "Total %s$%,.2f", pnlSign, kotlin.math.abs(summary.totalPnlUsd)),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = pnlColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 1: Average Buy vs Average Sell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text("Average Buy", fontSize = 9.5.sp, color = AstraTextMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        val avgBuyStr = if (summary.avgBuyPrice < 0.001) {
                            String.format(java.util.Locale.US, "$%.8f", summary.avgBuyPrice)
                        } else {
                            String.format(java.util.Locale.US, "$%,.4f", summary.avgBuyPrice)
                        }
                        Text(
                            text = avgBuyStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text("Average Sell", fontSize = 9.5.sp, color = AstraTextMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        val avgSellStr = if (summary.avgSellPrice <= 0.0) {
                            "Belum Jual"
                        } else if (summary.avgSellPrice < 0.001) {
                            String.format(java.util.Locale.US, "$%.8f", summary.avgSellPrice)
                        } else {
                            String.format(java.util.Locale.US, "$%,.4f", summary.avgSellPrice)
                        }
                        Text(
                            text = avgSellStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            color = if (summary.avgSellPrice > 0) AstraTextPrimary else AstraTextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Unrealized PnL vs Realized PnL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text("Unrealized PnL", fontSize = 9.5.sp, color = AstraTextMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        val uSign = if (summary.unrealizedPnlUsd >= 0) "+" else "-"
                        val uColor = if (summary.unrealizedPnlUsd >= 0) AstraPositive else AstraNegative
                        val uPctSign = if (summary.unrealizedPnlPct >= 0) "+" else "-"
                        Text(
                            text = String.format(java.util.Locale.US, "%s$%,.2f (%s%.1f%%)", uSign, kotlin.math.abs(summary.unrealizedPnlUsd), uPctSign, kotlin.math.abs(summary.unrealizedPnlPct)),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = uColor
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstraSurfaceSecondary)
                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text("Realized PnL", fontSize = 9.5.sp, color = AstraTextMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        val rSign = if (summary.realizedPnlUsd >= 0) "+" else "-"
                        val rColor = if (summary.realizedPnlUsd >= 0) AstraPositive else AstraNegative
                        Text(
                            text = String.format(java.util.Locale.US, "%s$%,.2f", rSign, kotlin.math.abs(summary.realizedPnlUsd)),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = rColor
                        )
                    }
                }
            }
        }
    }
}

