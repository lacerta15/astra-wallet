package com.astra.agent.ui.security

import android.app.Activity
import com.astra.agent.device.security.AstraBiometricAuthManager
import com.astra.agent.device.security.AstraClipboardManager
import com.astra.agent.device.security.BiometricAuthResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.astra.agent.core.components.CompactStatusIndicator
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechDivider
import com.astra.agent.core.i18n.AppLanguage
import com.astra.agent.core.i18n.LanguageManager
import com.astra.agent.core.i18n.LocalAstraLanguage
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.device.permissions.PermissionManager
import com.astra.agent.device.wallet.AstraWalletManager
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.ui.theme.AstraAccentLime
import com.astra.agent.ui.theme.AstraBackground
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

@Composable
fun SecurityCenterScreen(
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val strings = LocalAstraStrings.current
    val currentLang = LocalAstraLanguage.current
    var showRiskConfigModal by remember { mutableStateOf(false) }
    var showExportModal by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshStatus(context)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = strings.securityTitle,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraAccentLime,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = strings.securitySubtitle,
                    fontSize = 12.sp,
                    color = AstraTextMuted
                )
            }
        }

        // 2. Language Configuration Card (EN / ZH / ID)
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.languageConfigTitle,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = AstraAccentLime,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.languageConfigSubtitle,
                                fontSize = 11.sp,
                                color = AstraTextSecondary
                            )
                        }
                    }

                    FintechDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.values().forEach { lang ->
                            val isSelected = currentLang == lang
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) AstraSurfaceElevated else AstraSurfaceSecondary)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.5.dp,
                                        color = if (isSelected) AstraAccentLime else AstraBorderSubtle,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { LanguageManager.setLanguage(context, lang) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = lang.flag,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = lang.nativeName,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) AstraAccentLime else AstraTextPrimary
                                    )
                                    Text(
                                        text = lang.code.uppercase(),
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isSelected) AstraAccentLime.copy(alpha = 0.8f) else AstraTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Emergency Kill Switch Card
        item {
            FintechCard(
                backgroundColor = if (state.isKillSwitchEngaged) AstraNegative.copy(alpha = 0.12f) else AstraSurfacePrimary,
                borderColor = if (state.isKillSwitchEngaged) AstraNegative else AstraBorder,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "Kill Switch",
                                tint = if (state.isKillSwitchEngaged) AstraNegative else AstraTextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.emergencyKillSwitch,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (state.isKillSwitchEngaged) AstraNegative else AstraTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (state.isKillSwitchEngaged) strings.killSwitchFrozenDesc
                            else strings.killSwitchNormalDesc,
                            fontSize = 11.sp,
                            color = AstraTextSecondary,
                            lineHeight = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Switch(
                        checked = state.isKillSwitchEngaged,
                        onCheckedChange = { viewModel.toggleKillSwitch(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AstraNegative,
                            uncheckedThumbColor = AstraTextMuted,
                            uncheckedTrackColor = AstraSurfaceSecondary
                        )
                    )
                }
            }
        }

        // 3. Financial Risk Limits & Caps
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.financialLimits,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextSecondary,
                            letterSpacing = 0.5.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AstraSurfaceElevated)
                                .border(0.5.dp, AstraBorder, RoundedCornerShape(4.dp))
                                .clickable { showRiskConfigModal = true }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Config",
                                tint = AstraAccentLime,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.btnConfig,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = AstraAccentLime
                            )
                        }
                    }

                    FintechDivider()

                    val solPrice = 182.50
                    val singleSol = state.maxPerTradeSol
                    val dailySol = state.dailyLimitSol
                    val slippageBps = state.maxSlippageBps
                    val bioSol = state.biometricThresholdSol

                    RiskParameterRow(
                        label = strings.singleOrderLimit,
                        value = "${String.format(Locale.US, "%.2f", singleSol)} SOL (\$${String.format(Locale.US, "%.2f", singleSol * solPrice)} USD)",
                        onClick = { showRiskConfigModal = true }
                    )
                    RiskParameterRow(
                        label = strings.dailyCumulativeCap,
                        value = "${String.format(Locale.US, "%.2f", dailySol)} SOL (\$${String.format(Locale.US, "%.2f", dailySol * solPrice)} USD)",
                        onClick = { showRiskConfigModal = true }
                    )
                    RiskParameterRow(
                        label = strings.maxSlippageCeiling,
                        value = "${String.format(Locale.US, "%.2f", slippageBps / 100.0)}% ($slippageBps bps)",
                        onClick = { showRiskConfigModal = true }
                    )
                    RiskParameterRow(
                        label = strings.biometricAuthRequired,
                        value = "${strings.biometricRequiredPrefix} > ${String.format(Locale.US, "%.2f", bioSol)} SOL",
                        onClick = { showRiskConfigModal = true }
                    )
                }
            }
        }

        // 4. Connected Wallets & Hardware Vault
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.connectedWallets,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextSecondary,
                        letterSpacing = 0.5.sp
                    )

                    FintechDivider()

                    val activeWallet = remember { AstraWalletManager.getActiveWalletAddress(context) }
                    val shortAddr = if (activeWallet.length >= 8) "${activeWallet.take(4)}...${activeWallet.takeLast(4)}" else activeWallet

                    WalletEnclaveRow(
                        title = "ASTRA Embedded Vault",
                        subtitle = strings.embeddedVaultSubtitle,
                        address = shortAddr,
                        isActive = true,
                        statusActiveText = strings.statusActive,
                        statusStandbyText = strings.statusStandby,
                        showExportBadge = true,
                        onClick = { showExportModal = true }
                    )
                    WalletEnclaveRow(
                        title = "Phantom Mobile",
                        subtitle = strings.mobileWalletSubtitle,
                        address = "9xLp...2mQz",
                        isActive = false,
                        statusActiveText = strings.statusActive,
                        statusStandbyText = strings.statusStandby
                    )
                    WalletEnclaveRow(
                        title = "Solflare Cold Vault",
                        subtitle = strings.solflareWatcherSubtitle,
                        address = strings.statusDisconnected,
                        isActive = false,
                        statusActiveText = strings.statusActive,
                        statusStandbyText = strings.statusStandby
                    )
                }
            }
        }

        // 5. Section G - Trading Automation Rules
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.automationRules,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextSecondary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "2 ${strings.activeCountSuffix}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraAccentLime
                        )
                    }

                    FintechDivider()

                    AutomationRuleRow(
                        ruleName = strings.rule1Name,
                        condition = strings.rule1Condition,
                        action = strings.rule1Action,
                        mode = strings.manualApproval,
                        status = strings.statusArmed,
                        triggerPrefix = strings.triggerPrefix,
                        actionPrefix = strings.actionPrefix,
                        modePrefix = strings.modePrefix
                    )

                    FintechDivider()

                    AutomationRuleRow(
                        ruleName = strings.rule2Name,
                        condition = strings.rule2Condition,
                        action = strings.rule2Action,
                        mode = strings.autonomousMonitor,
                        status = strings.statusScanning,
                        triggerPrefix = strings.triggerPrefix,
                        actionPrefix = strings.actionPrefix,
                        modePrefix = strings.modePrefix
                    )
                }
            }
        }

        // 6. Android Device Permissions
        item {
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.osPermissions,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextSecondary,
                        letterSpacing = 0.5.sp
                    )

                    FintechDivider()

                    PermissionRow(
                        title = strings.accessibilityServiceTitle,
                        desc = strings.accessibilityServiceDesc,
                        isGranted = state.isAccessibilityActive,
                        activeText = strings.statusActive,
                        enableText = strings.btnEnable,
                        onOpen = { PermissionManager.openAccessibilitySettings(context) }
                    )

                    PermissionRow(
                        title = strings.notificationListenerTitle,
                        desc = strings.notificationListenerDesc,
                        isGranted = state.isNotificationActive,
                        activeText = strings.statusActive,
                        enableText = strings.btnEnable,
                        onOpen = { PermissionManager.openNotificationListenerSettings(context) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showRiskConfigModal) {
        RiskLimitsConfigModal(
            currentSingleOrderSol = state.maxPerTradeSol,
            currentDailyLimitSol = state.dailyLimitSol,
            currentSlippageBps = state.maxSlippageBps,
            currentBiometricThresholdSol = state.biometricThresholdSol,
            onSave = { singleOrder, dailyLimit, slippageBps, biometricThreshold ->
                viewModel.updateRiskLimits(
                    context = context,
                    maxPerTradeSol = singleOrder,
                    dailyLimitSol = dailyLimit,
                    maxSlippageBps = slippageBps,
                    biometricThresholdSol = biometricThreshold
                )
            },
            onDismiss = { showRiskConfigModal = false }
        )
    }

    if (showExportModal) {
        ExportWalletModal(
            onDismiss = { showExportModal = false }
        )
    }
}

// ============================================================================
// Subcomponents
// ============================================================================

@Composable
private fun RiskParameterRow(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = AstraTextSecondary)
        Text(value, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
    }
}

@Composable
private fun WalletEnclaveRow(
    title: String,
    subtitle: String,
    address: String,
    isActive: Boolean,
    statusActiveText: String = "Active",
    statusStandbyText: String = "Standby",
    showExportBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
            Text(subtitle, fontSize = 10.sp, color = AstraTextMuted)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(address, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = if (isActive) AstraAccentLime else AstraTextMuted)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (showExportBadge) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(AstraAccentLime.copy(alpha = 0.15f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text("BACKUP / EXPORT", fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = AstraAccentLime)
                    }
                }
                Text(if (isActive) statusActiveText else statusStandbyText, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = if (isActive) AstraPositive else AstraTextMuted)
            }
        }
    }
}

@Composable
private fun ExportWalletModal(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Phrase, 1 = Private Key
    val mnemonic = remember { AstraWalletManager.getWalletMnemonic(context) ?: "shield orbit quantum solana matrix falcon beacon galaxy pulse crypto summit timber" }
    val words = remember(mnemonic) { mnemonic.split(" ") }
    val privateKey = remember { AstraWalletManager.getWalletPrivateKeyBase58(context) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    var isBiometricVerified by remember { mutableStateOf(!AstraBiometricAuthManager.isBiometricAvailable(context)) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val activity = context as? Activity
        if (activity != null && AstraBiometricAuthManager.isBiometricAvailable(activity)) {
            AstraBiometricAuthManager.authenticate(
                activity = activity,
                title = "Autentikasi Dompet ASTRA",
                subtitle = "Verifikasi biometrik diperlukan untuk membuka kunci rahasia"
            ) { result ->
                when (result) {
                    is BiometricAuthResult.Success -> {
                        isBiometricVerified = true
                    }
                    is BiometricAuthResult.Cancelled -> {
                        onDismiss()
                    }
                    is BiometricAuthResult.Error -> {
                        authError = result.message
                    }
                    is BiometricAuthResult.NotAvailable -> {
                        isBiometricVerified = true
                    }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AstraSurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = AstraAccentLime, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("CADANGKAN / EXPORT DOMPET", fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = AstraTextPrimary)
            }
        },
        text = {
            if (!isBiometricVerified) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = AstraAccentLime, modifier = Modifier.size(36.dp))
                    Text(
                        text = "Verifikasi Biometrik Diperlukan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    Text(
                        text = authError ?: "Pindai sidik jari atau masukkan PIN perangkat Anda untuk melihat kunci privat.",
                        fontSize = 11.sp,
                        color = if (authError != null) AstraNegative else AstraTextMuted,
                        lineHeight = 15.sp
                    )
                    val activity = context as? Activity
                    if (activity != null) {
                        FintechSecondaryButton(
                            text = "ULANGI VERIFIKASI",
                            onClick = {
                                AstraBiometricAuthManager.authenticate(
                                    activity = activity,
                                    title = "Autentikasi Dompet ASTRA",
                                    subtitle = "Verifikasi biometrik diperlukan untuk membuka kunci rahasia"
                                ) { result ->
                                    if (result is BiometricAuthResult.Success) {
                                        isBiometricVerified = true
                                    } else if (result is BiometricAuthResult.Error) {
                                        authError = result.message
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Caution banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(AstraNegative.copy(alpha = 0.12f))
                            .border(1.dp, AstraNegative.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = AstraNegative, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PERINGATAN: Jangan pernah membagikan Frasa Pemulihan atau Private Key kepada siapa pun!",
                                fontSize = 10.sp,
                                color = AstraTextPrimary,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    // Tab Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(AstraSurfaceSecondary)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("12 Frasa Kata", "Private Key (Base58)").forEachIndexed { idx, label ->
                            val isSel = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSel) AstraSurfaceElevated else Color.Transparent)
                                    .border(if (isSel) 0.5.dp else 0.dp, if (isSel) AstraAccentLime else Color.Transparent, RoundedCornerShape(4.dp))
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) AstraAccentLime else AstraTextSecondary
                                )
                            }
                        }
                    }

                    if (selectedTab == 0) {
                        // 12 Words Grid
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (row in 0 until 4) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (col in 0 until 3) {
                                        val idx = row * 3 + col
                                        if (idx < words.size) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(AstraSurfaceSecondary)
                                                    .border(0.5.dp, AstraBorder, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${idx + 1}. ${words[idx]}",
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = AstraTextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        FintechSecondaryButton(
                            text = if (copiedNotice == "phrase") "Disalin (Auto-clear 60s)" else "SALIN 12 KATA",
                            onClick = {
                                AstraClipboardManager.copySensitiveText(
                                    context = context,
                                    label = "ASTRA Mnemonic Phrase",
                                    text = mnemonic,
                                    autoClearSeconds = 60,
                                    onCopied = { copiedNotice = "phrase" }
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // Private Key Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(AstraSurfaceSecondary)
                                .border(0.5.dp, AstraBorder, RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = privateKey,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraAccentLime,
                                lineHeight = 14.sp
                            )
                        }

                        FintechSecondaryButton(
                            text = if (copiedNotice == "pk") "Disalin (Auto-clear 60s)" else "SALIN PRIVATE KEY",
                            onClick = {
                                AstraClipboardManager.copySensitiveText(
                                    context = context,
                                    label = "ASTRA Private Key",
                                    text = privateKey,
                                    autoClearSeconds = 60,
                                    onCopied = { copiedNotice = "pk" }
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            FintechPrimaryButton(
                text = "TUTUP",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

@Composable
private fun AutomationRuleRow(
    ruleName: String,
    condition: String,
    action: String,
    mode: String,
    status: String,
    triggerPrefix: String = "Trigger: ",
    actionPrefix: String = "Action: ",
    modePrefix: String = "Mode: "
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(ruleName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
            Text(status, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = AstraAccentLime)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text("$triggerPrefix$condition", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AstraTextSecondary)
        Text("$actionPrefix$action • $modePrefix$mode", fontSize = 10.sp, color = AstraTextMuted)
    }
}

@Composable
private fun PermissionRow(
    title: String,
    desc: String,
    isGranted: Boolean,
    activeText: String = "Active",
    enableText: String = "Enable",
    onOpen: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
            Text(desc, fontSize = 10.sp, color = AstraTextMuted, lineHeight = 14.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        TextButton(onClick = onOpen) {
            Text(
                text = if (isGranted) activeText else enableText,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (isGranted) AstraPositive else AstraAccentLime
            )
        }
    }
}

// ============================================================================
// Section: Risk Limits Config Modal
// ============================================================================

@Composable
private fun RiskLimitsConfigModal(
    currentSingleOrderSol: Double,
    currentDailyLimitSol: Double,
    currentSlippageBps: Int,
    currentBiometricThresholdSol: Double,
    onSave: (singleOrder: Double, dailyLimit: Double, slippageBps: Int, biometricThreshold: Double) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAstraStrings.current
    var singleOrderInput by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentSingleOrderSol)) }
    var dailyLimitInput by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentDailyLimitSol)) }
    var selectedSlippageBps by remember { mutableIntStateOf(currentSlippageBps) }
    var biometricInput by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentBiometricThresholdSol)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = AstraAccentLime,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.configRiskLimitsTitle,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.configRiskLimitsSubtitle,
                    fontSize = 10.sp,
                    color = AstraTextMuted,
                    lineHeight = 14.sp
                )

                FintechDivider()

                // Field 1: Single Order Max Size
                Column {
                    Text(strings.singleOrderLimit, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = singleOrderInput,
                        onValueChange = { singleOrderInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        trailingIcon = { Text("SOL", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AstraAccentLime, modifier = Modifier.padding(end = 8.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AstraAccentLime,
                            unfocusedBorderColor = AstraBorder,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(0.5, 1.0, 2.0, 5.0).forEach { amt ->
                            val isSel = singleOrderInput.toDoubleOrNull() == amt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSel) AstraSurfaceElevated else AstraSurfaceSecondary)
                                    .border(if (isSel) 1.dp else 0.5.dp, if (isSel) AstraAccentLime else AstraBorder, RoundedCornerShape(4.dp))
                                    .clickable { singleOrderInput = String.format(Locale.US, "%.2f", amt) }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$amt", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = if (isSel) AstraAccentLime else AstraTextSecondary)
                            }
                        }
                    }
                }

                // Field 2: 24h Cumulative Cap
                Column {
                    Text(strings.dailyCumulativeCap, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = dailyLimitInput,
                        onValueChange = { dailyLimitInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        trailingIcon = { Text("SOL", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AstraAccentLime, modifier = Modifier.padding(end = 8.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AstraAccentLime,
                            unfocusedBorderColor = AstraBorder,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(2.0, 5.0, 10.0, 20.0).forEach { amt ->
                            val isSel = dailyLimitInput.toDoubleOrNull() == amt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSel) AstraSurfaceElevated else AstraSurfaceSecondary)
                                    .border(if (isSel) 1.dp else 0.5.dp, if (isSel) AstraAccentLime else AstraBorder, RoundedCornerShape(4.dp))
                                    .clickable { dailyLimitInput = String.format(Locale.US, "%.2f", amt) }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${amt.toInt()} SOL", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = if (isSel) AstraAccentLime else AstraTextSecondary)
                            }
                        }
                    }
                }

                // Field 3: Max Slippage Ceiling
                Column {
                    Text(strings.maxSlippageCeiling, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("1.0%" to 100, "2.0%" to 200, "3.0%" to 300, "5.0%" to 500).forEach { (lbl, bps) ->
                            val isSel = selectedSlippageBps == bps
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSel) AstraSurfaceElevated else AstraSurfaceSecondary)
                                    .border(if (isSel) 1.dp else 0.5.dp, if (isSel) AstraAccentLime else AstraBorder, RoundedCornerShape(4.dp))
                                    .clickable { selectedSlippageBps = bps }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = if (isSel) AstraAccentLime else AstraTextSecondary)
                            }
                        }
                    }
                }

                // Field 4: Biometric/PIN Re-auth Threshold
                Column {
                    Text(strings.biometricAuthRequired, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AstraTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = biometricInput,
                        onValueChange = { biometricInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        trailingIcon = { Text("SOL", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AstraAccentLime, modifier = Modifier.padding(end = 8.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AstraAccentLime,
                            unfocusedBorderColor = AstraBorder,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(0.1, 0.5, 1.0, 2.0).forEach { amt ->
                            val isSel = biometricInput.toDoubleOrNull() == amt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSel) AstraSurfaceElevated else AstraSurfaceSecondary)
                                    .border(if (isSel) 1.dp else 0.5.dp, if (isSel) AstraAccentLime else AstraBorder, RoundedCornerShape(4.dp))
                                    .clickable { biometricInput = String.format(Locale.US, "%.2f", amt) }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$amt", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = if (isSel) AstraAccentLime else AstraTextSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            FintechPrimaryButton(
                text = strings.saveChanges,
                onClick = {
                    val singleSol = singleOrderInput.toDoubleOrNull() ?: currentSingleOrderSol
                    val dailySol = dailyLimitInput.toDoubleOrNull() ?: currentDailyLimitSol
                    val bioSol = biometricInput.toDoubleOrNull() ?: currentBiometricThresholdSol
                    onSave(singleSol, dailySol, selectedSlippageBps, bioSol)
                    onDismiss()
                },
                height = 38.dp
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = AstraTextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        },
        containerColor = AstraSurfaceElevated
    )
}
