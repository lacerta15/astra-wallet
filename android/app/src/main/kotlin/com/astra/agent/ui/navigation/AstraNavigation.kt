package com.astra.agent.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.agent.core.i18n.AstraStrings
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.ui.theme.AstraAccentLime
import com.astra.agent.ui.theme.AstraBackground
import com.astra.agent.ui.theme.AstraBorderSubtle
import com.astra.agent.ui.theme.AstraTextMuted

enum class AstraDestination(
    val defaultTitle: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Outlined.Home),
    DISCOVER("Discover", Icons.Outlined.BarChart),
    TRADE("Trade", Icons.Outlined.SwapHoriz),
    AGENT("Agent", Icons.Outlined.SmartToy),
    WALLET("Wallet", Icons.Outlined.AccountBalanceWallet),
}

fun AstraDestination.getLocalizedTitle(strings: AstraStrings): String {
    return when (this) {
        AstraDestination.HOME -> "Home"
        AstraDestination.DISCOVER -> "Discover"
        AstraDestination.TRADE -> "Trade"
        AstraDestination.AGENT -> "Agent"
        AstraDestination.WALLET -> "Wallet"
    }
}

@Composable
fun AstraBottomBar(
    currentDestination: AstraDestination,
    onNavigate: (AstraDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAstraStrings.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AstraBackground)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = AstraBorderSubtle
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AstraDestination.values().forEach { destination ->
                val isSelected = destination == currentDestination
                val title = destination.getLocalizedTitle(strings)

                Column(
                    modifier = Modifier
                        .clickable { onNavigate(destination) }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = title,
                        tint = if (isSelected) AstraAccentLime else AstraTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = title,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) AstraAccentLime else AstraTextMuted
                    )
                }
            }
        }
    }
}

